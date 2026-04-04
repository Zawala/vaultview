package com.zw.clientportal.domain;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Cached balance for a single currency within a {@link Wallet}.
 *
 * <p>This is <em>not</em> the source of truth — {@link LedgerEntry} is.
 * This row is updated atomically inside the same transaction that appends a
 * {@link LedgerEntry}, so reads (dashboards, mobile app) never need to SUM the ledger.
 *
 * <p>A nightly reconciliation job compares {@code encrypted_cached_balance} against
 * the ledger-derived balance ({@code SUM(ledger_entry)}) and alerts on any discrepancy.
 * If this cache is ever corrupted it can be fully rebuilt from the ledger.
 *
 * <p>{@code encrypted_cached_balance} holds a Base64-encoded AES-256-GCM value of the
 * form {@code <IV_base64>:<ciphertext_base64>} produced by
 * {@link com.zw.clientportal.service.BalanceEncryptionService}.
 */
@Table("wallet_balance")
public class WalletBalance implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @NotNull
    @Column("wallet_phone_number")
    private String walletPhoneNumber;

    @NotNull
    private SupportedCurrency currency;

    /**
     * AES-256-GCM encrypted cached balance (BigDecimal plain-text).
     * Format: {@code <IV_base64>:<ciphertext_base64>}
     */
    @NotNull
    @Column("encrypted_cached_balance")
    private String encryptedCachedBalance;

    /** Optimistic locking — prevents concurrent cache overwrites. */
    @Version
    private Long version;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWalletPhoneNumber() {
        return walletPhoneNumber;
    }

    public void setWalletPhoneNumber(String walletPhoneNumber) {
        this.walletPhoneNumber = walletPhoneNumber;
    }

    public SupportedCurrency getCurrency() {
        return currency;
    }

    public void setCurrency(SupportedCurrency currency) {
        this.currency = currency;
    }

    public String getEncryptedCachedBalance() {
        return encryptedCachedBalance;
    }

    public void setEncryptedCachedBalance(String encryptedCachedBalance) {
        this.encryptedCachedBalance = encryptedCachedBalance;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WalletBalance)) return false;
        WalletBalance other = (WalletBalance) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "WalletBalance{id=" + id + ", walletPhoneNumber='" + walletPhoneNumber + "', currency=" + currency + "}";
    }
}
