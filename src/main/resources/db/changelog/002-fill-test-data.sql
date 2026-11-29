--liquibase formatted sql

--changeset dev:002
-- Seed 1,000,000 sample partner orders for query performance benchmarking
INSERT INTO card_orders (partner, external_id, order_id, cus, status)
SELECT
    'YANDEX_MARKET',
    'ym-' || g,
    'order-' || g,
    lpad((g % 999999)::text, 6, '0'),
    'NEW'
FROM generate_series(1, 1000000) AS g;
