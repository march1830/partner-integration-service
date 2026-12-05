package ru.alfa.partner.kafka;

/**
 * Audit trail event published for compliance tracking.
 */
public record AuditEvent(
        String eventType,
        String cus,
        String details
) {
}
