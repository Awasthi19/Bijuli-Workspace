BEGIN;

ALTER TABLE tenant1.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant2.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant3.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant4.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant5.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant6.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant7.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant8.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant9.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant10.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant11.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE tenant12.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

ALTER TABLE test.receipt_number
    ADD COLUMN IF NOT EXISTS balance_after_payment_snapshot NUMERIC(19, 2);

COMMIT;