package ru.alfa.partner.cards;

import java.math.BigDecimal;

/**
 * Public card DTO exposed to partner adapters and stored in Redis cache.
 */
public record CardDto(
        String cardId,
        String maskedNumber,
        String status,
        BigDecimal balance
) {
}
