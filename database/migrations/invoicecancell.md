-- Compatibility migration for environments that already applied the initial
-- invoice-cancellation migration before the flag was moved to meter invoices.

-- tenant1
ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant1.meter_reading_charge(invoice_cancelled);


-- tenant2
ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant2.meter_reading_charge(invoice_cancelled);


-- tenant3
ALTER TABLE tenant3.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant3.meter_reading_charge(invoice_cancelled);


-- tenant4
ALTER TABLE tenant4.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant4.meter_reading_charge(invoice_cancelled);


-- tenant5
ALTER TABLE tenant5.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant5.meter_reading_charge(invoice_cancelled);


-- tenant6
ALTER TABLE tenant6.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant6.meter_reading_charge(invoice_cancelled);


-- tenant7
ALTER TABLE tenant7.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant7.meter_reading_charge(invoice_cancelled);


-- tenant8
ALTER TABLE tenant8.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON tenant8.meter_reading_charge(invoice_cancelled);


-- test
ALTER TABLE test.meter_reading_charge
    ADD COLUMN IF NOT EXISTS invoice_cancelled boolean NOT NULL DEFAULT false;

CREATE INDEX IF NOT EXISTS idx_meter_reading_invoice_cancelled
    ON test.meter_reading_charge(invoice_cancelled);