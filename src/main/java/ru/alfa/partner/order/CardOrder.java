package ru.alfa.partner.order;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Partner card application order stored in PostgreSQL.
 */
@Entity
@Table(name = "card_orders")
public class CardOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String partner;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "order_id")
    private String orderId;

    private String cus;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected CardOrder() {
    }

    public Long getId() { return id; }
    public String getPartner() { return partner; }
    public String getExternalId() { return externalId; }
    public String getOrderId() { return orderId; }
    public String getCus() { return cus; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
