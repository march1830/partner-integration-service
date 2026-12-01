package ru.alfa.partner.cards;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simulated Core Banking client.
 * Imitates network latency and outages of legacy core systems for caching and resilience testing.
 */
@Component
public class CoreBankClient {

    private final Map<String, List<CoreCardResponse>> coreDatabase = new ConcurrentHashMap<>();

    // Volatile flag to simulate Core Bank outages across concurrent HTTP threads
    private volatile boolean coreDown = false;

    public CoreBankClient() {
        List<CoreCardResponse> cards = new ArrayList<>();
        cards.add(new CoreCardResponse(
                "card-1", "4276111122221234", "ACTIVE", new BigDecimal("15000.00"),
                "MSK-01", "4081781000000001", "Ivanova A.A."
        ));
        cards.add(new CoreCardResponse(
                "card-2", "5469333344445678", "ACTIVE", new BigDecimal("500.50"),
                "MSK-01", "4081781000000002", "Petrov B.B."
        ));
        coreDatabase.put("777777", cards);
    }

    public void setCoreDown(boolean down) {
        this.coreDown = down;
        System.out.println("[CORE] Outage simulation set to: coreDown=" + down);
    }

    @CircuitBreaker(name = "coreBank", fallbackMethod = "fallbackCards")
    public List<CoreCardResponse> loadCardsByCus(String cus) {
        if (coreDown) {
            System.out.println("[CORE] ERROR! Core Bank is unavailable for CUS=" + cus);
            throw new IllegalStateException("Core Bank is unavailable");
        }
        System.out.println("[CORE] Fetching cards for CUS=" + cus + " (simulated 2s latency)...");
        sleepTwoSeconds();
        return coreDatabase.getOrDefault(cus, List.of());
    }

    public void closeCardInCore(String cus, String cardId) {
        System.out.println("[CORE] Closing card " + cardId + " for CUS=" + cus);
        List<CoreCardResponse> cards = coreDatabase.get(cus);
        if (cards == null) {
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            CoreCardResponse old = cards.get(i);
            if (old.cardId().equals(cardId)) {
                cards.set(i, new CoreCardResponse(
                        old.cardId(), old.fullNumber(), "CLOSED", old.balance(),
                        old.branchCode(), old.cbInternalAccount(), old.operatorName()
                ));
            }
        }
    }

    private List<CoreCardResponse> fallbackCards(String cus, Throwable ex) {
        System.out.println("[CIRCUIT BREAKER] Fallback for CUS=" + cus + ", reason: " + ex.getMessage());
        return List.of();
    }

    private void sleepTwoSeconds() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
