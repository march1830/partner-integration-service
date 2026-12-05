package ru.alfa.partner.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares Kafka topics with 3 partitions each for key-based ordering by customer CUS.
 */
@Configuration
public class KafkaTopicsConfig {

    public static final String BANK_TRANSACTIONS_TOPIC = "bank-transactions";
    public static final String PARTNER_BONUSES_TOPIC = "partner-bonuses";
    public static final String AUDIT_EVENTS_TOPIC = "audit-events";

    @Bean
    public NewTopic bankTransactionsTopic() {
        return TopicBuilder.name(BANK_TRANSACTIONS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic partnerBonusesTopic() {
        return TopicBuilder.name(PARTNER_BONUSES_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic auditEventsTopic() {
        return TopicBuilder.name(AUDIT_EVENTS_TOPIC).partitions(3).replicas(1).build();
    }
}
