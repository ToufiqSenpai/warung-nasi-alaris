package com.pbo.tugasbesar.helpers;

import jakarta.validation.ConstraintViolation;

import java.util.Set;

public class ConstraintViolationHelper {
    public static String getFirstErrorMessage(String field, Set<ConstraintViolation<?>> violations) {
        for (ConstraintViolation<?> violation : violations) {
            String path = violation.getPropertyPath().toString();
            String leaf = path.substring(path.lastIndexOf('.') + 1);

            if (leaf.equals(field)) {
                return violation.getMessage();
            }
        }
        return null;
    }
}
