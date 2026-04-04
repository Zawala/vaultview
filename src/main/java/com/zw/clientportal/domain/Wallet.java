package com.zw.clientportal.domain;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A wallet identified by the owner's phone number.
 *
 * <p>Balances are never stored here directly. The source of truth is {@link LedgerEntry}.
 * Per-currency cached balances (for fast reads) live in {@link WalletBalance} and are
 * updated atomically inside the same transaction that appends a {@link LedgerEntry}.
 *
 * <p>{@code version} provides optimistic locking: every debit/credit bumps the version,
 * so concurrent modifications are detected and retried rather than silently overwriting.
 */
@Table("wallet")
public class Wallet extends AbstractAuditingEntity<String> {

    private static final long serialVersionUID = 1L;

    /** E.164 format, e.g. +263771234567 */
    @Id
    @NotNull
    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$")
    @Size(max = 20)
    @Column("phone_number")
    private String phoneNumber;

    @NotNull
    private WalletStatus status = WalletStatus.ACTIVE;

    /**
     * Incremented on every debit/credit. Used for optimistic locking:
     * {@code UPDATE wallet SET version = version+1 WHERE phone_number = ? AND version = ?}
     */
    @Version
    private Long version;

    @Override
    public String getId() {
        return phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public WalletStatus getStatus() {
        return status;
    }

    public void setStatus(WalletStatus status) {
        this.status = status;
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
        if (!(o instanceof Wallet)) return false;
        Wallet other = (Wallet) o;
        return phoneNumber != null && phoneNumber.equals(other.phoneNumber);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Wallet{phoneNumber='" + phoneNumber + "', status=" + status + "}";
    }
}
