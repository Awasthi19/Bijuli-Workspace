-- ============================================================
-- Apply migration to all tenant schemas + test schema.
-- Application uses ddl-auto=none.
-- ============================================================


-- ============================================================
-- tenant1
-- ============================================================

ALTER TABLE tenant1.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant1.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant1.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant1.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant2
-- ============================================================

ALTER TABLE tenant2.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant2.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant2.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant2.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant3
-- ============================================================

ALTER TABLE tenant3.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant3.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant3.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant3.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant4
-- ============================================================

ALTER TABLE tenant4.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant4.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant4.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant4.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant5
-- ============================================================

ALTER TABLE tenant5.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant5.credit_notes
    ADD COLUMN IF NOT NULL DEFAULT false;

ALTER TABLE tenant5.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant5.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant6
-- ============================================================

ALTER TABLE tenant6.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant6.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant6.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant6.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant7
-- ============================================================

ALTER TABLE tenant7.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant7.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant7.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant7.credit_notes(is_exported, exported_date);


-- ============================================================
-- tenant8
-- ============================================================

ALTER TABLE tenant8.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE tenant8.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE tenant8.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON tenant8.credit_notes(is_exported, exported_date);


-- ============================================================
-- test
-- ============================================================

ALTER TABLE test.branches
    ADD COLUMN IF NOT EXISTS pan_number varchar(50);

ALTER TABLE test.credit_notes
    ADD COLUMN IF NOT EXISTS is_exported boolean NOT NULL DEFAULT false;

ALTER TABLE test.credit_notes
    ADD COLUMN IF NOT EXISTS exported_date timestamp;

CREATE INDEX IF NOT EXISTS idx_credit_notes_exported
    ON test.credit_notes(is_exported, exported_date);