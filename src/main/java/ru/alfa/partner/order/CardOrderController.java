package ru.alfa.partner.order;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class CardOrderController {

    private final CardOrderRepository repository;

    public CardOrderController(CardOrderRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CardOrder> byExternalId(@RequestParam String externalId) {
        return repository.findByExternalId(externalId);
    }

    @GetMapping("/by-order")
    public List<CardOrder> byOrderId(@RequestParam String orderId) {
        return repository.findByOrderId(orderId);
    }
}
