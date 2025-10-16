package com.pbo.tugasbesar.dtos.menu;

import com.pbo.tugasbesar.enums.MenuCategory;
import com.pbo.tugasbesar.validator.EnumValue;
import com.pbo.tugasbesar.validator.UniqueMenuName;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CreateMenuDto {
    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    @UniqueMenuName
    private String name;

    @NotNull(message = "Category is required")
    @EnumValue(enumClass = MenuCategory.class)
    private String category;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be at least 0")
    private double price;

    @NotNull(message = "Stock is required")
    @Min(value = 1, message = "Stock must be at least 1")
    private int stock;

    @NotNull
    private boolean available;
}
