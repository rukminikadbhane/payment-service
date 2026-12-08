# Payment Service

Simulated payment service for the E-commerce Microservices project. Port **8084**.

## What it does
- Listens to the Kafka topic `order-events` (consumer group `payment-service`)
- Decides the payment result and publishes it to `payment-events` with status `COMPLETED` or `FAILED`
- The order-service reads this result and confirms or cancels the order

## Rules
- The payment is **simulated**. No real money or gateway is used.
- An amount above **100000** fails with the reason "Amount exceeds the payment limit of 100000".

## Idempotency
Kafka can deliver a message twice. The service keeps one payment per `orderId` (unique). For a duplicate event it returns the stored payment and does not create a second row.

## Run
- Database: PostgreSQL `payment_db`. The password comes from the environment variable `DB_PASSWORD` (never in the code).
- Needs Kafka on `localhost:9092` and Eureka on `localhost:8761`.
- Run the main class in Eclipse (**Run As > Java Application**), or `./mvnw spring-boot:run`.

## Tech
Java 21, Spring Boot 4.1.2, Spring Kafka, Spring Data JPA, PostgreSQL, Eureka client.