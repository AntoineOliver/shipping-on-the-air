
# Quality Attributes — SAP

---

## 1 Architectural Style Overview

The system is built on a **hybrid microservices architecture** combining:

* **Synchronous communication (HTTP REST)**
  → used for *critical command operations requiring immediate response*

* **Asynchronous communication (Kafka events)**
  → used for *state propagation, decoupling, and system resilience*

* **Central orchestration inside the Delivery Service**

This design follows a **hybrid event-driven + orchestration-based architecture**.

---

## 2. Performance

### Objective

Minimize user-perceived latency while ensuring reliable distributed workflow execution.

### Applied mechanisms

* HTTP used only for immediate critical operations:

    * Payment authorization
    * Drone assignment request
* Kafka used to avoid blocking inter-service communication
* Asynchronous event propagation for non-blocking workflows (notifications, ETA updates)

### Architectural impact

* Delivery Service does not wait for long-running downstream processes
* Notification system is fully asynchronous and non-blocking

---

## 3. 🔄 Scalability

### Objective

Support increasing load in:

* delivery creation
* drone fleet operations
* real-time event streaming

### Applied mechanisms

* Kafka decouples producers and consumers
* Notification Service is horizontally scalable (consumer groups)
* Stateless services (User, Payment, Drone adapters)
* Delivery Service acts as orchestrator but remains modular

### Impact

* New consumers can be added without modifying producers
* Each bounded context can scale independently

---

## 4. Reliability / Fault Tolerance

### Objective

Ensure system continuity even under partial service failure.

### Applied mechanisms

* HTTP calls wrapped with error handling and retry logic
* Kafka ensures durable event delivery
* Services are loosely coupled (no hard runtime dependencies)
* Payment failure triggers compensating refund logic

### Example scenario

* If Drone Fleet Service is unavailable → Delivery remains in `WAITING_FOR_DRONE`
* If Notification Service is down → events are replayed later via Kafka

---

## 5. Consistency Model

### Adopted model
**Hybrid consistency strategy**

| Type                 | Usage                                               |
| -------------------- | --------------------------------------------------- |
| Strong consistency   | Payments, user creation, delivery state transitions |
| Eventual consistency | ETA updates, notifications, drone tracking          |

---

## 6. Availability

### Objective

Maintain system usability despite partial outages.

### Applied mechanisms

* Kafka buffers events when consumers are unavailable
* HTTP calls are isolated per bounded context
* Notification service is non-blocking and optional for core flow

---

## 7. Security

### Objective

Protect sensitive operations and ensure service isolation.

### Applied mechanisms

* Service-to-service communication via controlled HTTP endpoints
* No shared database between services
* User identity propagated via `userId`
* Clear service boundaries reduce attack surface

---

## 8. Maintainability

### Objective

Ensure the system is easy to extend and evolve.

### Applied mechanisms

* Clean architecture separation (domain / application / infrastructure)
* Event-driven design allows adding new consumers without modifying producers
* Explicit mapping between DTOs, domain events, and external events
* Independent deployability of services

---

## 9. Observability

### Objective

Enable traceability of distributed workflows.

### Applied mechanisms

* Structured logging in all services
* Kafka event stream acts as system-wide audit log
* Standardized event field: `type`
* Correlation identifiers: `deliveryId`, `userId`

---

## 10. Trade-offs

| Design Choice            | Benefit                     | Trade-off             |
| ------------------------ | --------------------------- | --------------------- |
| Kafka event backbone     | Loose coupling, scalability | Eventual consistency  |
| HTTP synchronous calls   | Simplicity, control         | Temporary coupling    |
| Delivery as orchestrator | Centralized flow control    | Risk of “god service” |
| No shared database       | Service independence        | Debugging complexity  |

---

## 11. Architectural Summary

The system follows:

* **Microservices architecture**
* **Event-driven backbone (Kafka)**
* **HTTP-based command layer**
* **Hybrid consistency model**
* **DDD-inspired bounded contexts**

---