package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.auth.LoginDto;
import com.pbo.tugasbesar.entities.User;
import com.pbo.tugasbesar.managers.CredentialManager;
import com.pbo.tugasbesar.repositories.UserRepository;
import com.pbo.tugasbesar.security.PasswordHasher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {
    private static final String LOGIN_CREDENTIALS_KEY = "TugasBesarLoginCredentials";

    private User currentUser;

    // Dependencies
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final CredentialManager credentialManager;

    public AuthServiceImpl(UserRepository userRepository, PasswordHasher passwordHasher, CredentialManager credentialManager) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.credentialManager = credentialManager;
    }

    @Override
    public boolean login(LoginDto dto) {
        User user = userRepository.findByUsername(dto.getUsername());

        if (user == null) {
            return false; // User not found
        }

        boolean isPasswordValid = passwordHasher.verify(dto.getPassword(), user.getPassword());

        if (!isPasswordValid) {
            // Logic to set the user in the session or context
            return false;
        }

        // Logic to set the user in the session or context
        credentialManager.set(LOGIN_CREDENTIALS_KEY, getUserHash(user.getId().toString()));

        return true;
    }

    @Override
    public boolean logout() {
        credentialManager.delete(LOGIN_CREDENTIALS_KEY);
        currentUser = null;

        return true;
    }

    @Override
    public User getCurrentUser() {
        if (currentUser == null) {
            String userHash = credentialManager.get(LOGIN_CREDENTIALS_KEY);
            if (userHash != null) {
                for (User user : userRepository.findAll()) {
                    if (getUserHash(user.getId().toString()).equals(userHash)) {
                        currentUser = user;
                        return currentUser;
                    }
                }
            }
        } else {
            return currentUser;
        }

        return null;
    }

    private String getUserHash(String userId) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(userId.getBytes());

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException exception) {
            log.error("SHA-256 algorithm not found", exception);
            return null;
        }
    }
}
