package com.qaplatform.gateway.infrastructure.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qaplatform.gateway.domain.model.AuthenticatedUser;
import com.qaplatform.gateway.domain.port.out.TokenValidationPort;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenValidationAdapter implements TokenValidationPort {

    private final String jwtSecret;
    private final boolean allowDevHeader;
    private final ObjectMapper objectMapper;

    public JwtTokenValidationAdapter(
            @Value("${gateway.security.jwt-secret}") String jwtSecret,
            @Value("${gateway.security.allow-dev-header:false}") boolean allowDevHeader,
            ObjectMapper objectMapper) {
        this.jwtSecret = jwtSecret;
        this.allowDevHeader = allowDevHeader;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<AuthenticatedUser> validateBearerToken(String authorizationHeader, String fallbackDevUserId) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7).trim();
            Optional<AuthenticatedUser> parsed = verifyHs256Jwt(token);
            if (parsed.isPresent()) {
                return parsed;
            }
        }
        if (allowDevHeader && fallbackDevUserId != null && !fallbackDevUserId.isBlank()) {
            return Optional.of(new AuthenticatedUser(fallbackDevUserId.trim(), ""));
        }
        return Optional.empty();
    }

    private Optional<AuthenticatedUser> verifyHs256Jwt(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }
            String signingInput = parts[0] + "." + parts[1];
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expectedSig = mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
            byte[] actualSig = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSig, actualSig)) {
                return Optional.empty();
            }
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            JsonNode node = objectMapper.readTree(payloadJson);
            if (node.has("exp") && node.get("exp").asLong() < Instant.now().getEpochSecond()) {
                return Optional.empty();
            }
            String sub = node.path("sub").asText("");
            if (sub.isBlank()) {
                return Optional.empty();
            }
            String email = node.path("email").asText("");
            return Optional.of(new AuthenticatedUser(sub, email));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
