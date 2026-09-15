-- ============================================================
-- CBMS / VAT BILLING MIGRATION
-- Applies to:
--   tenant1
--   tenant2
--   tenant3
--   tenant4
--   tenant5
--   tenant6
--   tenant7
--   tenant8
--   test
--
-- Safe to re-run:
--   - ADD COLUMN IF NOT EXISTS
--   - CREATE TABLE IF NOT EXISTS
--   - CREATE INDEX IF NOT EXISTS
--   - CREATE OR REPLACE VIEW
--
-- Application uses:
--   spring.jpa.hibernate.ddl-auto=none
--
-- Therefore this migration must be applied manually.
-- ============================================================


-- ============================================================
-- TENANT 1
-- ============================================================

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS synced_date timestamp;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);

ALTER TABLE tenant1.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant1_meter_reading_invoice_number
    ON tenant1.meter_reading_charge(invoice_number);

CREATE INDEX IF NOT EXISTS idx_tenant1_meter_reading_sync_export
    ON tenant1.meter_reading_charge(is_synced, is_exported);

CREATE INDEX IF NOT EXISTS idx_tenant1_meter_reading_upload_date
    ON tenant1.meter_reading_charge(upload_date);


CREATE TABLE IF NOT EXISTS tenant1.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant1_cbms_credentials_active
    ON tenant1.cbms_credentials(active, updated_at DESC);


CREATE TABLE IF NOT EXISTS tenant1.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL
        REFERENCES tenant1.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant1_credit_notes_original_invoice
    ON tenant1.credit_notes(original_invoice_id);

CREATE INDEX IF NOT EXISTS idx_tenant1_credit_notes_created_at
    ON tenant1.credit_notes(created_at);


CREATE TABLE IF NOT EXISTS tenant1.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant1_audit_trail_timestamp
    ON tenant1.audit_trail(timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_tenant1_audit_trail_invoice
    ON tenant1.audit_trail(invoice_number);

CREATE INDEX IF NOT EXISTS idx_tenant1_audit_trail_action
    ON tenant1.audit_trail(action);


CREATE OR REPLACE VIEW tenant1.cbms_synced_invoices AS
SELECT
    c.id,
    c.customer_id,
    m.invoice_number,
    m.upload_date,
    c.amount,
    m.is_synced,
    m.is_exported,
    m.last_sync_attempt,
    m.cbms_last_error
FROM tenant1.charge c
JOIN tenant1.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL
  AND c.cancelled = false
  AND m.is_synced = true;


CREATE OR REPLACE VIEW tenant1.cbms_unsynced_invoices AS
SELECT
    c.id,
    c.customer_id,
    m.invoice_number,
    m.upload_date,
    c.amount,
    m.is_synced,
    m.is_exported,
    m.last_sync_attempt,
    m.cbms_last_error
FROM tenant1.charge c
JOIN tenant1.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL
  AND c.cancelled = false
  AND m.is_synced = false;


CREATE OR REPLACE VIEW tenant1.cbms_retry_invoices AS
SELECT *
FROM tenant1.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 2
-- ============================================================

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS synced_date timestamp;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);

ALTER TABLE tenant2.meter_reading_charge
    ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant2_meter_reading_invoice_number
    ON tenant2.meter_reading_charge(invoice_number);

CREATE INDEX IF NOT EXISTS idx_tenant2_meter_reading_sync_export
    ON tenant2.meter_reading_charge(is_synced, is_exported);

CREATE INDEX IF NOT EXISTS idx_tenant2_meter_reading_upload_date
    ON tenant2.meter_reading_charge(upload_date);


CREATE TABLE IF NOT EXISTS tenant2.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant2_cbms_credentials_active
    ON tenant2.cbms_credentials(active, updated_at DESC);


CREATE TABLE IF NOT EXISTS tenant2.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL
        REFERENCES tenant2.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant2_credit_notes_original_invoice
    ON tenant2.credit_notes(original_invoice_id);

CREATE INDEX IF NOT EXISTS idx_tenant2_credit_notes_created_at
    ON tenant2.credit_notes(created_at);


CREATE TABLE IF NOT EXISTS tenant2.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant2_audit_trail_timestamp
    ON tenant2.audit_trail(timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_tenant2_audit_trail_invoice
    ON tenant2.audit_trail(invoice_number);

CREATE INDEX IF NOT EXISTS idx_tenant2_audit_trail_action
    ON tenant2.audit_trail(action);


CREATE OR REPLACE VIEW tenant2.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant2.charge c
JOIN tenant2.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL
  AND c.cancelled = false
  AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant2.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant2.charge c
JOIN tenant2.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL
  AND c.cancelled = false
  AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant2.cbms_retry_invoices AS
SELECT *
FROM tenant2.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 3
-- ============================================================

ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant3.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant3_meter_reading_invoice_number ON tenant3.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant3_meter_reading_sync_export ON tenant3.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant3_meter_reading_upload_date ON tenant3.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant3.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant3_cbms_credentials_active
    ON tenant3.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant3.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant3.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant3_credit_notes_original_invoice ON tenant3.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant3_credit_notes_created_at ON tenant3.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant3.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant3_audit_trail_timestamp ON tenant3.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant3_audit_trail_invoice ON tenant3.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant3_audit_trail_action ON tenant3.audit_trail(action);

CREATE OR REPLACE VIEW tenant3.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant3.charge c
JOIN tenant3.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant3.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant3.charge c
JOIN tenant3.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant3.cbms_retry_invoices AS
SELECT * FROM tenant3.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 4
-- ============================================================

ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant4.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant4_meter_reading_invoice_number ON tenant4.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant4_meter_reading_sync_export ON tenant4.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant4_meter_reading_upload_date ON tenant4.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant4.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant4_cbms_credentials_active
    ON tenant4.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant4.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant4.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant4_credit_notes_original_invoice ON tenant4.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant4_credit_notes_created_at ON tenant4.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant4.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant4_audit_trail_timestamp ON tenant4.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant4_audit_trail_invoice ON tenant4.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant4_audit_trail_action ON tenant4.audit_trail(action);

CREATE OR REPLACE VIEW tenant4.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant4.charge c
JOIN tenant4.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant4.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant4.charge c
JOIN tenant4.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant4.cbms_retry_invoices AS
SELECT * FROM tenant4.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 5
-- ============================================================

ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant5.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant5_meter_reading_invoice_number ON tenant5.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant5_meter_reading_sync_export ON tenant5.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant5_meter_reading_upload_date ON tenant5.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant5.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant5_cbms_credentials_active
    ON tenant5.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant5.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant5.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant5_credit_notes_original_invoice ON tenant5.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant5_credit_notes_created_at ON tenant5.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant5.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant5_audit_trail_timestamp ON tenant5.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant5_audit_trail_invoice ON tenant5.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant5_audit_trail_action ON tenant5.audit_trail(action);

CREATE OR REPLACE VIEW tenant5.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant5.charge c
JOIN tenant5.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant5.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant5.charge c
JOIN tenant5.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant5.cbms_retry_invoices AS
SELECT * FROM tenant5.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 6
-- ============================================================

ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant6.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant6_meter_reading_invoice_number ON tenant6.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant6_meter_reading_sync_export ON tenant6.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant6_meter_reading_upload_date ON tenant6.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant6.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant6_cbms_credentials_active
    ON tenant6.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant6.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant6.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant6_credit_notes_original_invoice ON tenant6.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant6_credit_notes_created_at ON tenant6.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant6.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant6_audit_trail_timestamp ON tenant6.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant6_audit_trail_invoice ON tenant6.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant6_audit_trail_action ON tenant6.audit_trail(action);

CREATE OR REPLACE VIEW tenant6.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant6.charge c
JOIN tenant6.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant6.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant6.charge c
JOIN tenant6.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant6.cbms_retry_invoices AS
SELECT * FROM tenant6.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 7
-- ============================================================

ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant7.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant7_meter_reading_invoice_number ON tenant7.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant7_meter_reading_sync_export ON tenant7.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant7_meter_reading_upload_date ON tenant7.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant7.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant7_cbms_credentials_active
    ON tenant7.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant7.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant7.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant7_credit_notes_original_invoice ON tenant7.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant7_credit_notes_created_at ON tenant7.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant7.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant7_audit_trail_timestamp ON tenant7.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant7_audit_trail_invoice ON tenant7.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant7_audit_trail_action ON tenant7.audit_trail(action);

CREATE OR REPLACE VIEW tenant7.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant7.charge c
JOIN tenant7.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant7.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant7.charge c
JOIN tenant7.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant7.cbms_retry_invoices AS
SELECT * FROM tenant7.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TENANT 8
-- ============================================================

ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE tenant8.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_tenant8_meter_reading_invoice_number ON tenant8.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant8_meter_reading_sync_export ON tenant8.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_tenant8_meter_reading_upload_date ON tenant8.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS tenant8.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_tenant8_cbms_credentials_active
    ON tenant8.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS tenant8.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES tenant8.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant8_credit_notes_original_invoice ON tenant8.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_tenant8_credit_notes_created_at ON tenant8.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS tenant8.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_tenant8_audit_trail_timestamp ON tenant8.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_tenant8_audit_trail_invoice ON tenant8.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_tenant8_audit_trail_action ON tenant8.audit_trail(action);

CREATE OR REPLACE VIEW tenant8.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant8.charge c
JOIN tenant8.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW tenant8.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM tenant8.charge c
JOIN tenant8.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW tenant8.cbms_retry_invoices AS
SELECT * FROM tenant8.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- TEST SCHEMA
-- ============================================================

ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS print_count integer NOT NULL DEFAULT 0;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS is_synced boolean NOT NULL DEFAULT false;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS last_sync_attempt timestamp;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS synced_date timestamp;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS exported_date timestamp;
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_response_code varchar(32);
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_message varchar(2000);
ALTER TABLE test.meter_reading_charge ADD COLUMN IF NOT EXISTS cbms_last_error varchar(2000);

CREATE INDEX IF NOT EXISTS idx_test_meter_reading_invoice_number ON test.meter_reading_charge(invoice_number);
CREATE INDEX IF NOT EXISTS idx_test_meter_reading_sync_export ON test.meter_reading_charge(is_synced, is_exported);
CREATE INDEX IF NOT EXISTS idx_test_meter_reading_upload_date ON test.meter_reading_charge(upload_date);

CREATE TABLE IF NOT EXISTS test.cbms_credentials (
    id bigserial PRIMARY KEY,
    username varchar(150) NOT NULL,
    pan varchar(20) NOT NULL,
    password varchar(1000) NOT NULL,
    base_url varchar(300) NOT NULL DEFAULT 'https://cbapi.ird.gov.np',
    active boolean NOT NULL DEFAULT true,
    created_at timestamp NOT NULL,
    updated_at timestamp NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_test_cbms_credentials_active
    ON test.cbms_credentials(active, updated_at DESC);

CREATE TABLE IF NOT EXISTS test.credit_notes (
    id bigserial PRIMARY KEY,
    credit_note_number varchar(60) NOT NULL UNIQUE,
    original_invoice_id bigint NOT NULL REFERENCES test.meter_reading_charge(id),
    credit_note_date date NOT NULL,
    reason varchar(1000) NOT NULL,
    customer_name varchar(255),
    taxable_amount numeric(14,2) NOT NULL,
    vat_amount numeric(14,2) NOT NULL,
    total numeric(14,2) NOT NULL,
    created_at timestamp NOT NULL,
    created_by varchar(150) NOT NULL,
    is_synced boolean NOT NULL DEFAULT false,
    last_sync_attempt timestamp,
    cbms_response_code varchar(32),
    cbms_message varchar(2000),
    cbms_last_error varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_test_credit_notes_original_invoice ON test.credit_notes(original_invoice_id);
CREATE INDEX IF NOT EXISTS idx_test_credit_notes_created_at ON test.credit_notes(created_at);

CREATE TABLE IF NOT EXISTS test.audit_trail (
    id bigserial PRIMARY KEY,
    entity_type varchar(40) NOT NULL,
    entity_id bigint,
    action varchar(80) NOT NULL,
    user_id varchar(150),
    invoice_number varchar(50),
    timestamp timestamp NOT NULL,
    old_value text,
    new_value text,
    metadata text,
    success boolean NOT NULL,
    error_message varchar(2000)
);

CREATE INDEX IF NOT EXISTS idx_test_audit_trail_timestamp ON test.audit_trail(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_test_audit_trail_invoice ON test.audit_trail(invoice_number);
CREATE INDEX IF NOT EXISTS idx_test_audit_trail_action ON test.audit_trail(action);

CREATE OR REPLACE VIEW test.cbms_synced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM test.charge c
JOIN test.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = true;

CREATE OR REPLACE VIEW test.cbms_unsynced_invoices AS
SELECT c.id, c.customer_id, m.invoice_number, m.upload_date,
       c.amount, m.is_synced, m.is_exported,
       m.last_sync_attempt, m.cbms_last_error
FROM test.charge c
JOIN test.meter_reading_charge m ON m.id = c.id
WHERE m.invoice_number IS NOT NULL AND c.cancelled = false AND m.is_synced = false;

CREATE OR REPLACE VIEW test.cbms_retry_invoices AS
SELECT * FROM test.cbms_unsynced_invoices
WHERE last_sync_attempt IS NOT NULL;


-- ============================================================
-- VERIFICATION
-- ============================================================

-- CBMS credentials are a singleton per tenant. Keep the newest existing row,
-- remove older duplicates, remove the obsolete environment column, and make
-- the one-row rule enforceable by PostgreSQL.
DO $$
DECLARE
    tenant_schema text;
BEGIN
    FOREACH tenant_schema IN ARRAY ARRAY[
        'tenant1', 'tenant2', 'tenant3', 'tenant4', 'tenant5',
        'tenant6', 'tenant7', 'tenant8', 'test'
    ] LOOP
        EXECUTE format($sql$
            DELETE FROM %I.cbms_credentials
            WHERE id IN (
                SELECT id
                FROM (
                    SELECT id,
                           ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
                    FROM %I.cbms_credentials
                ) duplicates
                WHERE row_number > 1
            )
        $sql$, tenant_schema, tenant_schema);
        EXECUTE format('ALTER TABLE %I.cbms_credentials DROP COLUMN IF EXISTS environment', tenant_schema);
        EXECUTE format(
            'CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton ON %I.cbms_credentials ((true))',
            tenant_schema
        );
    END LOOP;
END $$;

-- Check that all expected schemas exist
SELECT schema_name
FROM information_schema.schemata
WHERE schema_name IN (
    'tenant1',
    'tenant2',
    'tenant3',
    'tenant4',
    'tenant5',
    'tenant6',
    'tenant7',
    'tenant8',
    'test'
)
ORDER BY schema_name;


-- Check required columns
SELECT
    table_schema,
    table_name,
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_schema IN (
    'tenant1',
    'tenant2',
    'tenant3',
    'tenant4',
    'tenant5',
    'tenant6',
    'tenant7',
    'tenant8',
    'test'
)
AND table_name = 'meter_reading_charge'
AND column_name IN (
    'print_count',
    'is_synced',
    'is_exported',
    'last_sync_attempt',
    'synced_date',
    'exported_date',
    'cbms_response_code',
    'cbms_message',
    'cbms_last_error'
)
ORDER BY table_schema, column_name;


-- Check required tables
SELECT
    table_schema,
    table_name
FROM information_schema.tables
WHERE table_schema IN (
    'tenant1',
    'tenant2',
    'tenant3',
    'tenant4',
    'tenant5',
    'tenant6',
    'tenant7',
    'tenant8',
    'test'
)
AND table_name IN (
    'cbms_credentials',
    'credit_notes',
    'audit_trail'
)
ORDER BY table_schema, table_name;


-- Check required views
SELECT
    table_schema,
    table_name AS view_name
FROM information_schema.views
WHERE table_schema IN (
    'tenant1',
    'tenant2',
    'tenant3',
    'tenant4',
    'tenant5',
    'tenant6',
    'tenant7',
    'tenant8',
    'test'
)
AND table_name IN (
    'cbms_synced_invoices',
    'cbms_unsynced_invoices',
    'cbms_retry_invoices'
)
ORDER BY table_schema, table_name;


-- Check indexes created for meter_reading_charge
SELECT
    schemaname,
    tablename,
    indexname
FROM pg_indexes
WHERE schemaname IN (
    'tenant1',
    'tenant2',
    'tenant3',
    'tenant4',
    'tenant5',
    'tenant6',
    'tenant7',
    'tenant8',
    'test'
)
AND (
    indexname LIKE '%meter_reading%'
    OR indexname LIKE '%cbms_credentials%'
    OR indexname LIKE '%credit_notes%'
    OR indexname LIKE '%audit_trail%'
)
ORDER BY schemaname, tablename, indexname;
