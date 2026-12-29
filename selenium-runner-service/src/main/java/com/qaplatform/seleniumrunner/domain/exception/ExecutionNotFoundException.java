package com.qaplatform.seleniumrunner.domain.exception;

import java.util.UUID;

public class ExecutionNotFoundException extends RuntimeException {
    public ExecutionNotFoundException(UUID executionRunId) {
        super("Exécution ou rapport introuvable pour l'identifiant : " + executionRunId);
    }
}
