package ru.alfa.partner.transfer;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;
    private final TransferExecutor transferExecutor;
    private final BankAccountRepository repository;

    public TransferController(
            TransferService transferService,
            TransferExecutor transferExecutor,
            BankAccountRepository repository
    ) {
        this.transferService = transferService;
        this.transferExecutor = transferExecutor;
        this.repository = repository;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAccounts() {
        return repository.findAll();
    }

    @PostMapping("/reset")
    public List<BankAccount> resetAccounts() {
        transferExecutor.resetDemoAccounts();
        return repository.findAll();
    }

    @PostMapping("/send")
    public String sendMoney(
            @RequestParam Long fromId,
            @RequestParam Long toId,
            @RequestParam BigDecimal amount
    ) {
        transferService.sendMoneySafe(fromId, toId, amount);
        return "Transferred " + amount + " from " + fromId + " to " + toId;
    }

    @PostMapping("/broken-self-invocation")
    public String brokenSelfInvocation(
            @RequestParam Long fromId,
            @RequestParam Long toId,
            @RequestParam BigDecimal amount
    ) {
        try {
            transferService.sendMoneyBrokenSelfInvocation(fromId, toId, amount);
        } catch (RuntimeException ex) {
            return "CRASHED (check /transfers/accounts — money vanished!): " + ex.getMessage();
        }
        return "Done";
    }

    // Launches 2 parallel threads attempting to withdraw 600 RUB each from account 1 (balance 1000 RUB)
    @PostMapping("/race-test")
    public List<String> runRaceTest(@RequestParam(defaultValue = "pessimistic") String mode) throws Exception {
        transferExecutor.resetDemoAccounts();
        BigDecimal amount = new BigDecimal("600.00");

        List<String> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<String> thread1 = pool.submit(() -> runSingleAttempt("Thread-1", mode, amount));
            Future<String> thread2 = pool.submit(() -> runSingleAttempt("Thread-2", mode, amount));

            results.add(thread1.get());
            results.add(thread2.get());
        }
        return results;
    }

    private String runSingleAttempt(String threadName, String mode, BigDecimal amount) {
        try {
            if ("optimistic".equalsIgnoreCase(mode)) {
                transferExecutor.executeOptimistic(1L, 2L, amount, true);
            } else {
                transferExecutor.executePessimistic(1L, 2L, amount, true);
            }
            return threadName + ": SUCCESS (transferred 600.00)";
        } catch (Exception ex) {
            return threadName + ": REJECTED -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }
    }
}
