package ru.alfa.partner.transfer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Orchestrates money transfers: calls external services outside transactions
 * and delegates DB mutations to a separate transactional bean.
 */
@Service
public class TransferService {

    private final FraudCheckClient fraudCheckClient;
    private final TransferExecutor transferExecutor;
    private final BankAccountRepository repository;

    public TransferService(
            FraudCheckClient fraudCheckClient,
            TransferExecutor transferExecutor,
            BankAccountRepository repository
    ) {
        this.fraudCheckClient = fraudCheckClient;
        this.transferExecutor = transferExecutor;
        this.repository = repository;
    }

    // Correct flow: external network call is OUTSIDE @Transactional; DB work goes through TransferExecutor proxy
    public void sendMoneySafe(Long fromId, Long toId, BigDecimal amount) {
        fraudCheckClient.checkTransfer(fromId, toId, amount);
        transferExecutor.executePessimistic(fromId, toId, amount, false);
    }

    // TRAP #1 DEMO (Self-Invocation): non-transactional method calls @Transactional method in the SAME class
    public void sendMoneyBrokenSelfInvocation(Long fromId, Long toId, BigDecimal amount) {
        this.internalBrokenTransfer(fromId, toId, amount);
    }

    @Transactional
    public void internalBrokenTransfer(Long fromId, Long toId, BigDecimal amount) {
        BankAccount from = repository.findById(fromId).orElseThrow();
        from.debit(amount);
        // Each repository.save() commits its own mini-transaction because outer @Transactional was bypassed
        repository.save(from);

        throw new IllegalStateException("Simulated crash after debit! Without proxy rollback, money disappears!");
    }
}
