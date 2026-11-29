--liquibase formatted sql

--changeset dev:003
-- Index for fast partner lookup by external_id
CREATE INDEX idx_card_orders_external_id ON card_orders (external_id);
