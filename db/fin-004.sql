-- FIN-004: idempotent transfers
BEGIN;

-- 1. Колонки без NOT NULL: в таблице уже есть строки
ALTER TABLE transfers
    ADD COLUMN user_id BIGINT,
    ADD COLUMN idempotency_key UUID;

-- 2. Старые переводы: текущий владелец счёта отправителя
UPDATE transfers t
SET user_id = a.user_id
FROM accounts a
WHERE a.id = t.from_account_id;

-- 3. Старые переводы: случайный уникальный ключ
UPDATE transfers
SET idempotency_key = gen_random_uuid();

-- 4. Все строки заполнены, включаем обязательность
ALTER TABLE transfers
    ALTER COLUMN user_id SET NOT NULL,
    ALTER COLUMN idempotency_key SET NOT NULL;

-- 5. Ограничения
ALTER TABLE transfers
    ADD CONSTRAINT fk_transfers_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    ADD CONSTRAINT uk_transfers_user_idempotency_key
        UNIQUE (user_id, idempotency_key);

COMMIT;