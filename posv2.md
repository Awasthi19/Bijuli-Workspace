# POS API v2

Base path: `/api/pos/v2`

---

## GET /api/pos/v2/download

**Request:** No body, no params.

**Response**

```json
{
  "syncToken": "2026-05-23T10:30:00.123456",
  "date": "2082-2-10",
  "settings": {
    "branchId": 1,
    "branchName": "Bijuli Office",
    "receiptLogo": "/uploads/logo.png",
    "footerNote": "Thank you for your payment.",
    "phoneNumber": "01-4123456"
  },
  "unitConsumptionRates": [
    {
      "id": 1,
      "rateType": "UNIT_CONSUMPTION",
      "value": 7.3,
      "minThreshold": 0,
      "maxThreshold": 20,
      "customerType": null,
      "ampereRating": null
    }
  ],
  "readingPeriod": {
    "year": 2082,
    "month": 2
  },
  "customers": [
    {
      "customerId": 101,
      "customerName": "Ram Bahadur Shrestha",
      "customerNo": "C-00101",
      "mobileNumber": "9841000000",
      "ampereRating": { "id": 2, "ampereRating": "5A" },
      "customerType": { "id": 1, "customerTypeName": "Residential" },
      "requiresMeterReading": true,
      "meterReadingContext": {
        "serial": "MTR-9921",
        "previousReading": 1234
      },
      "balance": {
        "dueAmount": 1200,
        "advanceAmount": 0,
        "penaltyAmount": 300,
        "totalAmount": 1500
      },
      "unpaidCharges": [
        {
          "chargeId": 55,
          "description": "Electricity Charge: 1/2082 [120 units]",
          "outstandingAmount": 1200,
          "referenceDate": "2026-04-01T00:00:00"
        }
      ]
    }
  ]
}
```

- `customers` — union of customers needing a reading this month OR having a non-zero balance; customers with neither are excluded
- `requiresMeterReading` — true if this month's reading has not been submitted
- `meterReadingContext` — `null` when `requiresMeterReading` is false, populated otherwise
- `balance` and `unpaidCharges` — always present for every customer in the list
- `balance.dueAmount` and `balance.advanceAmount` are mutually exclusive — one will always be 0

---

## POST /api/pos/v2/upload

**Request**

```json
{
  "deviceId": "DEVICE-001",
  "syncSessionId": "550e8400-e29b-41d4-a716-446655440000",
  "readings": [
    {
      "customerId": 101,
      "reading": 1350
    }
  ],
  "payments": [
    {
      "clientPaymentId": "PAY-DEV001-20260523-001",
      "customerId": 101,
      "amount": 1500,
      "paidBy": "Collector Name",
      "paymentMethod": "CASH",
      "paidAtDeviceTime": "2026-05-23T09:45:00"
    }
  ]
}
```

- `deviceId` — required
- `syncSessionId` — required
- `readings` processed first, then `payments`
- `paidBy` defaults to `"POS"` if blank
- `paymentMethod` defaults to `"CASH"` if blank
- `clientPaymentId` — re-sending same ID will not double-charge

**Response**

```json
{
  "syncSessionId": "550e8400-e29b-41d4-a716-446655440000",
  "readingResults": [
    {
      "customerId": 101,
      "status": "SUCCESS",
      "message": "Reading uploaded"
    }
  ],
  "paymentResults": [
    {
      "clientPaymentId": "PAY-DEV001-20260523-001",
      "status": "SUCCESS",
      "message": "Payment processed",
      "serverReceiptNumber": "RCP-2026-04512",
      "paidBill": {
        "customerId": 101,
        "CustomerName": "Ram Bahadur Shrestha",
        "CustomerNo": "C-00101",
        "MobileNumber": "9841000000",
        "Address": "Bijuli Nagar",
        "receivedBy": "Collector Name",
        "receiptNumber": "RCP-2026-04512",
        "paymentDate": "2082-2-10",
        "totalAmount": 1500,
        "balanceAfterPayment": 0,
        "chargePayments": [
          {
            "chargeId": 55,
            "chargeDescription": "विद्युत महसुल : 1/2082 [120 युनिट]",
            "amountPaid": 1500
          }
        ]
      }
    }
  ],
  "summary": {
    "totalReadings": 1,
    "totalPayments": 1,
    "successPayments": 1,
    "failedPayments": 0
  }
}
```

- `status`: `"SUCCESS"` or `"FAILED"` per item — envelope always returns `200` if `deviceId` and `syncSessionId` are valid
- `paidBill` is null on `FAILED` payment

---

## GET /api/pos/v2/settings

**Request:** No body, no params.

**Response**

```json
{
  "branchId": 1,
  "branchName": "Bijuli Office",
  "receiptLogo": "/uploads/logo.png",
  "footerNote": "Thank you for your payment.",
  "phoneNumber": "01-4123456"
}
```

---

## PUT /api/pos/v2/settings

**Request:** `multipart/form-data`

| Field         | Type       |
| ------------- | ---------- |
| `footerNote`  | form param |
| `phoneNumber` | form param |
| `receiptLogo` | file       |

All fields optional.

**Response:** Same shape as GET /settings.
