package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.security.crypto")
public record SecretCryptoProperties(
        String masterKeyBase64,
        boolean failFastOnStartup,
        boolean requireEncrypted) {

    @Override
    public String toString() {
        return "SecretCryptoProperties[masterKeyBase64=***MASKED***"
                + ", failFastOnStartup=" + failFastOnStartup
                + ", requireEncrypted=" + requireEncrypted + "]";
    }
}
