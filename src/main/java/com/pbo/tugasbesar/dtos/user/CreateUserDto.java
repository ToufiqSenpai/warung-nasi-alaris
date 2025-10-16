package com.pbo.tugasbesar.dtos.user;

import com.pbo.tugasbesar.enums.UserRole;
import com.pbo.tugasbesar.validator.EnumValue;
import com.pbo.tugasbesar.validator.UniqueUsername;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreateUserDto {
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 32, message = "Username must be between 3 and 32 characters")
    @UniqueUsername
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
    private String password;

    @NotBlank(message = "Role is required")
    @EnumValue(enumClass = UserRole.class)
    private String role;
}
