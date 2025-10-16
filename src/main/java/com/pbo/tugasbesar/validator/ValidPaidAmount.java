package com.pbo.tugasbesar.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPaidAmountValidator.class)
public @interface ValidPaidAmount {
    String message() default "Paid amount must not be less than total amount";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}