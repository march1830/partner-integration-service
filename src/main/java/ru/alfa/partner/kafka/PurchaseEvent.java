package ru.alfa.partner.kafka;

import java.math.BigDecimal;

/**
 * Card purchase event published to the bank-wide transactions topic.
 */
public record PurchaseEvent(
        String eventId,
        String cus,
        String cardId,
        String merchant,
        BigDecimal amount
) {
}
