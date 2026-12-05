package ru.alfa.partner.kafka;

import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Partner adapter consumer that sends promo code emails for qualifying purchases.
 * Guarantees idempotency by eventId and routes failed deliveries to DLQ after retries.
 */
@Service
public class PromoEmailConsumer {

    // Tracks processed eventIds to guarantee idempotency under at-least-once delivery
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    private volatile boolean emailServerDown = false;

    public void setEmailServerDown(boolean down) {
        this.emailServerDown = down;
        System.out.println("[EMAIL] Outage simulation set to: emailServerDown=" + down);
    }

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000),
            dltTopicSuffix = "-dlq",
            numPartitions = "3",
            replicationFactor = "1"
    )
    @KafkaListener(topics = KafkaTopicsConfig.PARTNER_BONUSES_TOPIC, groupId = "promo-email-group")
    public void sendPromoEmail(PurchaseEvent event) {
        if (processedEventIds.contains(event.eventId())) {
            System.out.println("[EMAIL] Duplicate eventId=" + event.eventId() + " skipped (idempotent)");
            return;
        }

        if (emailServerDown) {
            System.out.println("[EMAIL] ERROR! Mail server is down for eventId=" + event.eventId());
            throw new IllegalStateException("SMTP server is unavailable");
        }

        processedEventIds.add(event.eventId());
        System.out.println("[EMAIL] SUCCESS! Sent promo code ALFA-500 to CUS=" + event.cus()
                + " for purchase at " + event.merchant());
    }

    @DltHandler
    public void handleDlq(PurchaseEvent event) {
        System.out.println("[DLQ] Routed failed bonus message to partner-bonuses-dlq: " + event);
    }
}
