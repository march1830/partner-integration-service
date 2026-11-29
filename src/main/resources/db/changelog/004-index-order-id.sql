--liquibase formatted sql

--changeset dev:004
-- Index for fast partner lookup by order_id
CREATE INDEX idx_card_orders_order_id ON card_orders (order_id);
