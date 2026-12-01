package ru.alfa.partner.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Offset-based pagination: returns transactions plus total page metadata
    Page<Transaction> findByCusOrderByIdDesc(String cus, Pageable pageable);

    // Keyset pagination: jumps directly to id < lastId via composite index without OFFSET
    List<Transaction> findByCusAndIdLessThanOrderByIdDesc(String cus, Long lastId, Pageable pageable);
}
