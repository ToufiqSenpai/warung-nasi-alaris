package com.pbo.tugasbesar.dtos.transaction;

import com.pbo.tugasbesar.dtos.menu.MenuDto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
public class TransactionItemDto {
    private String id;
    private MenuDto menu;
    private int quantity;
    private double price;
    private double subtotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
