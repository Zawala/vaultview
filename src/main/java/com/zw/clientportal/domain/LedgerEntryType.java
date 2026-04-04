package com.zw.clientportal.domain;

/**
 * Business classification of a {@link LedgerEntry}.
 */
public enum LedgerEntryType {
    DEPOSIT,
    WITHDRAWAL,
    PAYMENT,
    REVERSAL,
    FEE,
    ADJUSTMENT,
}
