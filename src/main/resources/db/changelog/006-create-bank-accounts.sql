--liquibase formatted sql

--changeset dev:006
-- Bank accounts table with optimistic locking version column
CREATE TABLE bank_accounts (
    id          BIGSERIAL      PRIMARY KEY,
    owner_name  VARCHAR(100)   NOT NULL,
    balance     NUMERIC(12, 2) NOT NULL,
    version     BIGINT         NOT NULL DEFAULT 0
);

INSERT INTO bank_accounts (owner_name, balance, version) VALUES
    ('Ivanov', 1000.00, 0),
    ('Petrov',  500.00, 0);
