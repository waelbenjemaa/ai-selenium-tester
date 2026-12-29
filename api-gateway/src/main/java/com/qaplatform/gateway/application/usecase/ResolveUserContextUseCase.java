package com.qaplatform.gateway.application.usecase;

import com.qaplatform.gateway.domain.model.AuthenticatedUser;
import com.qaplatform.gateway.domain.port.out.TokenValidationPort;
import java.util.Optional;

public class ResolveUserContextUseCase {

    private final TokenValidationPort tokenValidationPort;

    public ResolveUserContextUseCase(TokenValidationPort tokenValidationPort) {
        this.tokenValidationPort = tokenValidationPort;
    }

    public Optional<AuthenticatedUser> resolve(String authorizationHeader, String devUserIdHeader) {
        return tokenValidationPort.validateBearerToken(authorizationHeader, devUserIdHeader);
    }
}
