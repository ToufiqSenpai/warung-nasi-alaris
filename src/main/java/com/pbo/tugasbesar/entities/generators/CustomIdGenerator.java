package com.pbo.tugasbesar.entities.generators;

import jakarta.persistence.EntityManager;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;
import java.math.BigInteger;

public class CustomIdGenerator implements IdentifierGenerator {

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object object) {
        String entityName = object.getClass().getSimpleName();
        String prefix = generatePrefix(entityName);

        // Use database sequence for better concurrency
        String sequenceName = entityName.toLowerCase() + "_seq";

        try {
            // Create sequence if it doesn't exist
            session.createNativeQuery(String.format(
                "CREATE SEQUENCE IF NOT EXISTS %s START WITH 1 INCREMENT BY 1", sequenceName))
                .executeUpdate();

            // Get next value
            BigInteger nextVal = (BigInteger) session.createNativeQuery(
                String.format("SELECT NEXTVAL('%s')", sequenceName))
                .getSingleResult();

            return String.format("%s%04d", prefix, nextVal.intValue());
        } catch (Exception e) {
            // Fallback to timestamp-based generation
            long timestamp = System.currentTimeMillis() % 10000;
            return String.format("%s%04d", prefix, timestamp);
        }
    }

    private String generatePrefix(String entityName) {
        // Convert camelCase to snake_case and generate prefix
        String snakeCase = entityName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
        StringBuilder prefix = new StringBuilder();

        for (String part : snakeCase.split("_")) {
            if (!part.isEmpty()) {
                prefix.append(part.charAt(0));
            }
        }

        return prefix.toString().toUpperCase();
    }
}
