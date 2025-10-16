package com.pbo.tugasbesar.dtos.menu;

import com.pbo.tugasbesar.enums.MenuCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
public class MenuDto {
    private String id;
    private String name;
    private MenuCategory category;
    private double price;

    @Setter
    private int stock;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
