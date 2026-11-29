--liquibase formatted sql

--changeset dev:001
-- Partner card application orders
CREATE TABLE card_orders (
    id           BIGSERIAL PRIMARY KEY,
    partner      VARCHAR(50)  NOT NULL,
    external_id  VARCHAR(64)  NOT NULL,
    order_id     VARCHAR(64)  NOT NULL,
    cus          VARCHAR(6),
    status       VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT now()
);
