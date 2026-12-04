BEGIN;

-- 1. Update tenant registry
ALTER TABLE platform.tenants
    ADD COLUMN IF NOT EXISTS utility_type VARCHAR(20)
        NOT NULL DEFAULT 'BIDDHUT';

-- Dummy tenants belong to their own JSONB store; do not add dummy data to
-- the real platform tenant registry.
ALTER TABLE platform.tenants
    DROP COLUMN IF EXISTS dummy;

UPDATE platform.tenants
SET utility_type = 'BIDDHUT'
WHERE utility_type IS NULL
   OR utility_type NOT IN ('BIDDHUT', 'KHANEPANI');

ALTER TABLE platform.tenants
    DROP CONSTRAINT IF EXISTS tenants_utility_type_check;

ALTER TABLE platform.tenants
    ADD CONSTRAINT tenants_utility_type_check
    CHECK (utility_type IN ('BIDDHUT', 'KHANEPANI'));

CREATE TABLE IF NOT EXISTS platform.dummy_tenants (
    id BIGSERIAL PRIMARY KEY,
    data JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

UPDATE platform.dummy_tenants
SET data = data || jsonb_build_object('identifier', 'dummy' || id::text)
WHERE NOT (data ? 'identifier');

-- 2. Remove charge relationship from payments
ALTER TABLE platform.tenant_payments
    DROP COLUMN IF EXISTS charge_id;

-- 3. Create charge types
CREATE TABLE IF NOT EXISTS platform.charge_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    hosting BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX IF NOT EXISTS charge_types_name_unique
    ON platform.charge_types (LOWER(name));

-- 4. Insert default charge types
INSERT INTO platform.charge_types (name, hosting)
VALUES
    ('Hosting Charge', TRUE),
    ('Software Installation', FALSE),
    ('Hardware Commission', FALSE)
ON CONFLICT DO NOTHING;

-- 5. Update tenant charges
ALTER TABLE platform.tenant_charges
    ADD COLUMN IF NOT EXISTS charge_type_id BIGINT
        REFERENCES platform.charge_types(id),
    ADD COLUMN IF NOT EXISTS reference VARCHAR(200),
    ADD COLUMN IF NOT EXISTS from_month_bs VARCHAR(7),
    ADD COLUMN IF NOT EXISTS to_month_bs VARCHAR(7),
    ADD COLUMN IF NOT EXISTS monthly_rate NUMERIC(14,2);

-- 6. Create tenant hosting plans
CREATE TABLE IF NOT EXISTS platform.tenant_hosting_plans (
    tenant_identifier VARCHAR(255) PRIMARY KEY
        REFERENCES platform.tenants(identifier),
    start_month_bs VARCHAR(7) NOT NULL,
    monthly_rate NUMERIC(14,2) NOT NULL
        CHECK (monthly_rate > 0)
);

COMMIT;
