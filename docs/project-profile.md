# Bottle Drop Platform — Project Profile

## Summary

### 1. Project Summary

The **Bottle Drop Platform** is a distributed beverage management system for large events, festivals, and similar event environments. The platform supports the management of beverage stock, bar supplies, beverage sales, empty bottle returns, and warehouse operations.

The system is based on the **Bottle Drop** scenario from the DMSA lab project. In this scenario, a central warehouse stores available drinks and returned empty bottles. Bars are distributed across the event location and sell beverages to visitors. Visitors can return empty bottles at bottle drop points, which have limited capacity. When a bottle drop point becomes full, it must be emptied and the collected empties are transferred back to the warehouse.

The project follows **Domain-Driven Design (DDD)** principles. The overall domain is divided into four bounded contexts, with each team member responsible for one bounded context. These bounded contexts will later be implemented as individual Spring Boot-based microservices.

---

### 2. Scenario Description

The platform is designed for large events where beverages are supplied from a central warehouse to multiple bars. Visitors can purchase beverages from bars and return empty bottles to bottle drop points distributed throughout the event area.

The main operational flow is:

1. The warehouse stores different beverage types and empty bottles.
2. Bars maintain their own beverage stock.
3. Visitors purchase drinks from bars.
4. When the stock of a beverage type at a bar falls below a threshold, a replenishment request is created.
5. The warehouse processes replenishment requests and supplies bars with beverages.
6. Visitors return empty bottles at bottle drop points.
7. Bottle drop points track their current empties stock and capacity.
8. If a bottle drop point is full, no more empty bottles can be added.
9. Warehouse staff or stockists can empty full bottle drop points.
10. The collected empties are transferred back to the central warehouse.

The transportation of drinks and empties can be simulated by sending messages between the involved parts of the system.

---

### 3. Project Objectives

The objective of the Bottle Drop Platform is to design and later implement a microservice-based system that supports beverage management at large events.

The project focuses on:

- Applying Domain-Driven Design principles
- Identifying bounded contexts
- Assigning domain concepts to bounded contexts
- Modeling relationships between bounded contexts
- Preparing a clear microservice architecture
- Implementing each bounded context as an independent service in later assignments
- Supporting local development and testing with meaningful sample data

---

## Functionality

### Event Storming Model

As part of Assignment 4, the team modeled the domain process using Event Storming to capture commands, events, aggregates, and policies across the bounded contexts.

![Event Storming Board](assignments/assignment-04/event-storming-board.png)

---

### 4. Functional requirements

| ID | Requirement | Description | Priority | Main Actors |
|---|---|---|---|---|
| FR-01 | User Management | The platform shall manage user accounts with different roles. | High | Planner, Warehouse Staff, Bartender, Visitor |
| FR-02 | Role Management | The platform shall distinguish between roles such as planner, warehouse staff, bartender, and visitor. | High | Planner |
| FR-03 | Warehouse Management | The platform shall manage a central warehouse. | High | Warehouse Staff |
| FR-04 | Warehouse Beverage Stock | The platform shall track the number of stored beverages by beverage type. | High | Warehouse Staff |
| FR-05 | Warehouse Empty Bottle Stock | The platform shall track the number of empty bottles stored in the warehouse. | High | Warehouse Staff |
| FR-06 | Bar Management | The platform shall manage bars distributed across the event location. | High | Bartender, Planner |
| FR-07 | Bar Beverage Stock | Each bar shall track its beverage stock by beverage type. | High | Bartender |
| FR-08 | Beverage Purchase | Visitors shall be able to purchase beverages from a bar. | High | Visitor, Bartender |
| FR-09 | Automatic Refill Request | A bar shall automatically create a refill request when the stock of a beverage type falls below a defined threshold. | High | Bartender |
| FR-10 | Refill Processing | Warehouse staff shall be able to process refill requests from bars. | High | Warehouse Staff |
| FR-11 | Bottle Drop Point Management | The platform shall manage bottle drop points with location, capacity, and current empties stock. | High | Warehouse Staff |
| FR-12 | Empty Bottle Return | Visitors shall be able to return empty bottles to a bottle drop point. | High | Visitor |
| FR-13 | Full Bottle Drop Detection | A bottle drop point shall stop accepting empty bottles when its capacity is reached. | High | Visitor, Warehouse Staff |
| FR-14 | Full Bottle Drop Report | Visitors shall be able to report that a bottle drop point is full. | Medium | Visitor |
| FR-15 | Bottle Drop Status Monitoring | Warehouse staff or stockists shall be able to view the status of all bottle drop points. | Medium | Warehouse Staff |
| FR-16 | Empty Transfer | Warehouse staff shall be able to empty a bottle drop point and transfer the collected empties to the warehouse. | High | Warehouse Staff |
| FR-17 | Status Monitoring | Staff members shall be able to view the current status of warehouses, bars, and bottle drop points relevant to their role. | Medium | Warehouse Staff, Bartender |

---

### 5. Actors and Roles

| Actor / Role | Description |
|---|---|
| Planner | Responsible for general event planning and system setup. |
| Warehouse Staff | Responsible for managing warehouse stock, processing refill requests, and receiving empties. |
| Stockist | Treated as part of warehouse operations. Responsible for monitoring bottle drop points and organizing emptying operations. |
| Bartender | Responsible for viewing bar stock, selling beverages, and handling bar-level operations. |
| Visitor | Purchases beverages and returns empty bottles at bottle drop points. |

For this project, the role **Stockist** is considered part of the **Warehouse Staff / Warehouse Operations** responsibility area. This keeps the role model simple while still covering the scenario requirement that stockists can view the status of bottle drop points.

---

### 6. Description of the domain concepts (domain model)

The following domain concepts and their relationships are visualized in the domain model.

![Domain Model](assignments/assignment-02/domain-model.png)

### User

Represents a person using the platform.

Attributes:

- userId
- name
- email
- password
- role

### Role

Represents the access level or responsibility of a user.

Possible values:

- PLANNER
- WAREHOUSE_STAFF
- BARTENDER
- VISITOR

### Warehouse

Represents the central warehouse of the event.

Attributes:

- warehouseId
- name
- location
- beverageStock
- emptyBottleStock

### BeverageType

Represents a type of beverage available in the system.

Attributes:

- beverageTypeId
- name
- description
- price

Important modeling decision:

`BeverageType` describes the type of drink. It does not directly store quantity. Quantity belongs to stock-related concepts such as `WarehouseStockItem` or `BarStockItem`.

### WarehouseStockItem

Represents the quantity of a specific beverage type stored in the warehouse.

Attributes:

- stockItemId
- beverageTypeId
- quantity

### EmptyBottleStock

Represents the number of empty bottles stored in the warehouse.

Attributes:

- emptyBottleStockId
- quantity

### Bar

Represents a beverage-selling point at the event.

Attributes:

- barId
- name
- description
- location
- beverageStock

### BarStockItem

Represents the quantity of a specific beverage type available at a bar.

Attributes:

- stockItemId
- barId
- beverageTypeId
- quantity
- refillThreshold

### Purchase

Represents a beverage purchase transaction at a bar.

Attributes:

- purchaseId
- barId
- visitorId
- purchasedItems
- totalPrice
- timestamp

### PurchaseItem

Represents one beverage type inside a purchase.

Attributes:

- purchaseItemId
- beverageTypeId
- quantity
- unitPrice
- subtotal

### RefillRequest

Represents a request from a bar to the warehouse for beverage replenishment.

Attributes:

- requestId
- barId
- beverageTypeId
- requestedQuantity
- status
- createdAt
- processedAt

Possible status values:

- CREATED
- APPROVED
- REJECTED
- DISPATCHED
- COMPLETED

### SupplyDispatch

Represents the simulated dispatch of beverages from the warehouse to a bar.

Attributes:

- dispatchId
- refillRequestId
- warehouseId
- barId
- beverageTypeId
- quantity
- dispatchedAt
- status

### BottleDropPoint

Represents a location where visitors can return empty bottles.

Attributes:

- dropPointId
- location
- capacity
- currentEmptiesStock
- status

Possible status values:

- AVAILABLE
- FULL
- EMPTYING_IN_PROGRESS

### EmptyBottleReturn

Represents a visitor returning empty bottles to a bottle drop point.

Attributes:

- returnId
- dropPointId
- visitorId
- quantity
- timestamp

### FullBottleDropReport

Represents a visitor report that a bottle drop point is full.

Attributes:

- reportId
- dropPointId
- visitorId
- timestamp
- status

Possible status values:

- REPORTED
- CONFIRMED
- RESOLVED

### EmptiesTransfer

Represents the transfer of empty bottles from a bottle drop point to the warehouse.

Attributes:

- transferId
- dropPointId
- warehouseId
- quantity
- transferredAt
- status

Possible status values:

- CREATED
- IN_PROGRESS
- COMPLETED

---

### Tactical Design (Assignment 4)

This subsection refines the bounded contexts using Domain-Driven Design (DDD) tactical design building blocks (Entities, Value Objects, Aggregates, Repositories, Services, and Factories).

#### User & Access
![User & Design](assignments/assignment-04/user-access-service.png)

#### Bar & Sales
![Bar & Sales Tactical Design](assignments/assignment-04/bar-sales-tactical-design.png)

#### Bottle Drop & Empties
![Bottle drop & empties Tactical Design](assignments/assignment-04/bottle-drop-empties-tactical-design.png)

#### Warehouse & Supply 
![Warehouse & Supply Design](assignments/assignment-04/warehouse-access-service.png)

---

## Architecture Design

### 7. Bounded Contexts

The system is divided into four bounded contexts. Each bounded context represents a separate business responsibility and will later be implemented as an independent microservice.

| Bounded Context | Responsibility | Main Domain Concepts |
|---|---|---|
| User & Access Context | User accounts, roles, authentication, and access control | User, Role, Credentials |
| Warehouse & Supply Context | Central warehouse, warehouse stock, refill processing, supply dispatch, and received empties | Warehouse, WarehouseStockItem, EmptyBottleStock, RefillRequest, SupplyDispatch, EmptiesTransfer |
| Bar & Sales Context | Bar management, bar stock, beverage purchases, and refill request creation | Bar, BarStockItem, Purchase, PurchaseItem, RefillRequest |
| Bottle Drop & Empties Context | Bottle drop points, empty bottle returns, capacity checks, full reports, and empties transfer | BottleDropPoint, EmptyBottleReturn, FullBottleDropReport, EmptiesTransfer |

---

### 8. Team Responsibility Split

| Team Member | Bounded Context | Planned Microservice |
|---|---|---|
| Anjali Bodke | User & Access Context | user-access-service |
| Franklin Viegas | Warehouse & Supply Context | warehouse-supply-service |
| Yug Dave | Bar & Sales Context | bar-sales-service |
| Aftab Makandar | Bottle Drop & Empties Context | bottle-drop-empties-service |

Each team member is responsible for the analysis, design, documentation, and implementation of their assigned bounded context.

---

### 9. Detailed Responsibility: User & Access Context

The **User & Access Context** is responsible for managing users, roles, and access-related information.

### Main Responsibilities

- Register and manage platform users
- Manage user roles
- Support login and authentication
- Provide role and access information to other contexts
- Distinguish between planner, warehouse staff, bartender, and visitor roles

### Main Domain Concepts

- User
- Role
- Credentials

### External Interactions

The User & Access Context interacts with:

| External Context | Reason for Interaction |
|---|---|
| Warehouse & Supply Context | Checks whether a user is warehouse staff. |
| Bar & Sales Context | Checks whether a user is a bartender or visitor. |
| Bottle Drop & Empties Context | Checks whether a user is a visitor or warehouse staff. |

---

### 10. Detailed Responsibility: Warehouse & Supply Context

The **Warehouse & Supply Context** is responsible for managing the central warehouse and supply-related processes.

### Main Responsibilities

- Manage central warehouse information
- Track beverage stock in the warehouse
- Track empty bottle stock in the warehouse
- Receive refill requests from bars
- Approve or reject refill requests
- Simulate beverage dispatch from the warehouse to bars
- Receive empties transferred from bottle drop points
- Provide warehouse status information to warehouse staff

### Main Domain Concepts

- Warehouse
- WarehouseStockItem
- BeverageType
- EmptyBottleStock
- RefillRequest
- SupplyDispatch
- EmptiesTransfer

### External Interactions

The Warehouse & Supply Context interacts with:

| External Context | Reason for Interaction |
|---|---|
| Bar & Sales Context | Receives refill requests and provides supply dispatch information. |
| Bottle Drop & Empties Context | Receives information about transferred empty bottles. |
| User & Access Context | Uses user and role information to authorize warehouse staff actions. |

---

### 11. Detailed Responsibility: Bar & Sales Context

The **Bar & Sales Context** is responsible for bars, bar-level beverage stock, beverage purchases, and the creation of refill requests.

### Main Responsibilities

- Manage bars
- Track beverage stock at each bar
- Provide bar status information to bartenders
- Handle beverage purchases by visitors
- Reduce bar stock after purchases
- Detect low stock at bars
- Create refill requests for the warehouse

### Main Domain Concepts

- Bar
- BarStockItem
- BeverageType
- Purchase
- PurchaseItem
- RefillRequest

### External Interactions

The Bar & Sales Context interacts with:

| External Context | Reason for Interaction |
|---|---|
| Warehouse & Supply Context | Receives refill request status and supply dispatch result. Sends refill requests. |
| User & Access Context | Uses role and access information to authorize bar operations. |

---

### 12. Detailed Responsibility: Bottle Drop & Empties Context

The **Bottle Drop & Empties Context** is responsible for managing bottle drop points, handling empty bottle returns, and initiating transfers of empties to the warehouse.

### Main Responsibilities

- Manage bottle drop points
- Track the capacity of each bottle drop point
- Track the current empties stock of each bottle drop point
- Accept empty bottle returns from visitors
- Stop accepting bottles when capacity is reached
- Allow visitors to report that a bottle drop point is full
- Provide bottle drop point status information to warehouse staff or stockists
- Initiate empty bottle transfers to the warehouse

### Main Domain Concepts

- BottleDropPoint
- EmptyBottleReturn
- FullBottleDropReport
- EmptiesTransfer

### External Interactions

The Bottle Drop & Empties Context interacts with:

| External Context | Reason for Interaction |
|---|---|
| Warehouse & Supply Context | Receives transfer confirmation. Sends empties transfers. |
| User & Access Context | Uses role and access information to authorize bottle drop operations. |

---

### 13. Context Relationships

The bounded contexts communicate through clearly defined interfaces.

| Source Context | Target Context | Relationship Description |
|---|---|---|
| Bar & Sales | Warehouse & Supply | Bar requests replenishment from the warehouse when stock falls below threshold. |
| Warehouse & Supply | Bar & Sales | Warehouse confirms, rejects, or dispatches requested beverages. |
| Bottle Drop & Empties | Warehouse & Supply | Bottle drop points transfer collected empties to the warehouse. |
| Warehouse & Supply | Bottle Drop & Empties | Warehouse receives and records transferred empties. |
| User & Access | Warehouse & Supply | Provides role and access information for warehouse staff. |
| User & Access | Bar & Sales | Provides role and access information for bartenders and visitors. |
| User & Access | Bottle Drop & Empties | Provides role and access information for visitors and warehouse staff. |

These relationships will be modeled in the Assignment 3 context map using Vernon’s notation.

---

### 14. Architecture Direction

The project follows a microservice architecture. However, in the current design phase, the focus is first on bounded contexts and their relationships.

Later, each bounded context will be implemented as one independent microservice:

| Bounded Context | Planned Microservice |
|---|---|
| User & Access Context | user-access-service |
| Warehouse & Supply Context | warehouse-supply-service |
| Bar & Sales Context | bar-sales-service |
| Bottle Drop & Empties Context | bottle-drop-empties-service |

Each microservice will own its own domain model and should avoid sharing internal database entities with other services. Communication between services will happen through REST APIs and simple message-based simulation where required by the scenario.

---

### 15. Communication Between Services

The planned communication style is synchronous REST communication for the basic implementation.

Example interactions:

- Bar & Sales sends a refill request to Warehouse & Supply.
- Warehouse & Supply processes the refill request and returns a status.
- Bottle Drop & Empties sends an empties transfer message to Warehouse & Supply.
- User & Access provides role-based access information to the other services.

For transport simulation, drinks and empties do not need to be physically modeled. The transport can be represented by status changes and messages between services.

---

## Implementation

### Technologies

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Spring Boot | Framework for implementing microservices |
| Spring Web / Spring MVC | REST API development |
| Spring Data JPA | Persistence and database access |
| H2 Database | Local development and testing |
| MySQL | Optional persistent database |
| Maven | Build and dependency management |
| Postman | API testing |
| PlantUML / diagrams.net | Architecture and UML diagrams |
| GitHub | Version control and documentation |

---

### Solution architecture

#### 17. Repository Structure

Current documentation structure:

```text
bottle-drop-platform/
  README.md
  docs/
    project-profile.md
    assignments/
      assignment-03/
        bounded-context.md
        context-map.puml
```

Planned future implementation structure:

```text
bottle-drop-platform/
  services/
    user-access-service/
    warehouse-supply-service/
    bar-sales-service/
    bottle-drop-empties-service/

  platform/
    discovery-server/
    config-server/
```

---

#### 18. Scope of Current Assignment

The current focus is Assignment 3.

Assignment 3 deliverables:

- Identify suitable bounded contexts
- Assign domain concepts to bounded contexts
- Explain shared concepts across contexts
- Determine relationships between bounded contexts
- Create a context map using Vernon’s notation
- Document the results in the repository

Implementation with Spring Boot will be handled in a later assignment.

---

#### 19. Modeling Decisions

The following modeling decisions were made for clarity and maintainability:

1. The system is divided into four bounded contexts because the team has four members and each bounded context represents a clear business responsibility.
2. `BeverageType` is separated from stock quantities because the same beverage type can exist in warehouse stock and bar stock with different quantities.
3. `RefillRequest` appears in both the Bar & Sales Context and the Warehouse & Supply Context, but each context views it differently:
   - Bar & Sales creates the request.
   - Warehouse & Supply processes the request.
4. `EmptiesTransfer` appears in both the Bottle Drop & Empties Context and the Warehouse & Supply Context:
   - Bottle Drop & Empties initiates the transfer.
   - Warehouse & Supply receives and records the empties.
5. Stockist is treated as part of Warehouse Staff to avoid unnecessary role complexity.
6. Each bounded context should own its internal model and avoid directly sharing database entities with other contexts.
7. Integration between contexts should happen through APIs or message-like interactions, not shared databases.

---

## Conclusion

The Bottle Drop Platform is structured into four bounded contexts that reflect the main business areas of the scenario: users and roles, warehouse supply, bar sales, and bottle drop management.

This project profile provides the foundation for Assignment 3 by describing the scenario, functional requirements, domain concepts, bounded contexts, team responsibilities, and architectural direction. The next step is to document the bounded contexts in detail and create the context map.
