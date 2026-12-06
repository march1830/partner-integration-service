package ru.alfa.partner.transfer;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Simulated external anti-fraud network call.
 * Must always be called OUTSIDE @Transactional to avoid holding HikariCP DB connections.
 */
@Component
public class FraudCheckClient {

    public void checkTransfer(Long fromId, Long toId, BigDecimal amount) {
        System.out.println("[FRAUD] External HTTP check for transfer " + fromId + " -> " + toId + " (" + amount + ")...");
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[FRAUD] Transfer approved");
    }
}
