package com.pbo.tugasbesar.dtos.transaction;

import com.pbo.tugasbesar.entities.User;
import com.pbo.tugasbesar.validator.IdExists;
import com.pbo.tugasbesar.validator.ValidPaidAmount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor
@Getter
@ValidPaidAmount
public class CreateTransactionDto {
    @NotNull
    private double totalAmount;

    @NotNull
    private double paidAmount;

    @NotNull
    @IdExists(entity = User.class)
    private String userId;

    @NotNull
    @NotEmpty
    @Valid
    private List<CreateTransactionItemDto> items;
}
