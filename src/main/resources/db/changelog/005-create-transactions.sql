--liquibase formatted sql

--changeset dev:005
-- Card transaction history for partner personal account
CREATE TABLE transactions (
    id          BIGSERIAL PRIMARY KEY,
    cus         VARCHAR(6)     NOT NULL,
    card_id     VARCHAR(32)    NOT NULL,
    merchant    VARCHAR(100)   NOT NULL,
    amount      NUMERIC(12, 2) NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT now()
);

-- Composite index for fast pagination by customer ordered from newest to oldest
CREATE INDEX idx_transactions_cus_id ON transactions (cus, id DESC);

-- Seed 50 sample transactions for customer CUS=777777
INSERT INTO transactions (cus, card_id, merchant, amount, created_at)
SELECT
    '777777',
    CASE WHEN g % 2 = 0 THEN 'card-1' ELSE 'card-2' END,
    CASE (g % 4)
        WHEN 0 THEN 'Yandex Market'
        WHEN 1 THEN 'Pyaterochka'
        WHEN 2 THEN 'RZD'
        ELSE 'Uchi.ru'
    END,
    (g * 100 + 50)::NUMERIC(12, 2),
    now() - (50 - g) * interval '1 hour'
FROM generate_series(1, 50) AS g;
