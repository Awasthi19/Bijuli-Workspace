# Bijuli Workspace

Inventory backend and frontend API guide: [docs/inventory-frontend.md](docs/inventory-frontend.md).
Inventory reporting endpoints and response shapes: [docs/inventory-reports.md](docs/inventory-reports.md).

## Inventory references

The backend now generates party codes (`PTY-0001`) and product codes (`PRD-0001`); they are not create/update request fields and do not reset. Sales, purchase, receipt, payment, return, and opening references use fiscal-year counters, for example `INV-HA-0001`, `PUR-HA-0001`, and `RC-HA-0001`. Four digits are a minimum width, so values grow naturally after `9999`. Existing record references are retained. Run [inventory-number-counters.sql](src/main/resources/db/inventory-number-counters.sql) once in each deployment to create the tenant-local counter table.

# RUN

```bash
mvn spring-boot:run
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
> select Project - maven | Language - Java | Spring Boot - 3.4.3 [ Stable (not the snapshots) ] | Project metadata (namings) | Packaging - JAR | Java version - 23 (Latest)
> Generate and extract and open the folder in VS code
> Search Maven Central on browser
> search spring-boot-starter-web on maven central site
> search for the package and copy the dependency tag into the pom.xml 's dependencies tag
> run `mvn clean install`
> add HomeController.java to D:\Bijuli-Workspace\src\main\java\com\psi\Bijuli_Workspace\
> `mvn spring-boot:run` to run server

# 
