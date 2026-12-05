package ru.alfa.partner.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Listens to bank-wide card transactions, filters qualifying partner purchases (>= 500 RUB),
 * forwards them to the internal partner bonus topic, and emits an audit event.
 */
@Service
public class TransactionObserver {

    private static final BigDecimal MIN_BONUS_AMOUNT = new BigDecimal("500.00");

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionObserver(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = KafkaTopicsConfig.BANK_TRANSACTIONS_TOPIC, groupId = "transaction-observer-group")
    public void onBankTransaction(
            PurchaseEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition
    ) {
        System.out.println("[OBSERVER] Received purchase from partition " + partition + ": " + event);

        if (event.amount().compareTo(MIN_BONUS_AMOUNT) < 0) {
            System.out.println("[OBSERVER] Skipped: amount " + event.amount() + " is below 500.00 RUB");
            return;
        }

        // Forward qualifying purchase using CUS as key to preserve per-customer ordering
        kafkaTemplate.send(KafkaTopicsConfig.PARTNER_BONUSES_TOPIC, event.cus(), event);

        // Publish audit record
        AuditEvent audit = new AuditEvent(
                "PARTNER_BONUS_QUALIFIED",
                event.cus(),
                "Purchase " + event.eventId() + " at " + event.merchant() + " for " + event.amount()
        );
        kafkaTemplate.send(KafkaTopicsConfig.AUDIT_EVENTS_TOPIC, event.cus(), audit);
    }

    @KafkaListener(topics = KafkaTopicsConfig.AUDIT_EVENTS_TOPIC, groupId = "audit-logger-group")
    public void onAuditEvent(AuditEvent audit) {
        System.out.println("[AUDIT] Recorded event: " + audit);
    }
}
