package ru.alfa.partner.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardOrderRepository extends JpaRepository<CardOrder, Long> {

    List<CardOrder> findByExternalId(String externalId);

    List<CardOrder> findByOrderId(String orderId);
}
