package ru.alfa.partner.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/kafka")
public class KafkaPurchaseController {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PromoEmailConsumer promoEmailConsumer;

    public KafkaPurchaseController(
            KafkaTemplate<String, Object> kafkaTemplate,
            PromoEmailConsumer promoEmailConsumer
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.promoEmailConsumer = promoEmailConsumer;
    }

    @PostMapping("/purchase")
    public String simulatePurchase(
            @RequestParam String cus,
            @RequestParam String merchant,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String eventId
    ) {
        String id = eventId;
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        PurchaseEvent event = new PurchaseEvent(id, cus, "card-1", merchant, amount);

        // Key = cus guarantees all events of the same customer land in the same Kafka partition
        kafkaTemplate.send(KafkaTopicsConfig.BANK_TRANSACTIONS_TOPIC, cus, event);
        return "Published purchase event " + id + " to Kafka";
    }

    @PostMapping("/email/fail")
    public String setEmailDown(@RequestParam boolean down) {
        promoEmailConsumer.setEmailServerDown(down);
        return "Email server down=" + down;
    }
}
