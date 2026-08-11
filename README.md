# Swift - Bijuli Workspace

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


# create super admin users

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO platform.super_admins (username, password, display_name, active)
VALUES (
  'superadmin',
  crypt('YourStrongPasswordHere', gen_salt('bf', 10)),
  'Platform Super Admin',
  true
);

# update password

UPDATE platform.super_admins
SET password = crypt('NewStrongPasswordHere', gen_salt('bf', 10))
WHERE username = 'superadmin';