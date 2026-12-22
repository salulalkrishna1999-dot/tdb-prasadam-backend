
ALTER TABLE customer_order
ADD COLUMN created_at TIMESTAMP WITH TIME ZONE;

UPDATE customer_order
SET created_at = CURRENT_TIMESTAMP
WHERE created_at IS NULL;

ALTER TABLE customer_order
ALTER COLUMN created_at SET NOT NULL;

CREATE INDEX idx_order_created_at_status
ON customer_order(created_at, status);
