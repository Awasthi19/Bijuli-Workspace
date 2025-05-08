# Bijuli-Workspace

# Development Phase 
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


# API Requests for Bijuli Workspace

This document contains API endpoints for testing various functionalities of the Bijuli Workspace.

## Prerequisites
- Ensure the backend server is running at `http://localhost:8081`.
- Use PowerShell or an API client like **Postman** for testing.

## API Endpoints

### 1. Customer Registration
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/register" -Method Post -Headers @{"Content-Type"="application/json"} -Body (@{
    registrationDate = "2081-10-01"
    customerNameEnglish = "fuck you"
    customerNameNepali = "डो"
    citizenshipNumber = "123456789"
    citizenshipIssueDate = "2081-10-15"
    citizenshipIssueDistrict = "Kathmandu"
    addressEnglish = "123 Main Street"
    addressNepali = "१२३ मुख्य सडक"
    marga = "Main Marga"
    mobileNumber = "9800000000"
    customerTypeId = 1  
    ampereRatingId = 2  
    meterSerial = "MTR123456"
    meterInitialReading = "100"
    numberOfConsumers = "4"
    gender = "Male"
    spouseName = "Jane Doe"
    fatherName = "Richard Roe"
    grandFatherName = "Robert Roe"
    dob = "2081-01-01"
} | ConvertTo-Json -Depth 4)
```

### 2. Setup Charges
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/setup-charges/registration?customerTypeId=1&ampereRatingId=2" -Method Get
```

### 3. Administrative Charges (Batch)
```powershell
Invoke-WebRequest -Uri "http://localhost:8081/api/charges/administrative/batch?customerId=1" -Method POST -ContentType "application/json" -Body '[
    {"description": "Registration Fee - Residential 15A", "amount": 750.00},
    {"description": "Meter Connection Fee - Residential 15A", "amount": 450.00},
    {"description": "Technical Fee - Residential 15A", "amount": 300.00}
]'
```
Invoke-WebRequest -Uri "http://localhost:8081/api/charges/administrative" `
  -Method POST `
  -ContentType "application/json" `
  -Headers @{ Authorization = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjIsInN1YiI6ImJvaGFyYSJ9.vvIGctJlQzJnonZt-rp6XvFfFkaIaaK357SiXvs0D2Y" } `
  -Body '{
    "customerId": 1,
    "description": "Registration Fee - Residential 15A",
    "amount": 750.00
}'

### 4. Meter Reading Charge
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/charges/meter-reading/" -Method Post -ContentType "application/json" -Body '{"customerId": 637, "reading": 2500}'
```

Invoke-RestMethod -Uri "http://localhost:8081/api/charges/meter-reading/" -Method Post -ContentType "application/json" -Body '[{"customerId": 5, "reading": 512},{"customerId": 4, "reading": 200}]'


### 5. Payment Processing
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/charges/pay?customerId=1&amount=1000.00&paidBy=sus" -Method Post
```

### 6. Cancel Payment
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/charges/cancel-payment?receiptNumber=R-2081/2082-001&cancelledBy=admin" -Method Post
```

### 7. Get Bill Details
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/charges/bill?receiptNumber=R-2081/2082-001" -Method Get
```

### 8. Refund Processing
```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/charges/refund?customerId=1&refundAmount=100.00&refundedBy=ADMIN" -ContentType "application/json"
```

### 9. Cancel Charge
```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/charges/cancel?chargeId=5&cancelledBy=ADMIN" -ContentType "application/json"
```

### 10. Edit Customer Details
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/edit" -Method Patch -Body (@{customerNumber="125";fatherName="unknown"} | ConvertTo-Json) -ContentType "application/json"
```

### 11. Delete Customer Record
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/delete" -Method Delete -Body '{"customerNumber": "1235"}' -ContentType "application/json"
```

### 12. Deactivate Customer
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/deactivate/9999" -Method PATCH -ContentType "application/json"
```

### 13. Get General Report
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/report/general-report?startDate=2025-03-13&endDate=2025-04-12" -Method Get
```

### 14. Get Yearly Report
```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/report/yearly-report" -Method Post -ContentType "application/json" -Body '[{"startDate":"2024-06-14","endDate":"2024-07-15"},{"startDate":"2024-07-15","endDate":"2024-08-16"},{"startDate":"2024-08-16","endDate":"2024-09-16"},{"startDate":"2024-09-16","endDate":"2024-10-16"},{"startDate":"2024-10-16","endDate":"2024-11-15"},{"startDate":"2024-11-15","endDate":"2024-12-15"},{"startDate":"2024-12-15","endDate":"2025-01-13"},{"startDate":"2025-01-13","endDate":"2025-02-12"},{"startDate":"2025-02-12","endDate":"2025-03-13"},{"startDate":"2025-03-13","endDate":"2025-04-13"},{"startDate":"2025-04-13","endDate":"2025-05-14"},{"startDate":"2025-05-14","endDate":"2025-06-14"},{"startDate":"2025-06-14","endDate":"2025-07-16"}]'
```

## Notes
- These endpoints are for **testing purposes** only.
- Ensure you replace sample values (`customerId`, `chargeId`, `receiptNumber`, etc.) with actual values when testing.
- Use **Postman** for a better API testing experience.

## License
This project is owned by **Prime Softwares Innovations**. Unauthorized distribution or modification is prohibited.


    
