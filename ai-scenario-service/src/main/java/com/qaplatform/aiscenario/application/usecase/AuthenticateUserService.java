package com.qaplatform.aiscenario.application.usecase;

import com.qaplatform.aiscenario.domain.exception.AuthenticationDomainException;
import com.qaplatform.aiscenario.domain.model.AppUser;
import com.qaplatform.aiscenario.domain.model.AuthProviderType;
import com.qaplatform.aiscenario.domain.port.in.AuthenticateUserUseCase;
import com.qaplatform.aiscenario.domain.port.out.GoogleTokenVerifierPort;
import com.qaplatform.aiscenario.domain.port.out.PasswordHasherPort;
import com.qaplatform.aiscenario.domain.port.out.UserRepositoryPort;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

public class AuthenticateUserService implements AuthenticateUserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordHasherPort passwordHasherPort;
    private final GoogleTokenVerifierPort googleTokenVerifierPort;

    public AuthenticateUserService(
            UserRepositoryPort userRepositoryPort,
            PasswordHasherPort passwordHasherPort,
            GoogleTokenVerifierPort googleTokenVerifierPort) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordHasherPort = passwordHasherPort;
        this.googleTokenVerifierPort = googleTokenVerifierPort;
    }

    @Override
    public AppUser login(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        AppUser user = userRepositoryPort.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AuthenticationDomainException("Identifiants invalides."));

        if (user.authProvider() != AuthProviderType.LOCAL || user.passwordHash() == null) {
            throw new AuthenticationDomainException("Ce compte utilise la connexion Google.");
        }
        if (!passwordHasherPort.matches(password, user.passwordHash())) {
            throw new AuthenticationDomainException("Identifiants invalides.");
        }
        return user;
    }

    @Override
    public AppUser register(String email, String password, String fullName, String countryCode, String currency) {
        String normalizedEmail = normalizeEmail(email);
        if (userRepositoryPort.findByEmail(normalizedEmail).isPresent()) {
            throw new AuthenticationDomainException("Un compte existe déjà avec cet email.");
        }
        if (password == null || password.length() < 6) {
            throw new AuthenticationDomainException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        AppUser created = new AppUser(
                UUID.randomUUID(),
                normalizedEmail,
                passwordHasherPort.hash(password),
                (fullName == null || fullName.isBlank()) ? normalizedEmail : fullName.trim(),
                AuthProviderType.LOCAL,
                null,
                (countryCode == null || countryCode.isBlank()) ? "FR" : countryCode.trim().toUpperCase(Locale.ROOT),
                (currency == null || currency.isBlank()) ? "EUR" : currency.trim().toUpperCase(Locale.ROOT),
                Instant.now());
        return userRepositoryPort.save(created);
    }

    @Override
    public AppUser loginWithGoogle(
            String idToken,
            String fallbackEmail,
            String fallbackName,
            String countryCode,
            String currency) {
        GoogleTokenVerifierPort.GoogleProfile profile =
                googleTokenVerifierPort.verify(idToken, fallbackEmail, fallbackName);
        String normalizedEmail = normalizeEmail(profile.email());

        return userRepositoryPort.findByEmail(normalizedEmail)
                .orElseGet(() -> userRepositoryPort.save(new AppUser(
                        UUID.randomUUID(),
                        normalizedEmail,
                        null,
                        profile.fullName(),
                        AuthProviderType.GOOGLE,
                        profile.sub(),
                        (countryCode == null || countryCode.isBlank()) ? "FR" : countryCode.trim().toUpperCase(Locale.ROOT),
                        (currency == null || currency.isBlank()) ? "EUR" : currency.trim().toUpperCase(Locale.ROOT),
                        Instant.now())));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new AuthenticationDomainException("Adresse email invalide.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
