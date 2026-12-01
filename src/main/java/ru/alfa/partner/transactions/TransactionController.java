package ru.alfa.partner.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionRepository repository;

    public TransactionController(TransactionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<Transaction> getPage(
            @RequestParam String cus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return repository.findByCusOrderByIdDesc(cus, PageRequest.of(page, size));
    }

    @GetMapping("/feed")
    public List<Transaction> getFeed(
            @RequestParam String cus,
            @RequestParam(required = false) Long lastId,
            @RequestParam(defaultValue = "5") int size
    ) {
        long cursor = Long.MAX_VALUE;
        if (lastId != null) {
            cursor = lastId;
        }
        return repository.findByCusAndIdLessThanOrderByIdDesc(cus, cursor, PageRequest.of(0, size));
    }

    @GetMapping("/{id}")
    public Transaction getById(@PathVariable Long id) {
        Optional<Transaction> found = repository.findById(id);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found: " + id);
        }
        return found.get();
    }
}
