# Bottle Drop Platform

## Project Overview

The **Bottle Drop Platform** is a distributed beverage management system for large events and festivals. It supports the management of beverage stock, warehouse inventory, bar supplies, beverage sales, empty bottle returns, and bottle drop point operations.

The project is based on the **Bottle Drop** scenario from the DMSA lab project. In this scenario, a central warehouse stores beverages and returned empty bottles. Bars are distributed across the event location and sell beverages to visitors. Visitors can return empty bottles at bottle drop points. These bottle drop points have limited capacity and must be emptied when full.

The system is designed using **Domain-Driven Design (DDD)** and will later be implemented as a microservice architecture using Java and Spring Boot.

---

## Main Functional Areas

The platform supports the following core functions:

- User and role management
- Central warehouse management
- Beverage stock management
- Bar management
- Beverage purchases at bars
- Automatic refill requests from bars to the warehouse
- Bottle drop point management
- Empty bottle returns
- Full bottle drop point detection
- Empty bottle transfer from bottle drop points to the warehouse

---

## Bounded Contexts

The system is divided into four bounded contexts:

| Bounded Context | Main Responsibility | Planned Microservice |
|---|---|---|
| User & Access Context | User accounts, roles, authentication, and access control | `user-access-service` |
| Warehouse & Supply Context | Warehouse stock, refill processing, supply dispatch, and received empties | `warehouse-supply-service` |
| Bar & Sales Context | Bar management, beverage purchases, bar stock, and refill request creation | `bar-sales-service` |
| Bottle Drop & Empties Context | Bottle drop points, empty bottle returns, full detection, and empties transfer | `bottle-drop-empties-service` |

Each team member is responsible for one bounded context, as detailed in the documentation.

---

## Assignment 3 Documentation

Assignment 3 focuses on identifying bounded contexts and modeling their relationships using a context map.

Relevant files:

| File | Description |
|---|---|
| [`docs/project-profile.md`](docs/project-profile.md) | Cleaned project profile with scenario, requirements, domain concepts, and architecture direction |
| [`docs/assignments/assignment-02/domain-model.png`](docs/assignments/assignment-02/domain-model.png) | Exported Domain Model |
| [`docs/assignments/assignment-03/bounded-context.md`](docs/assignments/assignment-03/bounded-context.md) | Bounded contexts, responsibilities, domain concepts, shared concepts, and relationships |
| [`docs/assignments/assignment-03/context-map.puml`](docs/assignments/assignment-03/context-map.puml) | PlantUML source file for the context map |
| [`docs/assignments/assignment-03/context-map.png`](docs/assignments/assignment-03/context-map.png) | Exported context map diagram |

---

## Context Map

The following diagram shows the relationships between the bounded contexts.

![Bottle Drop Context Map](docs/assignments/assignment-03/context-map.png)

---


## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Spring Boot | Microservice implementation |
| Spring Web / Spring MVC | REST API development |
| Spring Data JPA | Persistence and database access |
| H2 Database | Local development and testing |
| MySQL | Optional persistent database |
| Maven | Build and dependency management |
| Postman | API testing |
| PlantUML / diagrams.net | Architecture and UML diagrams |
| GitHub | Version control and documentation |

---

## Architecture Direction

The system will be implemented as a microservice architecture. Each bounded context will become one independent Spring Boot service.

Planned services:

```text
user-access-service
warehouse-supply-service
bar-sales-service
bottle-drop-empties-service
```

Later integration will include:

- REST-based communication between services
- Service discovery using Eureka
- Centralized configuration using Spring Cloud Config
- Circuit breaker support using Resilience4j

---

## User & Access Context

The **User & Access Context** is responsible for:

- Registering and managing platform users
- Managing user roles
- Supporting login and authentication
- Providing role and access information to other contexts
- Distinguishing between planner, warehouse staff, bartender, and visitor roles

Main domain concepts:

- `User`
- `Role`
- `Credentials`

---

## Warehouse & Supply Context

The **Warehouse & Supply Context** is responsible for:

- Managing central warehouse information
- Tracking beverage stock in the warehouse
- Tracking empty bottle stock in the warehouse
- Receiving refill requests from bars
- Approving or rejecting refill requests
- Simulating beverage dispatch from the warehouse to bars
- Receiving empties transferred from bottle drop points
- Providing warehouse status information to warehouse staff

Main domain concepts:

- `Warehouse`
- `WarehouseStockItem`
- `BeverageType`
- `EmptyBottleStock`
- `RefillRequest`
- `SupplyDispatch`
- `EmptiesTransfer`

---

## Bar & Sales Context

The **Bar & Sales Context** is responsible for:

- Managing bars
- Tracking beverage stock at each bar
- Providing bar status information to bartenders
- Handling beverage purchases by visitors
- Reducing bar stock after purchases
- Detecting low stock at bars
- Creating refill requests for the warehouse

Main domain concepts:

- `Bar`
- `BarStockItem`
- `BeverageType`
- `Purchase`
- `PurchaseItem`
- `RefillRequest`

---

## Bottle Drop & Empties Context

The **Bottle Drop & Empties Context** is responsible for:

- Managing bottle drop points
- Tracking the capacity of each bottle drop point
- Tracking the current empties stock of each bottle drop point
- Accepting empty bottle returns from visitors
- Stopping accepting bottles when capacity is reached
- Allowing visitors to report that a bottle drop point is full
- Providing bottle drop point status information to warehouse staff or stockists
- Initiating empty bottle transfers to the warehouse

Main domain concepts:

- `BottleDropPoint`
- `EmptyBottleReturn`
- `FullBottleDropReport`
- `EmptiesTransfer`

---

## Running the Project (After Assignment 5 Part 2)

Now that the system has been migrated to a fully distributed microservices architecture (including centralized configuration and service discovery), you must start the services in a specific order.

### 1. Prerequisites
Ensure you have **Java 21** and **Maven** installed.

### 2. Startup Order
Open a separate terminal for each service and start them in the following sequence. Wait for each service to fully boot up before starting the next one.

1. **Config Server** (Provides centralized configuration to all other services)
   ```bash
   cd Backend/config-server
   mvn spring-boot:run
   ```
   *Runs on port 8888.*

2. **Eureka Server** (Service Registry for dynamic discovery)
   ```bash
   cd Backend/eureka-server
   mvn spring-boot:run
   ```
   *Runs on port 8761. You can visit `http://localhost:8761` to view the registry.*

3. **Core Microservices** (These can be started in any order after Config & Eureka are running)
   
   **User Access Service**
   ```bash
   cd Backend/user-access-service
   mvn spring-boot:run
   ```
   *Runs on port 8081.*

   **Warehouse Supply Service**
   ```bash
   cd Backend/warehouse-supply-service
   mvn spring-boot:run
   ```
   *Runs on port 8082.*

   **Bar Sales Service**
   ```bash
   cd Backend/bar-sales-service
   mvn spring-boot:run
   ```
   *Runs on port 8080.*

   **Bottle Drop Empties Service**
   ```bash
   cd Backend/bottle-drop-empties-service
   mvn spring-boot:run
   ```
   *Runs on port 8083.*

### 3. Accessing the UIs
Once all services are running and successfully registered in Eureka, you can access the respective UIs in your browser:
- **User Access UI**: `http://localhost:8081`
- **Warehouse UI**: `http://localhost:8082`
- **Bar UI**: `http://localhost:8080`
- **Empties UI**: `http://localhost:8083`
