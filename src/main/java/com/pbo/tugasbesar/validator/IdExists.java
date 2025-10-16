package com.pbo.tugasbesar.validator;

import com.pbo.tugasbesar.entities.BaseEntity;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IdExistsValidator.class)
public @interface IdExists {
    String message() default "ID does not exist";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    Class<? extends BaseEntity> entity();
}
