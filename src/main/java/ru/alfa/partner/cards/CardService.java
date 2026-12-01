package ru.alfa.partner.cards;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for partner card operations, response mapping, and Redis caching.
 */
@Service
public class CardService {

    private final CoreBankClient coreBankClient;

    public CardService(CoreBankClient coreBankClient) {
        this.coreBankClient = coreBankClient;
    }

    @Cacheable(value = "cards", key = "#cus")
    public List<CardDto> getCards(String cus) {
        List<CoreCardResponse> coreCards = coreBankClient.loadCardsByCus(cus);

        List<CardDto> result = new ArrayList<>();
        for (CoreCardResponse core : coreCards) {
            result.add(toDto(core));
        }
        return result;
    }

    @CacheEvict(value = "cards", key = "#cus")
    public void closeCard(String cus, String cardId) {
        coreBankClient.closeCardInCore(cus, cardId);
    }

    private CardDto toDto(CoreCardResponse core) {
        String last4Digits = core.fullNumber().substring(core.fullNumber().length() - 4);
        String masked = "**** " + last4Digits;

        return new CardDto(
                core.cardId(),
                masked,
                core.status(),
                core.balance()
        );
    }
}
