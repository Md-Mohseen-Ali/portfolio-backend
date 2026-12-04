package com.portfolio.contact.controller;

import com.portfolio.contact.dto.ContactRequest;
import com.portfolio.contact.dto.ContactResponse;
import com.portfolio.contact.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ContactResponse> createContact(
            @Valid @RequestBody ContactRequest request) {
        ContactResponse response = contactService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
