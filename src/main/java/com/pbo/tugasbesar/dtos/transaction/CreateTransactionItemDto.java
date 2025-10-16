package com.pbo.tugasbesar.dtos.transaction;

import com.pbo.tugasbesar.entities.Menu;
import com.pbo.tugasbesar.validator.IdExists;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@AllArgsConstructor
@Getter
public class CreateTransactionItemDto {

    @NotNull
    @IdExists(entity = Menu.class)
    private String menuId;

    @NotNull
    private int quantity;

    @NotNull
    private double price;
}
