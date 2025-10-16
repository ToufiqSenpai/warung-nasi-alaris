package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.auth.LoginDto;
import com.pbo.tugasbesar.entities.User;
import jakarta.validation.Valid;

public interface AuthService {
    boolean login(@Valid LoginDto dto);
    boolean logout();
    User getCurrentUser();
}
