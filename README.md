# Swift - Bijuli Workspace

# RUN
```bash
mav spring-boot:run
```

# BUILD
```bash
mvn clean package
```

# INSTALL PACKAGES
```bash
mvn clean install
```

# Database access
psql -U psi -d bijuliDB
pass 1234



# Initial Development Phase 
> download jdk (java)
> download apache maven
> go to start.spring.io
    > select  Project - maven | Language - Java | Spring Boot - 3.4.3 [ Stable (not the snapshots) ] | Project metadata (namings) | Packaging - JAR | Java version - 23 (Latest) 
> Generate and extract and open the folder in VS code
> Search Maven Central on browser
    > search spring-boot-starter-web on maven central site
    > search for the package and copy the dependency tag into the pom.xml 's dependencies tag
    > run `mvn clean install`
    > add HomeController.java to D:\Bijuli-Workspace\src\main\java\com\psi\Bijuli_Workspace\
    > `mvn spring-boot:run` to run server


CREATE TABLE payment_methods (
    id                      BIGSERIAL       PRIMARY KEY,
    name                    VARCHAR(255)    NOT NULL,
    prefix                  CHAR(1)         NOT NULL,
    is_counter_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_online_default       BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available_at_counter BOOLEAN         NOT NULL DEFAULT TRUE
);

CREATE TABLE tenant1.payment_methods (
    id                      BIGSERIAL       PRIMARY KEY,
    name                    VARCHAR(255)    NOT NULL,
    prefix                  CHAR(1)         NOT NULL,
    is_counter_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_online_default       BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available_at_counter BOOLEAN         NOT NULL DEFAULT TRUE
);

CREATE TABLE tenant2.payment_methods (
    id                      BIGSERIAL       PRIMARY KEY,
    name                    VARCHAR(255)    NOT NULL,
    prefix                  CHAR(1)         NOT NULL,
    is_counter_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_online_default       BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available_at_counter BOOLEAN         NOT NULL DEFAULT TRUE
);

CREATE TABLE tenant3.payment_methods (
    id                      BIGSERIAL       PRIMARY KEY,
    name                    VARCHAR(255)    NOT NULL,
    prefix                  CHAR(1)         NOT NULL,
    is_counter_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_online_default       BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available_at_counter BOOLEAN         NOT NULL DEFAULT TRUE
);

CREATE TABLE test.payment_methods (
    id                      BIGSERIAL       PRIMARY KEY,
    name                    VARCHAR(255)    NOT NULL,
    prefix                  CHAR(1)         NOT NULL,
    is_counter_default      BOOLEAN         NOT NULL DEFAULT FALSE,
    is_online_default       BOOLEAN         NOT NULL DEFAULT FALSE,
    is_available_at_counter BOOLEAN         NOT NULL DEFAULT TRUE
);

INSERT INTO tenant1.payment_methods (name, prefix, is_counter_default, is_online_default, is_available_at_counter)
VALUES
('FonePay',  'F', FALSE, TRUE,  FALSE),
('NepalPay', 'N', FALSE, FALSE, FALSE),
('Cash',     'C', TRUE,  FALSE, TRUE),
('Bank',     'B', FALSE, FALSE, TRUE);

INSERT INTO tenant2.payment_methods (name, prefix, is_counter_default, is_online_default, is_available_at_counter)
VALUES
('NepalPay', 'N', FALSE, TRUE,  FALSE),
('Cash',     'C', TRUE,  FALSE, TRUE),
('Bank',     'B', FALSE, FALSE, TRUE);

INSERT INTO tenant3.payment_methods (name, prefix, is_counter_default, is_online_default, is_available_at_counter)
VALUES
('Cash', 'C', TRUE,  FALSE, TRUE),
('Bank', 'B', FALSE, FALSE, TRUE);

INSERT INTO test.payment_methods (name, prefix, is_counter_default, is_online_default, is_available_at_counter)
VALUES
('Cash', 'C', TRUE,  FALSE, TRUE),
('Bank', 'B', FALSE, FALSE, TRUE);


ALTER TABLE customer_qr ADD COLUMN expires_at TIMESTAMP;
ALTER TABLE customer_qr ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE customer_qr ADD CONSTRAINT uq_customer_qr_prn UNIQUE (validation_trace_id);
ALTER TABLE customer_qr DROP CONSTRAINT customer_qr_status_check;
ALTER TABLE customer_qr ADD CONSTRAINT customer_qr_status_check CHECK (status IN ('PAID','UNPAID', 'EXPIRED'));

ALTER TABLE tenant1.customer_qr ADD COLUMN expires_at TIMESTAMP;
ALTER TABLE tenant1.customer_qr ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE tenant1.customer_qr ADD CONSTRAINT uq_customer_qr_prn UNIQUE (validation_trace_id);
ALTER TABLE tenant1.customer_qr DROP CONSTRAINT customer_qr_status_check;
ALTER TABLE tenant1.customer_qr ADD CONSTRAINT customer_qr_status_check CHECK (status IN ('PAID','UNPAID', 'EXPIRED'));

ALTER TABLE tenant2.customer_qr ADD COLUMN expires_at TIMESTAMP;
ALTER TABLE tenant2.customer_qr ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE tenant2.customer_qr ADD CONSTRAINT uq_customer_qr_prn UNIQUE (validation_trace_id);
ALTER TABLE tenant2.customer_qr DROP CONSTRAINT customer_qr_status_check;
ALTER TABLE tenant2.customer_qr ADD CONSTRAINT customer_qr_status_check CHECK (status IN ('PAID','UNPAID', 'EXPIRED'));

ALTER TABLE tenant3.customer_qr ADD COLUMN expires_at TIMESTAMP;
ALTER TABLE tenant3.customer_qr ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE tenant3.customer_qr ADD CONSTRAINT uq_customer_qr_prn UNIQUE (validation_trace_id);
ALTER TABLE tenant3.customer_qr DROP CONSTRAINT customer_qr_status_check;
ALTER TABLE tenant3.customer_qr ADD CONSTRAINT customer_qr_status_check CHECK (status IN ('PAID','UNPAID', 'EXPIRED'));

ALTER TABLE test.customer_qr ADD COLUMN expires_at TIMESTAMP;
ALTER TABLE test.customer_qr ADD COLUMN payment_method VARCHAR(20);
ALTER TABLE test.customer_qr ADD CONSTRAINT uq_customer_qr_prn UNIQUE (validation_trace_id);
ALTER TABLE test.customer_qr DROP CONSTRAINT customer_qr_status_check;
ALTER TABLE test.customer_qr ADD CONSTRAINT customer_qr_status_check CHECK (status IN ('PAID','UNPAID', 'EXPIRED'));


-- 1. All existing QRs were NepalPay — backfill payment method
UPDATE customer_qr
SET payment_method = 'NEPALPAY'
WHERE payment_method IS NULL;

-- 2. Backfill expires_at as created_date + 7 days for rows that don't have it yet
UPDATE customer_qr
SET expires_at = created_date + INTERVAL '7 days'
WHERE expires_at IS NULL;


UPDATE tenant1.customer_qr
SET payment_method = 'NEPALPAY'
WHERE payment_method IS NULL;

UPDATE tenant1.customer_qr
SET expires_at = created_date + INTERVAL '7 days'
WHERE expires_at IS NULL;

UPDATE tenant2.customer_qr
SET payment_method = 'NEPALPAY'
WHERE payment_method IS NULL;

UPDATE tenant2.customer_qr
SET expires_at = created_date + INTERVAL '7 days'
WHERE expires_at IS NULL;

UPDATE tenant3.customer_qr
SET payment_method = 'NEPALPAY'
WHERE payment_method IS NULL;

UPDATE tenant3.customer_qr
SET expires_at = created_date + INTERVAL '7 days'
WHERE expires_at IS NULL;

UPDATE test.customer_qr
SET payment_method = 'NEPALPAY'
WHERE payment_method IS NULL;

UPDATE test.customer_qr
SET expires_at = created_date + INTERVAL '7 days'
WHERE expires_at IS NULL;

