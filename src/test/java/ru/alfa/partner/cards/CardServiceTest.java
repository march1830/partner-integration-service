package ru.alfa.partner.cards;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Isolated unit tests for CardService using JUnit 5 and Mockito (no Spring context or Docker needed).
 */
@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CoreBankClient coreBankClient;

    @InjectMocks
    private CardService cardService;

    @Test
    void shouldMaskCardNumberAndMapOnlyPublicFields() {
        CoreCardResponse rawCard = new CoreCardResponse(
                "card-1",
                "4276111122221234",
                "ACTIVE",
                new BigDecimal("15000.00"),
                "MSK-01",
                "4081781000000001",
                "Ivanova A.A."
        );
        when(coreBankClient.loadCardsByCus("777777")).thenReturn(List.of(rawCard));

        List<CardDto> result = cardService.getCards("777777");

        assertEquals(1, result.size());
        assertEquals("card-1", result.get(0).cardId());
        assertEquals("**** 1234", result.get(0).maskedNumber());
        assertEquals("ACTIVE", result.get(0).status());
        assertEquals(new BigDecimal("15000.00"), result.get(0).balance());

        verify(coreBankClient, times(1)).loadCardsByCus("777777");
    }

    @Test
    void shouldDelegateCardClosureToCoreBankClient() {
        cardService.closeCard("777777", "card-1");

        verify(coreBankClient, times(1)).closeCardInCore("777777", "card-1");
        verifyNoMoreInteractions(coreBankClient);
    }

    @Test
    void shouldReturnEmptyListWhenCustomerHasNoCards() {
        when(coreBankClient.loadCardsByCus("999999")).thenReturn(List.of());

        List<CardDto> result = cardService.getCards("999999");

        assertTrue(result.isEmpty());
        verify(coreBankClient, times(1)).loadCardsByCus("999999");
    }
}
