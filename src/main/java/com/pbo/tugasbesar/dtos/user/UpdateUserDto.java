package com.pbo.tugasbesar.dtos.user;

import com.pbo.tugasbesar.enums.UserRole;
import com.pbo.tugasbesar.validator.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateUserDto {
    @Size(min = 4, max = 32, message = "Username must be between 3 and 32 characters")
    private String username;

    @Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
    private String password;

    @EnumValue(enumClass = UserRole.class)
    private String role;
}
