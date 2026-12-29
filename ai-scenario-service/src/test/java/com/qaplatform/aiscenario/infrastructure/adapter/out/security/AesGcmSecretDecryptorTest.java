package com.qaplatform.aiscenario.infrastructure.adapter.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class AesGcmSecretDecryptorTest {

    private static String generateMasterKeyBase64() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    @Test
    void shouldEncryptAndDecryptSecretCorrectly() {
        String masterKey = generateMasterKeyBase64();
        AesGcmSecretDecryptor decryptor = new AesGcmSecretDecryptor(
                new SecretCryptoProperties(masterKey, true, true));

        String plainApiKey = "AIzaSy-Example-Secret-Key-987654321";
        String encrypted = decryptor.encrypt(plainApiKey);

        assertTrue(encrypted.startsWith("ENC("));
        assertTrue(encrypted.endsWith(")"));
        assertFalse(encrypted.contains(plainApiKey));
        assertEquals(plainApiKey, decryptor.decryptIfEncrypted(encrypted));
    }

    @Test
    void shouldFailFastWithWrongMasterKeyWithoutLeakingSecrets() {
        String keyA = generateMasterKeyBase64();
        String keyB = generateMasterKeyBase64();
        String plainApiKey = "sk-test-secret-do-not-leak";

        String encrypted = new AesGcmSecretDecryptor(new SecretCryptoProperties(keyA, true, true))
                .encrypt(plainApiKey);
        AesGcmSecretDecryptor wrongDecryptor = new AesGcmSecretDecryptor(
                new SecretCryptoProperties(keyB, true, true));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> wrongDecryptor.decryptIfEncrypted(encrypted));

        assertFalse(ex.getMessage().contains(plainApiKey));
        assertFalse(ex.getMessage().contains(keyA));
        assertFalse(ex.getMessage().contains(keyB));
        assertFalse(ex.getMessage().contains(encrypted));
    }

    @Test
    void shouldRejectInvalidMasterKeyLength() {
        String invalid128BitKey = Base64.getEncoder().encodeToString(new byte[16]);
        AesGcmSecretDecryptor decryptor = new AesGcmSecretDecryptor(
                new SecretCryptoProperties(invalid128BitKey, true, true));

        assertThrows(IllegalStateException.class, decryptor::validateMasterKeyFormat);
    }

    @Test
    void shouldRejectPlaintextWhenRequireEncryptedIsTrue() {
        String masterKey = generateMasterKeyBase64();
        AesGcmSecretDecryptor decryptor = new AesGcmSecretDecryptor(
                new SecretCryptoProperties(masterKey, true, true));

        assertThrows(IllegalStateException.class, () -> decryptor.decryptIfEncrypted("plaintext-api-key"));
    }
}
