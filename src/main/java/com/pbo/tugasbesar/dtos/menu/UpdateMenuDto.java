package com.pbo.tugasbesar.dtos.menu;

import com.pbo.tugasbesar.enums.MenuCategory;
import com.pbo.tugasbesar.validator.EnumValue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UpdateMenuDto {
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;

    @EnumValue(enumClass = MenuCategory.class)
    private String category;

    @Min(value = 0, message = "Price must be at least 0")
    private Double price;

    @Min(value = 1, message = "Stock must be at least 1")
    private Integer stock;

    @NotNull
    private Boolean available;
}
