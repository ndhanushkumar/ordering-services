# Ordering Service

Spring Boot WebFlux microservice for managing the full order lifecycle. Backed by MongoDB.
Internally calls SAP Inventory, Shopping Cart, and Payment services.

## Prerequisites
- Java 17+
- Maven
- MongoDB running on `localhost:27017`
- These services must be running first:
  - `sap-inventory-service` on port 7073
  - `shopping-cart-services` on port 7070
  - `payment-services` on port 7072

## Setup & Run

```bash
git clone https://github.com/ndhanushkumar/ordering-services.git
cd ordering-services
./mvnw spring-boot:run
```

Runs on **http://localhost:7071**

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/ordering/cart-to-order` | Convert cart to PENDING order |
| POST | `/ordering/submit-payment-2` | Submit payment for an order |
| GET | `/ordering/my-orders?userId=` | Get all orders for a user |
| GET | `/ordering/cancel-order/{orderId}` | Cancel an order |

## Order Status Flow
```
PENDING → ORDERED → SHIPPED
             ↓
         CANCELLED → VOID
```

## Start Order
```bash
# 1. Start all dependent services first
# 2. Then start this service
./mvnw spring-boot:run
```
