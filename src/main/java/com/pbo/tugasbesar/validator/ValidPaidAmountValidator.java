package com.pbo.tugasbesar.validator;

import com.pbo.tugasbesar.dtos.transaction.CreateTransactionDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidPaidAmountValidator implements ConstraintValidator<ValidPaidAmount, CreateTransactionDto> {

    @Override
    public boolean isValid(CreateTransactionDto dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }

        boolean isValid = dto.getPaidAmount() >= dto.getTotalAmount();

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Paid amount must not be less than total amount")
                    .addPropertyNode("paidAmount")
                    .addConstraintViolation();
        }

        return isValid;
    }
}