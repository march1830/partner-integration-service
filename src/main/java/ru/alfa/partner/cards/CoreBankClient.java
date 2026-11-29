package ru.alfa.partner.cards;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simulated Core Banking client.
 * Imitates network latency of legacy core systems for local testing and caching benchmarks.
 */
@Component
public class CoreBankClient {

    private final Map<String, List<CoreCardResponse>> coreDatabase = new ConcurrentHashMap<>();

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

    public List<CoreCardResponse> loadCardsByCus(String cus) {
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

    private void sleepTwoSeconds() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
