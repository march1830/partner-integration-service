package ru.alfa.partner.cards;

import java.math.BigDecimal;

/**
 * Raw response model returned by the internal Core Banking system.
 * Contains sensitive and internal fields that must not be exposed to partners.
 */
public record CoreCardResponse(
        String cardId,
        String fullNumber,
        String status,
        BigDecimal balance,
        String branchCode,
        String cbInternalAccount,
        String operatorName
) {
}
