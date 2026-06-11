### Uncancel the payment and charge [Example]

BEGIN;

-- Revert cancelCharge(8153): delete the reversal entry
DELETE FROM tenant2.ledger_entry WHERE id = 10661;

-- Un-cancel charge 8153
UPDATE tenant2.charge SET cancelled = false, cancelled_date = NULL WHERE id = 8153;

-- Revert cancelPayment(RC-HB-1228): delete the reversal entry
DELETE FROM tenant2.ledger_entry WHERE id = 10662;

-- Un-cancel the receipt
UPDATE tenant2.receipt_number SET cancelled = false, cancelled_date = NULL WHERE id = 1302;


-- Restore the 4 charge_payments
UPDATE tenant2.charge_payment SET cancelled = false WHERE id IN (4803, 4804, 4805, 4806);

-- Restore paid=true on the 4 charges covered by this receipt
UPDATE tenant2.charge
SET paid = true,
    paid_date = (
        SELECT MAX(cp.paid_date)
        FROM tenant2.charge_payment cp
        WHERE cp.charge_id = charge.id AND cp.receipt_number_id = 1302
    )
WHERE id IN (5985, 6872, 6873, 7409);

-- Verify
SELECT id, name, cancelled, cancelled_date FROM tenant2.receipt_number WHERE id = 1302;
SELECT id, cancelled, cancelled_date, paid, paid_date FROM tenant2.charge WHERE id IN (8153, 5985, 6872, 6873, 7409);
SELECT id, date, debit, credit, balance, charge_id, receipt_number_id
FROM tenant2.ledger_entry
WHERE customer_id = 38
ORDER BY id DESC LIMIT 8;
COMMIT;  -- if all looks correct
-- ROLLBACK;  -- if anything is off
