package com.zw.clientportal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties specific to Client Portal.
 * <p>
 * Properties are configured in the {@code application.yml} file.
 * See {@link tech.jhipster.config.JHipsterProperties} for a good example.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {

    private final Wallet wallet = new Wallet();

    public Wallet getWallet() {
        return wallet;
    }

    public static class Wallet {

        /**
         * Base64-encoded 256-bit (32-byte) AES key used to encrypt wallet balances.
         * Generate with: {@code openssl rand -base64 32}
         */
        private String balanceEncryptionKey;

        public String getBalanceEncryptionKey() {
            return balanceEncryptionKey;
        }

        public void setBalanceEncryptionKey(String balanceEncryptionKey) {
            this.balanceEncryptionKey = balanceEncryptionKey;
        }
    }
    // jhipster-needle-application-properties-property

    // jhipster-needle-application-properties-property-getter

    // jhipster-needle-application-properties-property-class
}
