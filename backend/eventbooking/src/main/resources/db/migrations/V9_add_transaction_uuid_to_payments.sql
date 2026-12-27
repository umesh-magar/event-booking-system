ALTER TABLE payments
ADD COLUMN transaction_uuid VARCHAR(100);

ALTER TABLE payments
ADD CONSTRAINT uq_payments_transaction_uuid
UNIQUE(provider,transaction_uuid);
