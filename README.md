# Tomato Live — Spring Boot backend

A runnable modular-monolith starter for order creation, payment webhook verification, rider location updates, nearest-rider offers, offer acceptance, and SSE tracking.

## Requirements
- Java 21+
- Maven 3.9+
- MySQL 8+

## 1. Create the database
Run in MySQL Workbench:
```sql
CREATE DATABASE tomato_live;
```

## 2. Configure database credentials
Edit `src/main/resources/application.properties`, or set environment variables:
- `DB_URL` (default `jdbc:mysql://localhost:3306/tomato_live?createDatabaseIfNotExist=true`)
- `DB_USERNAME` (default `root`)
- `DB_PASSWORD` (default blank — replace with your MySQL password)

## 3. Run
From the folder containing `pom.xml`:
```bash
mvn clean spring-boot:run
```
Application base URL: `http://localhost:2026`
Swagger UI: `http://localhost:2026/docs`
Health: `http://localhost:2026/actuator/health`

Keep the terminal open while using the API. If the process stops, the browser will show `ERR_CONNECTION_REFUSED`.

## 4. Register and log in
Register a customer:
```http
POST /api/auth/register
Content-Type: application/json

{"email":"customer@example.com","password":"Pass12345!","name":"Test Customer","role":"CUSTOMER"}
```
Login:
```http
POST /api/auth/login
Content-Type: application/json

{"email":"customer@example.com","password":"Pass12345!"}
```
Copy `token` from the response. For protected requests add:
`Authorization: Bearer YOUR_TOKEN`

Only CUSTOMER self-registration is enabled. Restaurant, rider, and admin accounts should be provisioned by a trusted admin/evaluation setup.

## 5. Create an order
You need an existing restaurant record. Evaluation actor setup is enabled by default for local testing:
```http
POST /api/eval/actors
Content-Type: application/json

{"riders":2,"restaurants":1,"customers":1,"near":{"lat":16.3067,"lng":80.4365},"rider_capacity":2}
```
Then create a customer account and submit:
```http
POST /api/orders
Authorization: Bearer YOUR_TOKEN
Idempotency-Key: order-demo-001
Content-Type: application/json

{"restaurantId":1,"deliveryAddress":"Guntur, Andhra Pradesh","deliveryLatitude":16.30,"deliveryLongitude":80.44,"items":[{"itemName":"Veg meal","quantity":2,"price":120.00}]}
```
The `restaurantId` must be an ID returned by `/api/eval/actors`. The `customerId` must belong to the logged-in customer.

## API overview
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/orders` (requires `Idempotency-Key`)
- `GET /api/orders/{id}`
- `POST /api/orders/{id}/status`
- `GET /api/orders/{id}/track` (SSE)
- `POST /api/riders/{id}/location`
- `GET /api/riders/{id}/offers`
- `POST /api/riders/{id}/offers/{offerId}/accept`
- `POST /api/payments/webhook`
- `POST /api/eval/actors`
- `GET /actuator/health`

## Important limitations before production/evaluation
This ZIP is a complete runnable baseline, not a claim of production readiness. It uses MySQL-backed rider lookup and a scheduled offer expiry task. Redis GEO, RabbitMQ/outbox-based asynchronous dispatch, per-role authorization hardening, robust payment-event ledger, rate limiting, and automated concurrency/load tests still need to be added for a strict high-scale production implementation. The evaluation endpoint returns empty token fields for generated actors; issue tokens through a trusted provisioning/auth flow before using protected rider endpoints. Client-submitted item prices are accepted for demo purposes and must be replaced by trusted menu pricing in a real ordering system.

Never deploy with the default JWT/webhook secrets. Set strong environment variables in deployment.


## Expanded stakeholder APIs (added)

Set `ADMIN_SETUP_KEY` to a long random value before starting the application. The first administrator is created once through `POST /api/admin/setup`; the endpoint refuses to create another administrator after one exists. The returned JWT is used as `Authorization: Bearer <token>`. Public registration remains CUSTOMER-only.

### Admin (Bearer ADMIN token except initial setup)
- `POST /api/admin/setup` — one-time first-admin setup. Body: `{ "setupKey":"...", "email":"admin@example.com", "password":"AdminPass123!", "name":"System Admin" }`.
- `POST /api/admin/restaurants` — provision restaurant owner and restaurant. Body fields: `email,password,name,address,latitude,longitude,phone,restaurantName`. New restaurants start unapproved.
- `GET /api/admin/restaurants`; `PUT /api/admin/restaurants/{id}/approval?approved=true|false`.
- `POST /api/admin/riders` — provision rider. Body fields: `email,password,name,address,latitude,longitude,phone,capacity`.
- `GET /api/admin/riders`; `PATCH /api/admin/riders/{id}/status?active=true|false`.
- `GET /api/admin/dashboard`; `GET /api/admin/reports/orders`.
- `GET /api/support/admin/tickets`; `PATCH /api/support/admin/tickets/{id}` body `{ "status":"IN_PROGRESS", "adminResponse":"We are checking this." }`.
- `POST /api/payments/orders/{orderId}/refund` — records a refund status. This is a local/manual record only, not a money transfer.

### Restaurant (Bearer RESTAURANT token)
- `GET/PUT /api/restaurant/profile`
- `GET/POST /api/restaurant/menu`; `PUT/DELETE /api/restaurant/menu/{menuItemId}`. Menu body: `{ "name":"Veg Burger", "description":"...", "price":120.00, "category":"Fast Food", "available":true }`.
- `GET /api/restaurant/orders`; `GET /api/restaurant/orders/{orderId}`; `POST /api/restaurant/orders/{orderId}/status?status=ACCEPTED` (also `READY` or `CANCELLED`).
- Public approved menu: `GET /api/restaurants/{restaurantId}/menu`.

### Customer (Bearer CUSTOMER token)
- Existing `POST /api/auth/register` and `POST /api/auth/login`.
- `GET/PUT /api/customer/profile`; `GET /api/customer/orders`; `GET /api/customer/orders/{orderId}`.
- `POST /api/payments/orders/{orderId}/initiate` creates a pending payment record for integration/testing. A real gateway checkout is not configured in this project; successful payment still arrives through the signed webhook.
- `POST /api/support/tickets` body `{ "subject":"Order issue", "message":"...", "orderId":123 }`; `GET /api/support/tickets/mine`.

### Payment limitations
Payment initiation currently creates a local pending payment record and returns `mode: WEBHOOK_TEST`; refund currently records `REFUNDED` locally and returns `mode: MANUAL_RECORD_ONLY`. Neither endpoint charges nor refunds real money. Configure a payment gateway and its server-side credentials/webhook before production use.
