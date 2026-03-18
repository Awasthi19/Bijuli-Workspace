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




CREATE TABLE document_templates (
    id               BIGSERIAL PRIMARY KEY,
    template_name    VARCHAR(255) NOT NULL,
    fields_json      TEXT         NOT NULL,
    header_image_url TEXT,  -- ✅ NEW COLUMN
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP,
    updated_at       TIMESTAMP
);

CREATE TABLE document_records (
    id                BIGSERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    template_id       BIGINT       NOT NULL,
    field_values_json TEXT         NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_at        TIMESTAMP,
    updated_at        TIMESTAMP,

    CONSTRAINT fk_record_template
        FOREIGN KEY (template_id)
        REFERENCES document_templates (id),

    CONSTRAINT chk_status
        CHECK (status IN ('DRAFT', 'FINAL'))
);

-- =========================
-- TENANT 1
-- =========================

CREATE TABLE tenant1.document_templates (
    id               BIGSERIAL PRIMARY KEY,
    template_name    VARCHAR(255) NOT NULL,
    fields_json      TEXT         NOT NULL,
    header_image_url TEXT,  -- ✅ NEW COLUMN
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP,
    updated_at       TIMESTAMP
);

CREATE TABLE tenant1.document_records (
    id                BIGSERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    template_id       BIGINT       NOT NULL,
    field_values_json TEXT         NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_at        TIMESTAMP,
    updated_at        TIMESTAMP,

    CONSTRAINT fk_record_template
        FOREIGN KEY (template_id)
        REFERENCES tenant1.document_templates (id),

    CONSTRAINT chk_status
        CHECK (status IN ('DRAFT', 'FINAL'))
);


-- =========================
-- TENANT 2
-- =========================

CREATE TABLE tenant2.document_templates (
    id BIGSERIAL PRIMARY KEY,
    template_name VARCHAR(255) NOT NULL,
    fields_json TEXT NOT NULL,
    header_image_url TEXT,  
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE tenant2.document_records (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    template_id BIGINT NOT NULL,
    field_values_json TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,

    CONSTRAINT fk_record_template
        FOREIGN KEY (template_id)
        REFERENCES tenant2.document_templates (id),

    CONSTRAINT chk_status
        CHECK (status IN ('DRAFT', 'FINAL'))
);


-- =========================
-- TENANT 3
-- =========================

CREATE TABLE tenant3.document_templates (
    id BIGSERIAL PRIMARY KEY,
    template_name VARCHAR(255) NOT NULL,
    fields_json TEXT NOT NULL,
    header_image_url TEXT,  -- ✅ NEW COLUMN
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE tenant3.document_records (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    template_id BIGINT NOT NULL,
    field_values_json TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,

    CONSTRAINT fk_record_template
        FOREIGN KEY (template_id)
        REFERENCES tenant3.document_templates (id),

    CONSTRAINT chk_status
        CHECK (status IN ('DRAFT', 'FINAL'))
);


-- =========================
-- TEST
-- =========================

CREATE TABLE test.document_templates (
    id BIGSERIAL PRIMARY KEY,
    template_name VARCHAR(255) NOT NULL,
    fields_json TEXT NOT NULL,
    header_image_url TEXT,  -- ✅ NEW COLUMN
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE test.document_records (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    template_id BIGINT NOT NULL,
    field_values_json TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,

    CONSTRAINT fk_record_template
        FOREIGN KEY (template_id)
        REFERENCES test.document_templates (id),

    CONSTRAINT chk_status
        CHECK (status IN ('DRAFT', 'FINAL'))
);