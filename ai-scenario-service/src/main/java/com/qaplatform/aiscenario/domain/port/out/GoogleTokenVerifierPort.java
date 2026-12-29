package com.qaplatform.aiscenario.domain.port.out;

public interface GoogleTokenVerifierPort {
    GoogleProfile verify(String idToken, String fallbackEmail, String fallbackName);

    record GoogleProfile(String sub, String email, String fullName) {}
}
