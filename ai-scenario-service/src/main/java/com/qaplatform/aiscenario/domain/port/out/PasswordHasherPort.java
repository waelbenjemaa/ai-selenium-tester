package com.qaplatform.aiscenario.domain.port.out;

public interface PasswordHasherPort {
    String hash(String rawPassword);
    boolean matches(String rawPassword, String storedHash);
}
