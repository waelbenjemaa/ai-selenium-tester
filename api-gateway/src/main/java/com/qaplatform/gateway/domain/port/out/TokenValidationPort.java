package com.qaplatform.gateway.domain.port.out;

import com.qaplatform.gateway.domain.model.AuthenticatedUser;
import java.util.Optional;

public interface TokenValidationPort {
    Optional<AuthenticatedUser> validateBearerToken(String authorizationHeader, String fallbackDevUserId);
}
