package com.qaplatform.gateway.domain.model;

import java.util.Objects;

public record AuthenticatedUser(String userId, String email) {
    public AuthenticatedUser {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        email = Objects.requireNonNullElse(email, "");
    }
}
