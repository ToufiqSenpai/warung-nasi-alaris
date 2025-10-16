package com.pbo.tugasbesar.services;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class IdGenerationService {

    @PersistenceContext
    private EntityManager entityManager;

    // Cache for counters to avoid frequent database hits
    private final ConcurrentHashMap<String, AtomicInteger> counterCache = new ConcurrentHashMap<>();

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public synchronized String generateId(String tableName, String prefix) {
        // Use cached counter if available, otherwise fetch from database
        AtomicInteger counter = counterCache.computeIfAbsent(prefix, k -> {
            int lastNumber = getLastNumberFromDatabase(tableName, prefix);
            return new AtomicInteger(lastNumber);
        });

        int nextNumber = counter.incrementAndGet();
        return String.format("%s%04d", prefix, nextNumber);
    }

    private int getLastNumberFromDatabase(String tableName, String prefix) {
        try {
            // Use MySQL/TiDB compatible syntax with proper escaping
            String sql = String.format(
                "SELECT CAST(SUBSTRING(id, %d) AS UNSIGNED) as num FROM `%s` WHERE id LIKE ? AND LENGTH(id) = %d ORDER BY num DESC LIMIT 1",
                prefix.length() + 1, tableName, prefix.length() + 4 // assuming 4-digit numbers
            );

            Object result = entityManager.createNativeQuery(sql)
                    .setParameter(1, prefix + "%")
                    .getSingleResult();

            if (result instanceof Number) {
                return ((Number) result).intValue();
            } else if (result instanceof String) {
                return Integer.parseInt((String) result);
            }

            return 0;
        } catch (NoResultException | NumberFormatException e) {
            return 0;
        } catch (Exception e) {
            // Fallback: use a more robust query that handles edge cases
            return getLastNumberWithFallback(tableName, prefix);
        }
    }

    private int getLastNumberWithFallback(String tableName, String prefix) {
        try {
            // Alternative approach: get all IDs and parse them in Java
            String sql = String.format("SELECT id FROM %s WHERE id LIKE ? ORDER BY id DESC LIMIT 10", tableName);

            @SuppressWarnings("unchecked")
            List<String> results = entityManager.createNativeQuery(sql)
                    .setParameter(1, prefix + "%")
                    .getResultList();

            int maxNumber = 0;
            for (String id : results) {
                try {
                    if (id != null && id.startsWith(prefix)) {
                        String numberPart = id.substring(prefix.length());
                        int number = Integer.parseInt(numberPart);
                        maxNumber = Math.max(maxNumber, number);
                    }
                } catch (NumberFormatException ignored) {
                    // Skip invalid IDs
                }
            }

            return maxNumber;
        } catch (Exception e) {
            // Last resort: return 0 to start from 1
            return 0;
        }
    }

    public void invalidateCache(String prefix) {
        counterCache.remove(prefix);
    }

    // Reset cache for testing or maintenance
    public void clearCache() {
        counterCache.clear();
    }
}
