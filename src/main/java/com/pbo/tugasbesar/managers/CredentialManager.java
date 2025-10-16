package com.pbo.tugasbesar.managers;

public interface CredentialManager {
    String get(String key);
    void set(String key, String value);
    void delete(String key);
}
