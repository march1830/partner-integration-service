package ru.alfa.partner.transactions;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Single card transaction record stored in PostgreSQL.
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cus;

    @Column(name = "card_id")
    private String cardId;

    private String merchant;

    private BigDecimal amount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Transaction() {
    }

    public Long getId() { return id; }
    public String getCus() { return cus; }
    public String getCardId() { return cardId; }
    public String getMerchant() { return merchant; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
