package com.zw.clientportal.domain;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.Instant;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * An immutable, append-only record of every money movement on a {@link Wallet}.
 *
 * <p>This is the source of truth for all balances. The {@link WalletBalance} cached
 * balance is derived from these entries and must always reconcile against them.
 *
 * <h3>Invariants enforced at the DB level</h3>
 * <ul>
 *   <li>No UPDATE or DELETE is granted on this table to the application role.</li>
 *   <li>A reversal is a new REVERSAL entry with opposite direction — never a deletion.</li>
 *   <li>{@code idempotency_key} is UNIQUE — prevents double-posting on retries.</li>
 * </ul>
 *
 * <h3>Encrypted fields</h3>
 * <p>Both {@code encrypted_amount} and {@code encrypted_balance_after} are AES-256-GCM
 * values of the form {@code <IV_base64>:<ciphertext_base64>} produced by
 * {@link com.zw.clientportal.service.BalanceEncryptionService}.
 * {@code encrypted_balance_after} is a redundant running-balance snapshot: if it ever
 * diverges from the ledger sum, tampering or a bug is indicated.
 */
@Table("ledger_entry")
public class LedgerEntry implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @NotNull
    @Column("wallet_phone_number")
    private String walletPhoneNumber;

    @NotNull
    private SupportedCurrency currency;

    @NotNull
    @Column("entry_type")
    private LedgerEntryType entryType;

    @NotNull
    private Direction direction;

    /**
     * AES-256-GCM encrypted NUMERIC(19,4) amount (always positive).
     * Format: {@code <IV_base64>:<ciphertext_base64>}
     */
    @NotNull
    @Column("encrypted_amount")
    private String encryptedAmount;

    /**
     * AES-256-GCM encrypted running balance after this entry was applied.
     * Redundant but used for reconciliation: compare against SUM(ledger) to detect tampering.
     * Format: {@code <IV_base64>:<ciphertext_base64>}
     */
    @NotNull
    @Column("encrypted_balance_after")
    private String encryptedBalanceAfter;

    /**
     * Caller-supplied or request-derived unique key.
     * Prevents double-posting when a request is retried. UNIQUE constraint in DB.
     */
    @NotNull
    @Size(max = 64)
    @Column("idempotency_key")
    private String idempotencyKey;

    /**
     * Optional reference to an external entity (e.g. a payment instruction ID).
     * Nullable.
     */
    @Size(max = 64)
    @Column("reference_id")
    private String referenceId;

    @CreatedDate
    @Column("created_at")
    private Instant createdAt;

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

    public LedgerEntryType getEntryType() {
        return entryType;
    }

    public void setEntryType(LedgerEntryType entryType) {
        this.entryType = entryType;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public String getEncryptedAmount() {
        return encryptedAmount;
    }

    public void setEncryptedAmount(String encryptedAmount) {
        this.encryptedAmount = encryptedAmount;
    }

    public String getEncryptedBalanceAfter() {
        return encryptedBalanceAfter;
    }

    public void setEncryptedBalanceAfter(String encryptedBalanceAfter) {
        this.encryptedBalanceAfter = encryptedBalanceAfter;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LedgerEntry)) return false;
        LedgerEntry other = (LedgerEntry) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return (
            "LedgerEntry{id=" +
            id +
            ", walletPhoneNumber='" +
            walletPhoneNumber +
            '\'' +
            ", currency=" +
            currency +
            ", entryType=" +
            entryType +
            ", direction=" +
            direction +
            ", idempotencyKey='" +
            idempotencyKey +
            '\'' +
            ", createdAt=" +
            createdAt +
            '}'
        );
    }
}
