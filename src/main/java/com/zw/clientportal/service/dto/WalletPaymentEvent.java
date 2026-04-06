package com.zw.clientportal.service.dto;

import java.math.BigDecimal;

/**
 * Kafka message payload published by the Capital One payment service on both
 * the {@code wallet-deposits} and {@code wallet-credits} topics.
 *
 * <p>The Kafka record key is the ISO 20022 {@code MsgId} — same as {@link #messageId()}.
 */
public record WalletPaymentEvent(
    String messageId,
    String senderInstitution,
    String senderName,
    String senderAccount,
    BigDecimal amount,
    String currency,
    String receiverInstitution,
    String receiverName,
    String receiverAccount
) {}
