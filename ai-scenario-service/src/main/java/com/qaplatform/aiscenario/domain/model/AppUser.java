package com.qaplatform.aiscenario.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AppUser(
        UUID id,
        String email,
        String passwordHash,
        String fullName,
        AuthProviderType authProvider,
        String googleSub,
        String countryCode,
        String preferredCurrency,
        Instant createdAt) {}
