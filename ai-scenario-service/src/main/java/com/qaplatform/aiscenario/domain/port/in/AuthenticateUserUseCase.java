package com.qaplatform.aiscenario.domain.port.in;

import com.qaplatform.aiscenario.domain.model.AppUser;

public interface AuthenticateUserUseCase {
    AppUser login(String email, String password);
    AppUser register(String email, String password, String fullName, String countryCode, String currency);
    AppUser loginWithGoogle(String idToken, String fallbackEmail, String fallbackName, String countryCode, String currency);
}
