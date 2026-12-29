package com.portfolio.contact.controller;

import com.portfolio.contact.dto.ContactRequest;
import com.portfolio.contact.dto.ContactResponse;
import com.portfolio.contact.service.ContactRateLimiter;
import com.portfolio.contact.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;
    private final ContactRateLimiter contactRateLimiter;

    public ContactController(
            ContactService contactService,
            ContactRateLimiter contactRateLimiter) {
        this.contactService = contactService;
        this.contactRateLimiter = contactRateLimiter;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> createContact(
            @Valid @RequestBody ContactRequest request,
            HttpServletRequest servletRequest) {

        String clientAddress = resolveClientAddress(servletRequest);
        if (!contactRateLimiter.allowRequest(clientAddress)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("Retry-After", "600")
                    .body(new ContactResponse(
                            "Too many messages were submitted recently. Please try again later."));
        }

        // The hidden website field is a honeypot for automated form submissions.
        // Return the normal success response without storing or emailing bot submissions.
        if (StringUtils.hasText(request.website())) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ContactResponse("Your message has been received."));
        }

        ContactResponse response = contactService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private String resolveClientAddress(HttpServletRequest request) {
        // Render supplies the original client address in X-Forwarded-For.
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
