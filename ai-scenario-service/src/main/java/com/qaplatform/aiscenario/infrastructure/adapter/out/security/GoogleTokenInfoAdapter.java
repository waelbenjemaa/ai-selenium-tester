package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.qaplatform.aiscenario.domain.exception.AuthenticationDomainException;
import com.qaplatform.aiscenario.domain.port.out.GoogleTokenVerifierPort;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GoogleTokenInfoAdapter implements GoogleTokenVerifierPort {

    private final RestClient restClient;
    private final BillingProperties billingProperties;

    public GoogleTokenInfoAdapter(RestClient.Builder builder, BillingProperties billingProperties) {
        this.restClient = builder.baseUrl("https://oauth2.googleapis.com").build();
        this.billingProperties = billingProperties;
    }

    @Override
    public GoogleProfile verify(String idToken, String fallbackEmail, String fallbackName) {
        if (idToken != null && !idToken.isBlank()) {
            try {
                JsonNode node = restClient.get()
                        .uri("/tokeninfo?id_token={token}", idToken.trim())
                        .retrieve()
                        .body(JsonNode.class);
                if (node != null && !node.path("email").asText("").isBlank()) {
                    String aud = node.path("aud").asText("");
                    if (billingProperties.googleClientId() != null
                            && !billingProperties.googleClientId().isBlank()
                            && !billingProperties.googleClientId().equals(aud)) {
                        throw new AuthenticationDomainException("Client Google OAuth non autorisé.");
                    }
                    return new GoogleProfile(
                            node.path("sub").asText(""),
                            node.path("email").asText(),
                            node.path("name").asText(node.path("email").asText()));
                }
            } catch (AuthenticationDomainException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new AuthenticationDomainException("Jeton Google invalide : " + ex.getMessage());
            }
        }

        // Mode local sans Client ID Google configuré
        if (billingProperties.googleClientId() == null || billingProperties.googleClientId().isBlank()) {
            String email = (fallbackEmail == null || fallbackEmail.isBlank())
                    ? "capsil.google.user@logicpill.local"
                    : fallbackEmail.trim();
            String name = (fallbackName == null || fallbackName.isBlank())
                    ? "Utilisateur Google (Capsil)"
                    : fallbackName.trim();
            return new GoogleProfile("local-google-sub", email, name);
        }

        throw new AuthenticationDomainException("Jeton Google OAuth requis.");
    }
}
