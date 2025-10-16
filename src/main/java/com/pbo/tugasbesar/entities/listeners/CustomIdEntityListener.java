package com.pbo.tugasbesar.entities.listeners;

import com.pbo.tugasbesar.entities.BaseEntity;
import com.pbo.tugasbesar.helpers.BeanUtil;
import com.pbo.tugasbesar.services.IdGenerationService;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.Optional;

public class CustomIdEntityListener {

    @PrePersist
    public void prePersist(BaseEntity entity) {
        if (entity.getId() != null) return;

        IdGenerationService idGenerationService = BeanUtil.getBean(IdGenerationService.class);
        String tableName = getTableName(entity);
        String idPrefix = getIdPrefix(entity);

        // Use the dedicated service to generate ID safely
        String generatedId = idGenerationService.generateId(tableName, idPrefix);
        entity.setId(generatedId);
    }

    private String getIdPrefix(BaseEntity entity) {
        String tableName = getTableName(entity);
        StringBuilder prefix = new StringBuilder();

        for (String part : tableName.split("_")) {
            if (!part.isEmpty()) {
                prefix.append(part.charAt(0));
            }
        }

        return prefix.toString().toUpperCase();
    }

    private String getTableName(BaseEntity entity) {
        return Optional.ofNullable(entity.getClass().getAnnotation(Table.class))
                .map(Table::name)
                .orElse(toSnakeCase(entity.getClass().getSimpleName()));
    }

    private String toSnakeCase(String str) {
        String[] parts = str.split("(?<=[a-z])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])");
        return String.join("_", parts).toLowerCase();
    }
}
