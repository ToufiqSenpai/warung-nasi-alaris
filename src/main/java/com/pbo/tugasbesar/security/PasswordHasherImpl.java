package com.pbo.tugasbesar.security;

import de.mkammerer.argon2.Argon2;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasherImpl implements PasswordHasher{
    private final Argon2 argon2;

    public PasswordHasherImpl(Argon2 argon2) {
        this.argon2 = argon2;
    }

    @Override
    public String hash(String password) {
        return argon2.hash(4, 65536, 2, password.toCharArray());
    }

    @Override
    public boolean verify(String password, String hashedPassword) {
        return argon2.verify(hashedPassword, password.toCharArray());
    }
}
