package com.zw.clientportal.service;

import com.zw.clientportal.config.ApplicationProperties;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

/**
 * Encrypts and decrypts wallet balances using AES-256-GCM.
 *
 * <p>The stored format is {@code <IV_base64>:<ciphertext_base64>}.
 * The encryption key is configured via {@code application.wallet.balance-encryption-key}
 * as a Base64-encoded 32-byte (256-bit) secret.
 */
@Service
public class BalanceEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public BalanceEncryptionService(ApplicationProperties applicationProperties) {
        byte[] keyBytes = Base64.getDecoder().decode(applicationProperties.getWallet().getBalanceEncryptionKey());
        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("Wallet balance encryption key must be 256 bits (32 bytes) Base64-encoded");
        }
        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Encrypts a BigDecimal balance.
     *
     * @return {@code <IV_base64>:<ciphertext_base64>}
     */
    public String encrypt(BigDecimal balance) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] ciphertext = cipher.doFinal(balance.toPlainString().getBytes(StandardCharsets.UTF_8));

            String ivBase64 = Base64.getEncoder().encodeToString(iv);
            String ciphertextBase64 = Base64.getEncoder().encodeToString(ciphertext);
            return ivBase64 + ":" + ciphertextBase64;
        } catch (Exception e) {
            throw new BalanceEncryptionException("Failed to encrypt balance", e);
        }
    }

    /**
     * Decrypts a stored encrypted balance string back to a BigDecimal.
     *
     * @param encryptedBalance {@code <IV_base64>:<ciphertext_base64>}
     */
    public BigDecimal decrypt(String encryptedBalance) {
        try {
            String[] parts = encryptedBalance.split(":", 2);
            if (parts.length != 2) {
                throw new BalanceEncryptionException("Invalid encrypted balance format");
            }

            byte[] iv = Base64.getDecoder().decode(parts[0]);
            byte[] ciphertext = Base64.getDecoder().decode(parts[1]);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] plaintext = cipher.doFinal(ciphertext);
            return new BigDecimal(new String(plaintext, StandardCharsets.UTF_8));
        } catch (BalanceEncryptionException e) {
            throw e;
        } catch (Exception e) {
            throw new BalanceEncryptionException("Failed to decrypt balance", e);
        }
    }

    public static class BalanceEncryptionException extends RuntimeException {

        public BalanceEncryptionException(String message) {
            super(message);
        }

        public BalanceEncryptionException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
