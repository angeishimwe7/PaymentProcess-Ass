# Idempotency Gateway

## Overview
A RESTful payment processing API built with Spring Boot that prevents duplicate payment processing using idempotency keys. The system ensures payments are processed **exactly once** — even when requests are retried due to network failures.

---

## Architecture Diagram

```mermaid
sequenceDiagram
    participant Client
    participant PaymentController
    participant PaymentService
    participant Cache as ConcurrentHashMap Cache

    Client->>PaymentController: POST /process-payment + Idempotency-Key
    PaymentController->>PaymentService: processPayment(key, request)

    alt Key NOT in cache (first request)
        PaymentService->>Cache: Store key + response
        PaymentService-->>PaymentController: 200 "Charged 100 RWF"
        PaymentController-->>Client: 200 OK

    else Key EXISTS + same body (safe retry)
        Cache-->>PaymentService: Return cached response
        PaymentService-->>PaymentController: 200 (cached)
        PaymentController-->>Client: 200 OK (duplicate ignored)

    else Key EXISTS + different body (conflict)
        PaymentService-->>PaymentController: 409 Conflict
        PaymentController-->>Client: 409 "Idempotency key already used for a different request body"
    end

    Note over Cache: TTL = 24 hours — keys auto-expire
```

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Primary programming language |
| Spring Boot | REST API framework |
| Maven | Build and dependency management |
| ConcurrentHashMap | Thread-safe in-memory cache |
| Bruno / Postman | API testing |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/payment/
│   │   ├── controller/PaymentController.java
│   │   ├── service/PaymentService.java
│   │   └── PaymentApplication.java
│   └── resources/
│       └── application.properties
```

---

## Setup & Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Clone the Repository
```bash
git clone https://github.com/angeishimwe7/PaymentProcess-Ass.git
cd PaymentProcess-Ass
```

### Run the Application
```bash
mvn spring-boot:run
```

### Server URL
```
http://localhost:8080
```

---

## API Documentation

### Process Payment

| | |
|---|---|
| **Method** | `POST` |
| **Endpoint** | `/process-payment` |

#### Request Headers

| Key | Value | Required |
|---|---|---|
| `Content-Type` | `application/json` | ✅ |
| `Idempotency-Key` | Unique string e.g. `abc123` | ✅ |

#### Request Body

```json
{
  "amount": 100,
  "currency": "RWF"
}
```

#### Responses

**200 — Success (first request)**
```json
{
  "message": "Charged 100 RWF"
}
```

**200 — Safe Retry (same key + same body)**
```json
{
  "message": "Charged 100 RWF"
}
```
> Returns the cached response — payment is NOT charged again.

**409 — Conflict (same key + different body)**
```json
{
  "error": "Idempotency key already used for a different request body"
}
```

---

## Testing

Tested using **Bruno / Postman**.

### Test Cases

| # | Scenario | Idempotency-Key | Body | Expected Result |
|---|---|---|---|---|
| 1 | First payment request | `abc123` | `100 RWF` | 200 — Charged |
| 2 | Duplicate (same key + same body) | `abc123` | `100 RWF` | 200 — Cached |
| 3 | Conflict (same key + different body) | `abc123` | `200 RWF` | 409 — Conflict |
| 4 | After TTL expires (24hrs) | `abc123` | `100 RWF` | 200 — Charged again |

---

## Design Decisions

### Why ConcurrentHashMap?
ConcurrentHashMap provides thread-safe storage, allowing the API to safely handle multiple simultaneous requests without race conditions or data corruption.

### Why Cache Responses?
Caching the full response for each idempotency key ensures that retried requests receive the exact same response as the original — preventing double charges.

### Why Spring Boot?
Spring Boot simplifies REST API development with minimal configuration, built-in dependency injection, and a production-ready embedded server.

---

## Developer's Choice Feature — TTL Expiration

A **Time-To-Live (TTL)** mechanism automatically removes idempotency records from the cache after **24 hours**.

### Why?
In real-world fintech systems, keeping idempotency records in memory forever causes:
- Increasing memory usage over time
- Stale records for long-past transactions
- Reduced scalability under high load

### How it works
A background scheduler runs periodically and evicts any cache entry older than 24 hours.

### Benefit
| Improvement | Detail |
|---|---|
| Memory management | Old keys are automatically cleared |
| Scalability | Cache stays lean under high traffic |
| Production readiness | Mirrors real fintech system behavior |

> **Note:** TTL only removes temporary cache records — actual transaction history is not affected.

---

## Screenshots

### Successful First Request
![Successful request](screenshots/success.png)

### Safe Duplicate Request
![Duplicate request](screenshots/duplicate.png)

### Conflict Response
![Conflict response](screenshots/conflict.png)

### Server Running
![Running server](screenshots/server-running.png)

---

## Conclusion

This project demonstrates core backend engineering concepts:

- **Idempotency** — same request, same result, no duplicates
- **Concurrency control** — thread-safe cache with ConcurrentHashMap
- **REST API design** — clean endpoints with proper HTTP status codes
- **Caching strategies** — response caching with TTL expiration
- **Payment reliability** — exactly-once processing guarantees
- **Data integrity** — conflict detection for mismatched payloads