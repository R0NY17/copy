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

Each team member is responsible for one bounded context. The **Warehouse & Supply Context** is assigned to **Anjali**.

---

## Assignment 3 Documentation

Assignment 3 focuses on identifying bounded contexts and modeling their relationships using a context map.

Relevant files:

| File | Description |
|---|---|
| [`docs/project-profile.md`](docs/project-profile.md) | Cleaned project profile with scenario, requirements, domain concepts, and architecture direction |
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

The system will later be implemented as a microservice architecture. Each bounded context will become one independent Spring Boot service.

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
