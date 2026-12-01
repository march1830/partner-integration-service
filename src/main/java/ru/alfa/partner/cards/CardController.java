package ru.alfa.partner.cards;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public List<CardDto> getCards(@RequestParam String cus) {
        return cardService.getCards(cus);
    }

    @PostMapping("/close")
    public String closeCard(@RequestParam String cus, @RequestParam String cardId) {
        cardService.closeCard(cus, cardId);
        return "Card " + cardId + " closed";
    }

    @PostMapping("/core/fail")
    public String setCoreDown(@RequestParam boolean down) {
        cardService.setCoreDown(down);
        return "Core Bank down=" + down;
    }
}
