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



-- Step 1: Add the new column
ALTER TABLE recurring_rates
    ADD COLUMN execution_months VARCHAR(50);

-- Step 2: Backfill from old interval values
UPDATE recurring_rates
    SET execution_months = '1,2,3,4,5,6,7,8,9,10,11,12'
    WHERE interval_in_months = 1;

UPDATE recurring_rates
    SET execution_months = '3,9'
    WHERE interval_in_months = 6;

-- Step 3: Set NOT NULL now that data is filled
ALTER TABLE recurring_rates
    ALTER COLUMN execution_months SET NOT NULL;

-- Step 4: Drop the old column
ALTER TABLE recurring_rates
    DROP COLUMN interval_in_months;

-- Step 1: Add the new column
ALTER TABLE tenant1.recurring_rates
    ADD COLUMN execution_months VARCHAR(50);

-- Step 2: Backfill from old interval values
UPDATE tenant1.recurring_rates
    SET execution_months = '1,2,3,4,5,6,7,8,9,10,11,12'
    WHERE interval_in_months = 1;

UPDATE tenant1.recurring_rates
    SET execution_months = '3,9'
    WHERE interval_in_months = 6;

-- Step 3: Set NOT NULL now that data is filled
ALTER TABLE tenant1.recurring_rates
    ALTER COLUMN execution_months SET NOT NULL;

-- Step 4: Drop the old column
ALTER TABLE tenant1.recurring_rates
    DROP COLUMN interval_in_months;


-- Step 1: Add the new column
ALTER TABLE tenant2.recurring_rates
    ADD COLUMN execution_months VARCHAR(50);

-- Step 2: Backfill from old interval values
UPDATE tenant2.recurring_rates
    SET execution_months = '1,2,3,4,5,6,7,8,9,10,11,12'
    WHERE interval_in_months = 1;

UPDATE tenant2.recurring_rates
    SET execution_months = '3,9'
    WHERE interval_in_months = 6;

-- Step 3: Set NOT NULL now that data is filled
ALTER TABLE tenant2.recurring_rates
    ALTER COLUMN execution_months SET NOT NULL;

-- Step 4: Drop the old column
ALTER TABLE tenant2.recurring_rates
    DROP COLUMN interval_in_months;

-- Step 1: Add the new column
ALTER TABLE tenant3.recurring_rates
    ADD COLUMN execution_months VARCHAR(50);

-- Step 2: Backfill from old interval values
UPDATE tenant3.recurring_rates
    SET execution_months = '1,2,3,4,5,6,7,8,9,10,11,12'
    WHERE interval_in_months = 1;

UPDATE tenant3.recurring_rates
    SET execution_months = '3,9'
    WHERE interval_in_months = 6;

-- Step 3: Set NOT NULL now that data is filled
ALTER TABLE tenant3.recurring_rates
    ALTER COLUMN execution_months SET NOT NULL;

-- Step 4: Drop the old column
ALTER TABLE tenant3.recurring_rates
    DROP COLUMN interval_in_months;

-- Step 1: Add the new column
ALTER TABLE test.recurring_rates
    ADD COLUMN execution_months VARCHAR(50);

-- Step 2: Backfill from old interval values
UPDATE test.recurring_rates
    SET execution_months = '1,2,3,4,5,6,7,8,9,10,11,12'
    WHERE interval_in_months = 1;

UPDATE test.recurring_rates
    SET execution_months = '3,9'
    WHERE interval_in_months = 6;

-- Step 3: Set NOT NULL now that data is filled
ALTER TABLE test.recurring_rates
    ALTER COLUMN execution_months SET NOT NULL;

-- Step 4: Drop the old column
ALTER TABLE test.recurring_rates
    DROP COLUMN interval_in_months;
