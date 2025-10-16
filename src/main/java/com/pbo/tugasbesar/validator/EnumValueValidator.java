package com.pbo.tugasbesar.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class EnumValueValidator implements ConstraintValidator<EnumValue, String> {
    private Set<String> acceptedValues;

    @Override
    public void initialize(EnumValue constraintAnnotation) {
        acceptedValues = Arrays.stream(constraintAnnotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null) {
            return true; // Allow null or empty values, validation will be handled elsewhere
        }

        if (!acceptedValues.contains(s)) {
            constraintValidatorContext.disableDefaultConstraintViolation();
//            constraintValidatorContext.get
            constraintValidatorContext.buildConstraintViolationWithTemplate(
                    constraintValidatorContext.getDefaultConstraintMessageTemplate()
                            .replace("{enumClass}", acceptedValues.toString()))
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}
