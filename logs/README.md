
---

# Distributed SOTA – Shipping on the Air

## 1. Project Overview

This project is a distributed microservices system simulating a **drone-based delivery platform**.

It is built using a **DDD (Domain-Driven Design)** + **Hexagonal Architecture** approach and consists of 5 main services:

* User Service
* Delivery Service
* Drone Fleet Service
* Payment Service
* Notification Service

The system communicates through a mix of:

* Synchronous HTTP calls (REST)
* Asynchronous domain events (event-driven communication)

Each service is fully independent and can be run separately.

---

## 2. System Purpose

The system simulates the lifecycle of a delivery:

1. A user registers and logs in
2. The user creates a delivery request
3. A drone is assigned
4. Payment is processed
5. The drone performs the delivery
6. Notifications are sent at each step

---

## 3. Requirements (Domain Rules)

### 3.1 User Service Value Objects

#### Email

* Must not be null
* Must not be empty
* Must follow a valid email format:
  `example@domain.com`

#### Password

* Minimum 8 characters
* Must contain:

    * At least 1 uppercase letter
    * At least 1 digit
* Stored as SHA-256 hash (Base64 encoded)
* Password comparison is done via hashed values

---

### 3.2 Delivery Service Value Objects

#### Location

* Latitude must be between -90 and 90
* Longitude must be between -180 and 180

#### Weight

* Must be strictly positive
* Must be less than 2.3 kg (drone constraint)

---

These rules ensure:

* Data consistency
* Domain integrity
* Realistic drone constraints

---

## 4. Project Structure

Main folders:

* `delivery_service` → delivery lifecycle management
* `user_service` → authentication and user management
* `dronefleet_service` → drone assignment and tracking
* `payment_service` → payment and refund handling
* `notification_service` → email simulation + event consumption
* `common` → shared DDD + hexagonal abstractions

---

## 5. How to Run the System

### 5.1 Start all services

Use the provided script:

```bash
./run_all_bootrun.sh
```

This will open multiple terminals (Windows Terminal required) and start each service on:

* User Service → 8081
* Delivery Service → 8080
* Drone Fleet → 8082
* Payment Service → 8083
* Notification Service → 8084

Notes : if some service are not correctly the first time try it again

---

## 6. Scenarios

All scenarios are located in the `scenarios/` folder.

### Scenario 1 – Classic Flow

```bash
./scenario_1_base.sh
```

* 1 user
* 1 delivery
* 1 drone

Purpose: basic end-to-end flow validation

if you want to try this scenario again :

```bash
./scenario_1_again.sh
```

---

### Scenario 2 – Concurrent Deliveries


```bash
./scenario_2_concurrent.sh
```

* 1 drone
* Multiple delivery requests

Purpose: test queueing and scheduling behavior

if you want to try this scenario again :

```bash
./scenario_2_again.sh
```

---

### Scenario 3 – Multi-Drone System


```bash
./scenario_3_waitForDroneFree.sh
```

* 2 drones
* 2 deliveries in parallel

Purpose: validate parallel execution and drone allocation strategy


```bash
./scenario_3_again.sh
```

---

### Important Note

Scenarios 1, 2, and 3 are each creating bases and drone, 
so if you want them to test the thing they supposed to do you cannot run the three scenario int the same session.
You need to close the service and run :

```bash
./run_all_bootrun.sh
```
one more time

---

## 7. Manual Mode (Custom Testing)

If you do NOT want to use predefined scenarios:

Run:

```bash
./drone_base_creation.sh
```

This script will:

* Initialize drone bases
* Create default drones
* Prepare the system for manual testing

Then you can:

* Create users manually
* Create deliveries manually
* Observe full system behavior freely

---

## 8. Logs and Monitoring

### Logs location

```
/logs
```

Important files:

* `emails.log` → simulated email notifications
* `bootRunUser.log` → User service logs
* `bootRunDelivery.log` → Delivery service logs
* `delivery-e2e.log` → end-to-end tests
* `user-e2e.log` → user scenario tests

---

## 9. API Documentation (Swagger)

Each service exposes Swagger documentation:

* Delivery Service → `DeliveryServiceDocSwagger.json`
* Drone Service → `DroneServiceDocSwagger.json`
* Payment Service → `PaymentServiceDocSwagger.json`
* User Service → `UserServiceDocSwagger.json`

They are located in:

```
src/main/java/distributed_sota/*_service/
```

---

## 10. Architecture Summary

* Hexagonal architecture (Ports & Adapters)
* Domain-driven design (DDD)
* Event-driven communication between services
* In-memory repositories (no external DB)
* REST + internal event bus simulation

---

## 11. Notes

* All services are independent Spring Boot applications
* No external database required
* Designed for educational / distributed systems study
* Focus on architecture, events, and service isolation

---