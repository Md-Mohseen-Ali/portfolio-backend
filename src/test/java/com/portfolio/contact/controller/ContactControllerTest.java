package com.portfolio.contact.controller;

import com.portfolio.contact.dto.ContactRequest;
import com.portfolio.contact.dto.ContactResponse;
import com.portfolio.contact.service.ContactRateLimiter;
import com.portfolio.contact.service.ContactService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactController.class)
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ContactService contactService;

    @MockBean
    private ContactRateLimiter contactRateLimiter;

    @Test
    void acceptsValidContactRequest() throws Exception {
        when(contactRateLimiter.allowRequest("203.0.113.10")).thenReturn(true);
        when(contactService.save(any(ContactRequest.class)))
                .thenReturn(new ContactResponse("Your message has been received."));

        mockMvc.perform(post("/api/contact")
                        .header("X-Forwarded-For", "203.0.113.10, 10.0.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mohseen",
                                  "email": "mohseen@example.com",
                                  "message": "I would like to connect."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("Your message has been received."));

        verify(contactService).save(any(ContactRequest.class));
    }

    @Test
    void silentlyAcceptsHoneypotSubmissionWithoutSavingIt() throws Exception {
        when(contactRateLimiter.allowRequest("203.0.113.10")).thenReturn(true);

        mockMvc.perform(post("/api/contact")
                        .header("X-Forwarded-For", "203.0.113.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bot",
                                  "email": "bot@example.com",
                                  "message": "Automated submission",
                                  "website": "https://spam.example"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message")
                        .value("Your message has been received."));

        verifyNoInteractions(contactService);
    }

    @Test
    void rejectsRequestsOverTheRateLimit() throws Exception {
        when(contactRateLimiter.allowRequest("203.0.113.10")).thenReturn(false);

        mockMvc.perform(post("/api/contact")
                        .header("X-Forwarded-For", "203.0.113.10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mohseen",
                                  "email": "mohseen@example.com",
                                  "message": "I would like to connect."
                                }
                                """))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message")
                        .value("Too many messages were submitted recently. Please try again later."));

        verify(contactService, never()).save(any(ContactRequest.class));
    }

    @Test
    void rejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "email": "mohseen@example.com",
                                  "message": "Hello"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void rejectsMessageLongerThanTwoThousandCharacters() throws Exception {
        String longMessage = "x".repeat(2001);
        String body = """
                {
                  "name": "Mohseen",
                  "email": "mohseen@example.com",
                  "message": "%s"
                }
                """.formatted(longMessage);

        mockMvc.perform(post("/api/contact")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
