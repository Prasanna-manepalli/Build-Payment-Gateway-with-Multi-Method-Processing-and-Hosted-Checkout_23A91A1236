# Payment Gateway Mini Project

A mini payment gateway system inspired by providers like Razorpay/Stripe.  
It includes a **Spring Boot** backend with PostgreSQL, a **React** dashboard, and a **React** checkout page.

Backend exposes merchant, order, and payment APIs.  
Frontend provides a merchant dashboard and a hosted checkout experience for customers.

---
## 1. Repository Information

### GitHub Repository
```
https://github.com/Prasanna-manepalli/Build-Payment-Gateway-with-Multi-Method-Processing-and-Hosted-Checkout_23A91A1236
```
---

## 1. Tech Stack

### Backend
- Java 17
- Spring Boot (Web, Data JPA, Actuator)
- PostgreSQL
- Maven

### Frontend
- React (Vite)
- TypeScript / JavaScript (depending on project setup)
- Axios / Fetch for API calls

### Infrastructure
- Dockerfiles for backend, dashboard, and checkout
- (Optional) Docker Compose for running services together

---

## 2. Project Structure

```text
payment-gateway/
├── docker-compose.yml
├── README.md
├── .env.example
├── backend/
│   ├── Dockerfile
│   ├── pom.xml / build.gradle
│   ├── src/
│   │   └── main/
│   │       ├── java/com/gateway/
│   │       │   ├── PaymentGatewayApplication.java
│   │       │   ├── config/
│   │       │   │   └── SecurityConfig.java
│   │       │   ├── controllers/
│   │       │   │   ├── HealthController.java
│   │       │   │   ├── OrderController.java
│   │       │   │   └── PaymentController.java
│   │       │   ├── models/
│   │       │   │   ├── Merchant.java
│   │       │   │   ├── Order.java
│   │       │   │   └── Payment.java
│   │       │   ├── repositories/
│   │       │   ├── services/
│   │       │   │   ├── OrderService.java
│   │       │   │   ├── PaymentService.java
│   │       │   │   └── ValidationService.java
│   │       │   └── dto/
│   │       └── resources/
│   │           ├── application.properties
│   │           └── schema.sql
├── frontend/
│   ├── Dockerfile
│   ├── package.json
│   ├── src/
│   │   ├── pages/
│   │   │   ├── Login.jsx
│   │   │   ├── Dashboard.jsx
│   │   │   └── Transactions.jsx
│   │   └── components/
└── checkout-page/
    ├── Dockerfile
    ├── src/
    │   ├── pages/
    │   │   ├── Checkout.jsx
    │   │   ├── Success.jsx
    │   │   └── Failure.jsx
    │   └── components/
```
---

## 3. Backend Setup (Spring Boot + PostgreSQL)

### 3.1 Prerequisites
- Java 17 installed (`java -version`)
- Maven installed (`mvn -version`)
- PostgreSQL running locally (or via Docker)

Database example:
- Database: `payment_gateway`
- User: `gateway_user`
- Password: `gateway_pass`

---

### 3.2 Database Configuration

File: `backend/src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/payment_gateway
spring.datasource.username=gateway_user
spring.datasource.password=YOUR_PASSWORD_HERE

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:schema.sql

server.port=8080
```

---

### 3.3 Running Backend

```bash
cd backend
mvn spring-boot:run
```

Backend URL:

```
http://localhost:8080
```

Health check:

```bash
curl http://localhost:8080/health
```

---

## 4. Backend APIs

### 4.1 Merchants

```http
POST /api/merchants
Content-Type: application/json
```

```json
{
  "name": "MyCompany",
  "email": "merchant@company.com",
  "apiKey": "my_api_key_123",
  "apiSecret": "my_api_secret_xyz",
  "isActive": true
}
```

---

### 4.2 Orders

```http
POST /api/v1/orders
X-Api-Key: <api_key>
X-Api-Secret: <api_secret>
```

---

### 4.3 Payments

```http
POST /api/v1/payments
X-Api-Key: <api_key>
X-Api-Secret: <api_secret>
```

---

## 5. Frontend Dashboard

```bash
cd frontend
npm install
npm run dev
```

URL: http://localhost:5174

---

## 6. Checkout Page

```bash
cd checkout-page
npm install
npm run dev
```

URL: http://localhost:5175

---

## 7. Docker (Optional)

Dockerfiles exist for backend, dashboard, and checkout.

---

## 8. Run Everything Locally

1. Start PostgreSQL  
2. Start backend  
3. Start dashboard  
4. Start checkout  

---

## 9. Notes and Limitations

- This project simulates payment processing
- No real payment gateway integration
- Validation rules are simplified

---

## 10. Credits

Built as part of the **Partnr Global Placement Program** payment gateway assignment.
