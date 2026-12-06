package ru.alfa.partner.transfer;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Bank account entity with optimistic locking via @Version.
 */
@Entity
@Table(name = "bank_accounts")
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_name")
    private String ownerName;

    private BigDecimal balance;

    @Version
    private Long version;

    protected BankAccount() {
    }

    public void debit(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds on account " + id + ": balance=" + balance);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public void resetBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    public Long getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public BigDecimal getBalance() { return balance; }
    public Long getVersion() { return version; }
}
