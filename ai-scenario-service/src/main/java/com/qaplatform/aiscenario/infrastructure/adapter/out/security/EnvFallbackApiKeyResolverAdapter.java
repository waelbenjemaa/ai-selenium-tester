package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import com.qaplatform.aiscenario.domain.exception.InvalidAiConfigurationException;
import com.qaplatform.aiscenario.domain.model.AiProviderConfig;
import com.qaplatform.aiscenario.domain.model.KeySource;
import com.qaplatform.aiscenario.domain.port.out.ApiKeyResolverPort;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EnvFallbackApiKeyResolverAdapter implements ApiKeyResolverPort {

    private static final Logger log = LoggerFactory.getLogger(EnvFallbackApiKeyResolverAdapter.class);

    private final PlatformFallbackKeyProperties properties;
    private final SecretCryptoProperties cryptoProperties;
    private final AesGcmSecretDecryptor secretDecryptor;

    public EnvFallbackApiKeyResolverAdapter(
            PlatformFallbackKeyProperties properties,
            SecretCryptoProperties cryptoProperties,
            AesGcmSecretDecryptor secretDecryptor) {
        this.properties = properties;
        this.cryptoProperties = cryptoProperties;
        this.secretDecryptor = secretDecryptor;
    }

    @PostConstruct
    public void validateSecretsOnStartup() {
        if (!cryptoProperties.failFastOnStartup()) {
            return;
        }
        if (cryptoProperties.masterKeyBase64() != null && !cryptoProperties.masterKeyBase64().isBlank()) {
            secretDecryptor.validateMasterKeyFormat();
        }
        validateIfConfigured(properties.gemini());
        validateIfConfigured(properties.openai());
        validateIfConfigured(properties.anthropic());
        log.info("Vérification de démarrage des clés de secours terminée (secrets chiffrés validés, zéro exposition).");
    }

    @Override
    public ResolvedApiKey resolve(AiProviderConfig config) {
        if (config.usePlatformFallbackKey()) {
            String rawFallback = switch (config.provider()) {
                case GEMINI -> properties.gemini();
                case OPENAI -> properties.openai();
                case ANTHROPIC -> properties.anthropic();
            };
            String decrypted = secretDecryptor.decryptIfEncrypted(rawFallback);
            if (decrypted == null || decrypted.isBlank()) {
                throw new InvalidAiConfigurationException(
                        "Clé API de secours non configurée sur le serveur pour " + config.provider());
            }
            return new ResolvedApiKey(decrypted.trim(), KeySource.PLATFORM_FALLBACK);
        }
        return new ResolvedApiKey(config.userApiKey(), KeySource.USER_PROVIDED);
    }

    private void validateIfConfigured(String rawValue) {
        if (rawValue != null && !rawValue.isBlank()) {
            secretDecryptor.decryptIfEncrypted(rawValue);
        }
    }
}
