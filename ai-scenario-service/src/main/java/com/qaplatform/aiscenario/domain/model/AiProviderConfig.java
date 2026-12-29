package com.qaplatform.aiscenario.domain.model;

import com.qaplatform.aiscenario.domain.exception.InvalidAiConfigurationException;

public record AiProviderConfig(
        AiProvider provider,
        String modelName,
        boolean usePlatformFallbackKey,
        String userApiKey) {

    public AiProviderConfig {
        if (provider == null) {
            throw new InvalidAiConfigurationException("Le fournisseur IA est obligatoire.");
        }
        if (modelName == null || modelName.isBlank()) {
            throw new InvalidAiConfigurationException("Le nom du modèle IA est obligatoire.");
        }
        modelName = modelName.trim();
        if (usePlatformFallbackKey) {
            userApiKey = null;
        } else {
            if (userApiKey == null || userApiKey.isBlank()) {
                throw new InvalidAiConfigurationException(
                        "Veuillez saisir votre clé API ou cocher l'option clé API de secours.");
            }
            userApiKey = userApiKey.trim();
        }
    }

    @Override
    public String toString() {
        return "AiProviderConfig[provider=" + provider
                + ", modelName=" + modelName
                + ", usePlatformFallbackKey=" + usePlatformFallbackKey
                + ", userApiKey=***MASKED***]";
    }
}
