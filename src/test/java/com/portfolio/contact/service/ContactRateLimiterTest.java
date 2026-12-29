package com.portfolio.contact.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactRateLimiterTest {

    @Test
    void allowsThreeRequestsAndBlocksTheFourthForOneClient() {
        ContactRateLimiter rateLimiter = new ContactRateLimiter();

        assertTrue(rateLimiter.allowRequest("203.0.113.10"));
        assertTrue(rateLimiter.allowRequest("203.0.113.10"));
        assertTrue(rateLimiter.allowRequest("203.0.113.10"));
        assertFalse(rateLimiter.allowRequest("203.0.113.10"));
    }

    @Test
    void tracksDifferentClientsSeparately() {
        ContactRateLimiter rateLimiter = new ContactRateLimiter();

        assertTrue(rateLimiter.allowRequest("203.0.113.10"));
        assertTrue(rateLimiter.allowRequest("203.0.113.20"));
        assertTrue(rateLimiter.allowRequest("203.0.113.10"));
        assertTrue(rateLimiter.allowRequest("203.0.113.20"));
    }
}
