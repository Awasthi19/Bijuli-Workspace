-- ============================================================
-- CBMS Credentials Migration
-- Apply to tenant1 through tenant8 and test
--
-- Keeps the newest existing credential in each schema,
-- removes older duplicates, removes environment column,
-- and enforces a singleton constraint (0 or 1 row).
-- ============================================================


-- ============================================================
-- tenant1
-- ============================================================

DELETE FROM tenant1.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant1.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant1.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant1.cbms_credentials ((true));


-- ============================================================
-- tenant2
-- ============================================================

DELETE FROM tenant2.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant2.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant2.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant2.cbms_credentials ((true));


-- ============================================================
-- tenant3
-- ============================================================

DELETE FROM tenant3.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant3.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant3.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant3.cbms_credentials ((true));


-- ============================================================
-- tenant4
-- ============================================================

DELETE FROM tenant4.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant4.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant4.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant4.cbms_credentials ((true));


-- ============================================================
-- tenant5
-- ============================================================

DELETE FROM tenant5.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant5.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant5.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant5.cbms_credentials ((true));


-- ============================================================
-- tenant6
-- ============================================================

DELETE FROM tenant6.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant6.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant6.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant6.cbms_credentials ((true));


-- ============================================================
-- tenant7
-- ============================================================

DELETE FROM tenant7.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant7.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant7.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant7.cbms_credentials ((true));


-- ============================================================
-- tenant8
-- ============================================================

DELETE FROM tenant8.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM tenant8.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE tenant8.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON tenant8.cbms_credentials ((true));


-- ============================================================
-- test
-- ============================================================

DELETE FROM test.cbms_credentials
WHERE id IN (
    SELECT id
    FROM (
        SELECT id,
               ROW_NUMBER() OVER (ORDER BY updated_at DESC, id DESC) AS row_number
        FROM test.cbms_credentials
    ) duplicates
    WHERE row_number > 1
);

ALTER TABLE test.cbms_credentials
    DROP COLUMN IF EXISTS environment;

CREATE UNIQUE INDEX IF NOT EXISTS uq_cbms_credentials_singleton
    ON test.cbms_credentials ((true));


-- ============================================================
-- Verification
-- ============================================================

SELECT 'tenant1' AS schema_name, COUNT(*) AS credential_count
FROM tenant1.cbms_credentials
UNION ALL
SELECT 'tenant2', COUNT(*)
FROM tenant2.cbms_credentials
UNION ALL
SELECT 'tenant3', COUNT(*)
FROM tenant3.cbms_credentials
UNION ALL
SELECT 'tenant4', COUNT(*)
FROM tenant4.cbms_credentials
UNION ALL
SELECT 'tenant5', COUNT(*)
FROM tenant5.cbms_credentials
UNION ALL
SELECT 'tenant6', COUNT(*)
FROM tenant6.cbms_credentials
UNION ALL
SELECT 'tenant7', COUNT(*)
FROM tenant7.cbms_credentials
UNION ALL
SELECT 'tenant8', COUNT(*)
FROM tenant8.cbms_credentials
UNION ALL
SELECT 'test', COUNT(*)
FROM test.cbms_credentials
ORDER BY schema_name;