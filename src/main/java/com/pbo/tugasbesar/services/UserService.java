package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.user.CreateUserDto;
import com.pbo.tugasbesar.dtos.user.UpdateUserDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import jakarta.validation.Valid;

import java.util.List;

public interface UserService {
    UserDto createUser(@Valid CreateUserDto dto);
    List<UserDto> getAllUsers();
    UserDto updateUserById(String userId, @Valid UpdateUserDto dto);
    void deleteUser(String userId) throws IllegalArgumentException, IllegalStateException;
}
