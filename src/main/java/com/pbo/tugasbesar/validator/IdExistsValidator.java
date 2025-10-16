package com.pbo.tugasbesar.validator;

import com.pbo.tugasbesar.entities.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IdExistsValidator implements ConstraintValidator<IdExists, String> {
    private EntityManager entityManager;
    private Class<? extends BaseEntity> entityClass;

    public IdExistsValidator(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void initialize(IdExists constraintAnnotation) {
        this.entityClass = constraintAnnotation.entity();
    }

    @Override
    public boolean isValid(String id, ConstraintValidatorContext context) {
        if (id == null || id.isEmpty()) return true;
        Object found = entityManager.find(entityClass, id);
        return found != null;
    }
}
