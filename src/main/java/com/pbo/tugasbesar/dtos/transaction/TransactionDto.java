package com.pbo.tugasbesar.dtos.transaction;

import com.pbo.tugasbesar.dtos.user.UserDto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
public class TransactionDto {
    private String id;
    private double totalAmount;
    private double paidAmount;
    private double changeAmount;
    private UserDto user;
    private List<TransactionItemDto> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
