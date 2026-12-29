package com.portfolio.contact.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Component
public class ContactRateLimiter {

    private static final int MAX_REQUESTS = 3;
    private static final int MAX_TRACKED_CLIENTS = 5_000;
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private final Map<String, Deque<Instant>> requestsByClient = new HashMap<>();

    public synchronized boolean allowRequest(String clientAddress) {
        Instant now = Instant.now();
        Instant cutoff = now.minus(WINDOW);
        String key = clientAddress == null || clientAddress.isBlank()
                ? "unknown"
                : clientAddress.trim();

        if (!requestsByClient.containsKey(key)
                && requestsByClient.size() >= MAX_TRACKED_CLIENTS) {
            removeExpiredClients(cutoff);
            if (requestsByClient.size() >= MAX_TRACKED_CLIENTS) {
                return false;
            }
        }

        Deque<Instant> attempts = requestsByClient.computeIfAbsent(
                key, ignored -> new ArrayDeque<>());

        while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) {
            attempts.removeFirst();
        }

        if (attempts.size() >= MAX_REQUESTS) {
            return false;
        }

        attempts.addLast(now);
        return true;
    }

    private void removeExpiredClients(Instant cutoff) {
        Iterator<Map.Entry<String, Deque<Instant>>> iterator =
                requestsByClient.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, Deque<Instant>> entry = iterator.next();
            Deque<Instant> attempts = entry.getValue();

            while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) {
                attempts.removeFirst();
            }

            if (attempts.isEmpty()) {
                iterator.remove();
            }
        }
    }
}
