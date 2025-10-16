package com.pbo.tugasbesar.managers;

import com.github.javakeyring.Keyring;
import com.github.javakeyring.PasswordAccessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CredentialManagerImpl implements CredentialManager {
    private static final String KEYRING_SERVICE_NAME = "TugasBesarPboApp";

    @Override
    public String get(String key) {
        try {
            Keyring keyring = getKeyring();

            return keyring.getPassword(KEYRING_SERVICE_NAME, key);
        } catch (PasswordAccessException exception) {
            return null;
        }
    }

    @Override
    public void set(String key, String value) {
        try {
            Keyring keyring = getKeyring();
            keyring.setPassword(KEYRING_SERVICE_NAME, key, value);
        } catch (PasswordAccessException exception) {
            log.error("Failed to set password for key '{}': {}", key, exception.getMessage());
            throw new RuntimeException("Failed to set password in Keyring", exception);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Keyring keyring = getKeyring();
            keyring.deletePassword(KEYRING_SERVICE_NAME, key);
        } catch (PasswordAccessException exception) {
            log.error("Failed to delete password for key '{}': {}", key, exception.getMessage());
            throw new RuntimeException("Failed to delete password from Keyring", exception);
        }
    }

    private Keyring getKeyring() {
        try (Keyring keyring = Keyring.create()) {
            return keyring;
        } catch (Exception e) {
            return null;
        }
    }
}
