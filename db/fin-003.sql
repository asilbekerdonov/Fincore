-- FIN-003: связь accounts -> users
-- Только для тестовых данных: значения owner не переносятся,
-- все счета получает пользователь с минимальным id.
BEGIN;

ALTER TABLE accounts ADD COLUMN user_id bigint;
UPDATE accounts SET user_id = (SELECT min(id) FROM users);
UPDATE accounts SET balance = 0 WHERE balance IS NULL;

ALTER TABLE accounts
    ALTER COLUMN user_id SET NOT NULL,
    ALTER COLUMN balance TYPE numeric(19,2),
    ALTER COLUMN balance SET NOT NULL,
    ADD CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users(id),
    DROP COLUMN owner;

CREATE INDEX idx_accounts_user_id ON accounts(user_id);

COMMIT;
