package com.zw.clientportal.domain;

/**
 * Credit or debit direction on a {@link LedgerEntry}.
 *
 * <p>Using explicit directions rather than signed amounts avoids the ambiguity of
 * whether a negative value means debit or an error.
 */
public enum Direction {
    /** Money flowing into the wallet. */
    CREDIT,
    /** Money flowing out of the wallet. */
    DEBIT,
}
