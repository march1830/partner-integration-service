package ru.alfa.partner.transfer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Dedicated transactional bean for money transfers.
 * Separated from TransferService to avoid Spring Proxy self-invocation bypass.
 */
@Service
public class TransferExecutor {

    private final BankAccountRepository repository;

    public TransferExecutor(BankAccountRepository repository) {
        this.repository = repository;
    }

    /**
     * Pessimistic locking transfer: locks accounts in ascending ID order (SELECT ... FOR UPDATE)
     * to prevent both Race Condition and Deadlock.
     */
    @Transactional
    public void executePessimistic(Long fromId, Long toId, BigDecimal amount, boolean simulateDelay) {
        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        BankAccount first = repository.findByIdForUpdate(firstId).orElseThrow();
        BankAccount second = repository.findByIdForUpdate(secondId).orElseThrow();

        BankAccount from = fromId.equals(firstId) ? first : second;
        BankAccount to = toId.equals(firstId) ? first : second;

        if (simulateDelay) {
            sleepBriefly();
        }

        from.debit(amount);
        to.credit(amount);
        // Hibernate Dirty Checking automatically sends UPDATEs on transaction COMMIT
    }

    /**
     * Optimistic locking transfer: reads without DB row lock; Hibernate validates @Version on COMMIT.
     */
    @Transactional
    public void executeOptimistic(Long fromId, Long toId, BigDecimal amount, boolean simulateDelay) {
        BankAccount from = repository.findById(fromId).orElseThrow();
        BankAccount to = repository.findById(toId).orElseThrow();

        if (simulateDelay) {
            sleepBriefly();
        }

        from.debit(amount);
        to.credit(amount);
    }

    @Transactional
    public void resetDemoAccounts() {
        BankAccount acc1 = repository.findByIdForUpdate(1L).orElseThrow();
        BankAccount acc2 = repository.findByIdForUpdate(2L).orElseThrow();
        acc1.resetBalance(new BigDecimal("1000.00"));
        acc2.resetBalance(new BigDecimal("500.00"));
    }

    private void sleepBriefly() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
