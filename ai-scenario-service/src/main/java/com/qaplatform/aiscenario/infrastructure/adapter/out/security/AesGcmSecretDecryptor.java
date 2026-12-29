package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class AesGcmSecretDecryptor {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int TAG_LENGTH_BYTES = TAG_LENGTH_BITS / 8;
    private static final int MASTER_KEY_BYTES = 32;
    private static final String ENC_PREFIX = "ENC(";
    private static final String ENC_SUFFIX = ")";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SecretCryptoProperties properties;

    public AesGcmSecretDecryptor(SecretCryptoProperties properties) {
        this.properties = properties;
    }

    public void validateMasterKeyFormat() {
        byte[] keyBytes = decodeMasterKey();
        Arrays.fill(keyBytes, (byte) 0);
    }

    public String decryptIfEncrypted(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return "";
        }
        String trimmed = rawValue.trim();
        if (!trimmed.startsWith(ENC_PREFIX)) {
            if (properties.requireEncrypted()) {
                throw new IllegalStateException(
                        "Clé API de secours non chiffrée refusée (require-encrypted=true). Format ENC(...) requis.");
            }
            return trimmed;
        }
        if (!trimmed.endsWith(ENC_SUFFIX)) {
            throw new IllegalStateException("Format de secret chiffré invalide : parenthèse fermante manquante.");
        }

        String encodedPayload = trimmed.substring(ENC_PREFIX.length(), trimmed.length() - ENC_SUFFIX.length()).trim();
        byte[] masterKey = decodeMasterKey();
        byte[] payload = null;
        byte[] plainBytes = null;

        try {
            payload = Base64.getDecoder().decode(encodedPayload);
            if (payload.length < IV_LENGTH_BYTES + TAG_LENGTH_BYTES + 1) {
                throw new IllegalStateException("Secret ENC(...) tronqué ou invalide.");
            }

            byte[] iv = Arrays.copyOfRange(payload, 0, IV_LENGTH_BYTES);
            byte[] cipherTextWithTag = Arrays.copyOfRange(payload, IV_LENGTH_BYTES, payload.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(masterKey, "AES"),
                    new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            plainBytes = cipher.doFinal(cipherTextWithTag);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Échec du déchiffrement AES-256-GCM du secret (clé maître invalide ou secret altéré).");
        } finally {
            Arrays.fill(masterKey, (byte) 0);
            if (payload != null) Arrays.fill(payload, (byte) 0);
            if (plainBytes != null) Arrays.fill(plainBytes, (byte) 0);
        }
    }

    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException("Le secret à chiffrer ne peut pas être vide.");
        }
        byte[] masterKey = decodeMasterKey();
        byte[] iv = new byte[IV_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(iv);
        byte[] plainBytes = plaintext.getBytes(StandardCharsets.UTF_8);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(masterKey, "AES"),
                    new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cipherTextWithTag = cipher.doFinal(plainBytes);

            byte[] payload = new byte[IV_LENGTH_BYTES + cipherTextWithTag.length];
            System.arraycopy(iv, 0, payload, 0, IV_LENGTH_BYTES);
            System.arraycopy(cipherTextWithTag, 0, payload, IV_LENGTH_BYTES, cipherTextWithTag.length);
            return ENC_PREFIX + Base64.getEncoder().encodeToString(payload) + ENC_SUFFIX;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Échec du chiffrement AES-256-GCM du secret.");
        } finally {
            Arrays.fill(masterKey, (byte) 0);
            Arrays.fill(plainBytes, (byte) 0);
        }
    }

    private byte[] decodeMasterKey() {
        String masterKeyB64 = properties.masterKeyBase64();
        if (masterKeyB64 == null || masterKeyB64.isBlank()) {
            throw new IllegalStateException(
                    "Variable d'environnement PLATFORM_SECRETS_MASTER_KEY absente pour déchiffrer le secret ENC(...).");
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(masterKeyB64.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("PLATFORM_SECRETS_MASTER_KEY n'est pas un Base64 valide.");
        }
        if (decoded.length != MASTER_KEY_BYTES) {
            Arrays.fill(decoded, (byte) 0);
            throw new IllegalStateException(
                    "PLATFORM_SECRETS_MASTER_KEY doit contenir exactement 256 bits (32 octets).");
        }
        return decoded;
    }
}
