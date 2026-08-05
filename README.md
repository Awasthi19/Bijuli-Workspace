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

bijuliDB=# select * from tenant4.ledger_entry where customer_id=82;

  id  | balance | credit  |            date            |  debit  |       entry_by       | charge_id | customer_id | receipt_number_id 

------+---------+---------+----------------------------+---------+----------------------+-----------+-------------+-------------------

 2063 | 1233.00 |    0.00 | 2026-07-29 16:20:45.954511 | 1176.00 | admins               |      2518 |          82 |                  

  365 |   -3.00 |    3.00 | 2026-07-26 10:23:04.547582 |    0.00 | tirtha               |           |          82 |                  

  959 |   47.00 |    3.00 | 2026-07-27 01:00:00.534543 |   50.00 | system-scheduler     |      1156 |          82 |                  

  960 |   57.00 |    0.00 | 2026-07-27 01:00:00.534543 |   10.00 | system-scheduler     |      1157 |          82 |                  

 2518 |    3.00 | 1230.00 | 2026-08-04 12:23:30.100843 |    0.00 | Tirtha Raj Upadhayay |           |          82 |                73

(5 rows)



bijuliDB=# 



see here was the problem the problem was when 

recuuring rates was applied it was applied okayy but when fetching balance in the posv3 it showed to pay amount 47 instead of 57 and after that another charge appied and that handled issue with correct becuase balance was added on 57 but what is the concern is this charge that showed 47 if another charge was not applied and then payment was to be made then it would have caused the problem and 

so what is the solution to this man 

like i acknowledged the issue in @posServiceV3 but i wonder where another part like in paymentservice logic could be there so if we would have get by id then it would have been correct but we got it by timing and it returned previous one so my concern is you suggestion and standard practice so that thing will never break in future like 

lets just analyse and talk