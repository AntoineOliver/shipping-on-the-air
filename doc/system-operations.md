
# 📊 System Operations Catalogue — SAP

| System Operation | Entry Service | C / Q / E | Collaborators | External Calls (HTTP) | Events Published | Description |
| ---------------- | ------------- | --------- | ------------- | --------------------- | ---------------- | ----------- |

---

## USER DOMAIN

| System Operation  | Entry Service | C / Q / E | Collaborators        | External Calls (HTTP) | Events Published        | Description                                            |
| ----------------- | ------------- | --------- | -------------------- | --------------------- | ----------------------- | ------------------------------------------------------ |
| User Registration | User Service  | C         | Notification Service | -                     | `UserRegisteredEvent`   | Creates user account and triggers welcome notification |
| User Login        | User Service  | Q         | -                    | -                     | -                       | Authenticates credentials and returns session/token    |
| Update User Email | User Service  | C         | Notification Service | -                     | `UserEmailUpdatedEvent` | Updates email and notifies user                        |
| Delete User       | User Service  | C         | Notification Service | -                     | `UserDeletedEvent`      | Deletes user account                                   |

---

## DELIVERY CREATION FLOW

| System Operation        | Entry Service    | C / Q / E | Collaborators    | External Calls (HTTP)                 | Events Published       | Description                            |
| ----------------------- | ---------------- | --------- | ---------------- | ------------------------------------- | ---------------------- | -------------------------------------- |
| Create Delivery Request | User Service     | C         | Delivery Service | `POST /deliveries`                    | `DeliveryCreatedEvent` | User creates delivery request via HTTP |
| Compute Price & ETA     | Delivery Service | C         | -                | -                                     | -                      | Internal computation of price and ETA  |
| Get Delivery Status     | User Service     | Q         | Delivery Service | `GET /deliveries/{id}/status`         | -                      | Retrieves delivery status              |
| Get Remaining Time      | User Service     | Q         | Delivery Service | `GET /deliveries/{id}/remaining-time` | -                      | Retrieves ETA / remaining duration     |

---

##  PAYMENT FLOW

| System Operation              | Entry Service    | C / Q / E | Collaborators    | External Calls (HTTP) | Events Published                               | Description                                          |
| ----------------------------- | ---------------- | --------- | ---------------- | --------------------- | ---------------------------------------------- | ---------------------------------------------------- |
| Request Payment Authorization | Delivery Service | C         | Payment Service  | `POST /payment`       | -                                              | Requests payment validation before starting delivery |
| Payment Success Callback      | Payment Service  | C         | Delivery Service | -                     | `PaymentSucceededEvent`                        | Confirms payment and triggers drone assignment       |
| Payment Failure Callback      | Payment Service  | C         | Delivery Service | -                     | `PaymentFailedEvent`                           | Rejects payment and keeps delivery pending           |
| Refund Processing             | Delivery Service | C         | Payment Service  | `POST /refund`        | `DeliveryFailedEvent`, `DeliveryCanceledEvent` | Refund triggered on failure or cancellation          |

---

##  DRONE ASSIGNMENT FLOW

| System Operation         | Entry Service      | C / Q / E | Collaborators      | External Calls (HTTP) | Events Published     | Description                           |
| ------------------------ | ------------------ | --------- | ------------------ | --------------------- | -------------------- | ------------------------------------- |
| Request Drone Assignment | Delivery Service   | C         | DroneFleet Service | `POST /assign`        | -                    | Requests available drone for delivery |
| Drone Assigned           | DroneFleet Service | C         | Delivery Service   | -                     | `WaitForPickUpEvent` | Drone is assigned to delivery         |
| Retry Drone Assignment   | Delivery Service   | C         | DroneFleet Service | `POST /assign`        | -                    | Retry if no drone initially available |

---

##  DELIVERY EXECUTION FLOW

| System Operation        | Entry Service | C / Q / E | Collaborators                          | External Calls (HTTP) | Events Published         | Description                             |
| ----------------------- | ------------- | --------- | -------------------------------------- | --------------------- | ------------------------ | --------------------------------------- |
| Start Delivery (Pickup) | Drone Service | C         | Delivery Service                       | -                     | `DeliveryStartedEvent`   | Drone picks up package                  |
| Drone Location Update   | Drone Service | E         | Delivery Service, Notification Service | -                     | `EtaUpdatedEvent`        | Sends real-time position updates        |
| Delivery Completed      | Drone Service | C         | Delivery Service                       | -                     | `DeliveryCompletedEvent` | Marks delivery as successfully finished |
| Delivery Failure        | Drone Service | C         | Delivery Service, Payment Service      | `POST /refund`        | `DeliveryFailedEvent`    | Handles failure and triggers refund     |

---

##  DELIVERY CONTROL FLOW (Delivery Service CORE)

| System Operation              | Entry Service    | C / Q / E | Collaborators      | External Calls (HTTP) | Events Published        | Description                                    |
| ----------------------------- | ---------------- | --------- | ------------------ | --------------------- | ----------------------- | ---------------------------------------------- |
| Accept Payment                | Delivery Service | C         | Payment Service    | -                     | -                       | Marks delivery as payment confirmed            |
| On Drone Assigned             | Delivery Service | C         | DroneFleet Service | -                     | `WaitForPickUpEvent`    | Updates delivery state to waiting pickup       |
| Cancel Delivery               | Delivery Service | C         | Payment Service    | `POST /refund`        | `DeliveryCanceledEvent` | Cancels delivery and triggers refund if needed |
| Fail Delivery                 | Delivery Service | C         | Payment Service    | `POST /refund`        | `DeliveryFailedEvent`   | Marks failure and refunds user                 |
| Drone Location Update Handler | Delivery Service | E         | Drone Service      | -                     | `EtaUpdatedEvent`       | Updates ETA based on drone telemetry           |

---

##  NOTIFICATION SYSTEM

| System Operation        | Entry Service        | C / Q / E | Collaborators    | External Calls (HTTP) | Events Published | Description                                            |
| ----------------------- | -------------------- | --------- | ---------------- | --------------------- | ---------------- | ------------------------------------------------------ |
| Consume User Events     | Notification Service | E         | User Service     | -                     | -                | Sends welcome / email change notifications             |
| Consume Delivery Events | Notification Service | E         | Delivery Service | -                     | -                | Sends delivery updates (started, completed, ETA, etc.) |
| Consume Payment Events  | Notification Service | E         | Payment Service  | -                     | -                | Sends payment success/failure notifications            |

---

