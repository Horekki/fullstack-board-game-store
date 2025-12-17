-- Миграция V3: Добавление 6-значного кода для самовывоза заказов

ALTER TABLE orders
ADD COLUMN pickup_code VARCHAR(6) UNIQUE;

-- Генерируем коды для существующих заказов (если есть)
UPDATE orders
SET pickup_code = LPAD(FLOOR(RAND() * 1000000), 6, '0')
WHERE pickup_code IS NULL;

