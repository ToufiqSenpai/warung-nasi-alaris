package com.pbo.tugasbesar.services;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple, memory-based ID generation service that doesn't depend on database queries
 * during entity persistence, avoiding transaction conflicts.
 */
@Service
public class SimpleIdGenerationService {

    private final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();

    public synchronized String generateId(String prefix) {
        AtomicLong counter = counters.computeIfAbsent(prefix, k -> new AtomicLong(0));
        long nextNumber = counter.incrementAndGet();
        return String.format("%s%04d", prefix, nextNumber);
    }

    /**
     * Initialize counter with a starting value (useful for setting based on existing data)
     */
    public void initializeCounter(String prefix, long startValue) {
        counters.put(prefix, new AtomicLong(startValue));
    }

    /**
     * Get current counter value without incrementing
     */
    public long getCurrentCounter(String prefix) {
        return counters.getOrDefault(prefix, new AtomicLong(0)).get();
    }
}
