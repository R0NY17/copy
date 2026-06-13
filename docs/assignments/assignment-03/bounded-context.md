# Assignment 3 — Bounded Contexts

## 1. Purpose of This Document

This document identifies the bounded contexts of the Bottle Drop Platform and assigns the relevant domain concepts to each context.

The Bottle Drop Platform is divided into four bounded contexts:

1. User & Access Context
2. Warehouse & Supply Context
3. Bar & Sales Context
4. Bottle Drop & Empties Context

Each bounded context represents a separate business responsibility within the overall Bottle Drop domain. The same bounded contexts will later be implemented as separate microservices.

---

## 2. Overview of the Bottle Drop Domain

The Bottle Drop Platform supports beverage management at large events. The system contains a central warehouse, several bars, and multiple bottle drop points distributed across the event location.

The central warehouse stores beverages and returned empty bottles. Bars sell beverages to visitors and maintain their own beverage stock. Visitors can return empty bottles at bottle drop points. Each bottle drop point has limited capacity. If a bottle drop point is full, no more empty bottles can be added there until it is emptied and the stored empties are transferred to the warehouse.

---

## 3. Bounded Context Overview

| Bounded Context | Main Responsibility | Responsible Team Member |
|---|---|---|
| User & Access Context | User accounts, roles, authentication, and access control | Team Member 1 |
| Warehouse & Supply Context | Central warehouse stock, refill processing, supply dispatch, and received empties | Anjali |
| Bar & Sales Context | Bar management, beverage stock at bars, purchases, and refill request creation | Team Member 3 |
| Bottle Drop & Empties Context | Bottle drop points, empty bottle returns, full detection, and empties transfer | Team Member 4 |

The four bounded contexts were selected because they represent clearly separated business capabilities in the Bottle Drop scenario. This also supports the team structure because each team member can take responsibility for one bounded context.

---

## 4. User & Access Context

### 4.1 Purpose

The User & Access Context is responsible for managing users, roles, and access-related information. Other bounded contexts can use this context to check whether a user is allowed to perform certain actions.

### 4.2 Responsibilities

- Register and manage platform users
- Manage user roles
- Support login and authentication
- Provide role and access information to other contexts
- Distinguish between planner, warehouse staff, bartender, and visitor roles

### 4.3 Main Actors

- Planner
- Warehouse Staff
- Bartender
- Visitor

### 4.4 Domain Concepts

| Concept | Description |
|---|---|
| User | Represents a person using the platform. |
| Role | Defines the responsibility or access level of a user. |
| Credentials | Represents login-related information such as email and password. |

### 4.5 Important Rules

- Each user has exactly one main role.
- Access to operations depends on the user role.
- Warehouse operations are only allowed for warehouse staff.
- Bar operations are only allowed for bartenders.
- Beverage purchase and empty bottle return are visitor actions.

### 4.6 Provided Information to Other Contexts

Other contexts may require user or role information. For example:

- Warehouse & Supply checks whether a user is warehouse staff.
- Bar & Sales checks whether a user is a bartender or visitor.
- Bottle Drop & Empties checks whether a user is a visitor or warehouse staff.

The internal user model should remain inside the User & Access Context. Other contexts should not directly access the user database.

---

## 5. Warehouse & Supply Context

### 5.1 Purpose

The Warehouse & Supply Context is responsible for the central warehouse and all supply-related operations. It manages beverage stock, empty bottle stock, refill requests from bars, supply dispatches, and received empties from bottle drop points.

This is the bounded context assigned to Anjali.

### 5.2 Responsibilities

- Manage central warehouse information
- Track beverage stock in the warehouse
- Track empty bottle stock in the warehouse
- Receive refill requests from bars
- Approve or reject refill requests
- Simulate beverage dispatch from the warehouse to bars
- Receive empties transferred from bottle drop points
- Provide warehouse status information to warehouse staff

### 5.3 Main Actors

- Warehouse Staff
- Stockist

For this project, the stockist role is considered part of warehouse operations. This keeps the role model simple while still covering the requirement that stockists can view the status of bottle drop points.

### 5.4 Domain Concepts

| Concept | Description |
|---|---|
| Warehouse | Represents the central warehouse of the event. |
| WarehouseStockItem | Represents the quantity of a specific beverage type stored in the warehouse. |
| BeverageType | Represents the type of beverage, for example water, cola, or beer. |
| EmptyBottleStock | Represents the number of empty bottles stored in the warehouse. |
| RefillRequest | Represents a request from a bar to the warehouse for beverage replenishment. |
| SupplyDispatch | Represents the simulated dispatch of beverages from the warehouse to a bar. |
| EmptiesTransfer | Represents the transfer of empty bottles from a bottle drop point to the warehouse. |

### 5.5 Important Rules

- The warehouse stores beverages by beverage type.
- The warehouse also stores returned empty bottles.
- A refill request can be approved only if the warehouse has enough stock.
- If the warehouse does not have enough stock, the refill request can be rejected or partially handled depending on later implementation decisions.
- After a supply dispatch is completed, the warehouse beverage stock must be reduced.
- After an empties transfer is completed, the warehouse empty bottle stock must be increased.
- Only warehouse staff should be allowed to manage warehouse stock and process refill requests.

### 5.6 Inputs from Other Contexts

| Source Context | Input | Purpose |
|---|---|---|
| Bar & Sales Context | RefillRequest | A bar requests more beverages from the warehouse. |
| Bottle Drop & Empties Context | EmptiesTransfer | A bottle drop point transfers collected empties to the warehouse. |
| User & Access Context | Role / access information | Used to check whether a user may perform warehouse operations. |

### 5.7 Outputs to Other Contexts

| Target Context | Output | Purpose |
|---|---|---|
| Bar & Sales Context | Refill request status / supply dispatch result | Informs the bar whether stock will be supplied. |
| Bottle Drop & Empties Context | Empties transfer confirmation | Confirms that transferred empties were received by the warehouse. |

### 5.8 Ubiquitous Language in This Context

| Term | Meaning in Warehouse & Supply Context |
|---|---|
| Warehouse | The central storage location for beverages and empties. |
| Stock | Quantity of beverages or empties currently stored. |
| BeverageType | A type of drink. It does not directly represent quantity. |
| RefillRequest | A request created by a bar and processed by the warehouse. |
| SupplyDispatch | A simulated transport of beverages from warehouse to bar. |
| EmptiesTransfer | A simulated transport of empty bottles from bottle drop point to warehouse. |

---

## 6. Bar & Sales Context

### 6.1 Purpose

The Bar & Sales Context is responsible for bars, bar-level beverage stock, beverage purchases, and the creation of refill requests when stock falls below a threshold.

### 6.2 Responsibilities

- Manage bars
- Track beverage stock at each bar
- Provide bar status information to bartenders
- Handle beverage purchases by visitors
- Reduce bar stock after purchases
- Detect low stock at bars
- Create refill requests for the warehouse

### 6.3 Main Actors

- Bartender
- Visitor

### 6.4 Domain Concepts

| Concept | Description |
|---|---|
| Bar | Represents a beverage-selling point at the event. |
| BarStockItem | Represents the quantity of a specific beverage type available at a bar. |
| BeverageType | Represents the type of beverage sold at a bar. |
| Purchase | Represents a beverage purchase transaction. |
| PurchaseItem | Represents one beverage type inside a purchase. |
| RefillRequest | Represents a request from the bar to the warehouse for more stock. |

### 6.5 Important Rules

- A bar has a name or description, location, and beverage stock.
- Visitors can purchase beverages from a bar.
- A purchase reduces the bar stock.
- A bar should automatically create a refill request when the stock of a beverage type falls below a defined threshold.
- Bartenders can view the status of their bar.
- A bar should not sell more beverages than it currently has in stock.

### 6.6 Inputs from Other Contexts

| Source Context | Input | Purpose |
|---|---|---|
| Warehouse & Supply Context | Refill status / supply dispatch result | Updates the bar after warehouse processing. |
| User & Access Context | Role / access information | Used to check whether a user may perform bar operations. |

### 6.7 Outputs to Other Contexts

| Target Context | Output | Purpose |
|---|---|---|
| Warehouse & Supply Context | RefillRequest | Requests beverage replenishment from the warehouse. |

### 6.8 Ubiquitous Language in This Context

| Term | Meaning in Bar & Sales Context |
|---|---|
| Bar | A beverage-selling point at the event location. |
| BarStockItem | A stock entry for one beverage type at one bar. |
| Purchase | A completed sale of beverages to a visitor. |
| RefillThreshold | The minimum stock level that triggers a refill request. |
| RefillRequest | A request created because bar stock is too low. |

---

## 7. Bottle Drop & Empties Context

### 7.1 Purpose

The Bottle Drop & Empties Context is responsible for managing bottle drop points, handling empty bottle returns, monitoring capacity, handling full bottle drop reports, and initiating transfers of empties to the warehouse.

### 7.2 Responsibilities

- Manage bottle drop points
- Track the capacity of each bottle drop point
- Track the current empties stock of each bottle drop point
- Accept empty bottle returns from visitors
- Stop accepting bottles when capacity is reached
- Allow visitors to report that a bottle drop point is full
- Provide bottle drop point status information to warehouse staff or stockists
- Initiate empty bottle transfers to the warehouse

### 7.3 Main Actors

- Visitor
- Warehouse Staff
- Stockist

### 7.4 Domain Concepts

| Concept | Description |
|---|---|
| BottleDropPoint | Represents a location where visitors can return empty bottles. |
| EmptyBottleReturn | Represents the return of empty bottles by a visitor. |
| FullBottleDropReport | Represents a visitor report that a bottle drop point is full. |
| EmptiesTransfer | Represents the transfer of collected empty bottles to the warehouse. |

### 7.5 Important Rules

- A bottle drop point has a location, capacity, and current empties stock.
- Visitors can return empty bottles to a bottle drop point.
- A bottle drop point cannot accept more empty bottles than its capacity.
- If a bottle drop point is full, no more empty bottles can be added.
- Visitors can report that a bottle drop point is full.
- Warehouse staff or stockists can view the status of all bottle drop points.
- A bottle drop point can be emptied by transferring the collected empties to the warehouse.
- After a successful empties transfer, the current empties stock of the bottle drop point should be reset or reduced.

### 7.6 Inputs from Other Contexts

| Source Context | Input | Purpose |
|---|---|---|
| Warehouse & Supply Context | Transfer confirmation | Confirms that empties were received by the warehouse. |
| User & Access Context | Role / access information | Used to check whether a user may perform bottle drop operations. |

### 7.7 Outputs to Other Contexts

| Target Context | Output | Purpose |
|---|---|---|
| Warehouse & Supply Context | EmptiesTransfer | Transfers collected empties from a bottle drop point to the warehouse. |

### 7.8 Ubiquitous Language in This Context

| Term | Meaning in Bottle Drop & Empties Context |
|---|---|
| BottleDropPoint | A location where visitors can return empty bottles. |
| Capacity | Maximum number of empty bottles the point can hold. |
| CurrentEmptiesStock | Number of empty bottles currently stored at the drop point. |
| FullBottleDropReport | A visitor report that the drop point is full. |
| EmptiesTransfer | Transfer of empties from drop point to warehouse. |

---

## 8. Shared Concepts Across Bounded Contexts

Some concepts appear in more than one bounded context. However, each context can interpret and model the concept according to its own needs.

| Concept | Appears In | Reason |
|---|---|---|
| User / Role | All contexts | Other contexts need role information for access decisions. |
| BeverageType | Warehouse & Supply, Bar & Sales | Both contexts need to refer to drink types. |
| RefillRequest | Bar & Sales, Warehouse & Supply | Bar creates the request, warehouse processes it. |
| EmptiesTransfer | Bottle Drop & Empties, Warehouse & Supply | Bottle Drop initiates the transfer, warehouse receives it. |

Important design decision:

Shared concepts should not automatically mean shared database entities. Each bounded context should own its internal model. Communication between contexts should happen through APIs or messages using simple identifiers such as `userId`, `beverageTypeId`, `barId`, `dropPointId`, or `transferId`.

---

## 9. Bounded Context Relationships

| Source Context | Target Context | Relationship | Reason |
|---|---|---|---|
| Bar & Sales | Warehouse & Supply | Customer/Supplier | Bar depends on warehouse to process refill requests. |
| Warehouse & Supply | Bar & Sales | Customer/Supplier | Warehouse supplies the bar and reports refill status. |
| Bottle Drop & Empties | Warehouse & Supply | Customer/Supplier | Bottle Drop depends on warehouse to receive transferred empties. |
| Warehouse & Supply | Bottle Drop & Empties | Customer/Supplier | Warehouse confirms that empties were received. |
| Warehouse & Supply | User & Access | Open Host Service / Conformist | Warehouse uses user and role information exposed by User & Access. |
| Bar & Sales | User & Access | Open Host Service / Conformist | Bar uses user and role information exposed by User & Access. |
| Bottle Drop & Empties | User & Access | Open Host Service / Conformist | Bottle Drop uses user and role information exposed by User & Access. |
| Bar & Sales | Bottle Drop & Empties | Separate Ways | These contexts do not need direct communication for the current scope. |

---

## 10. Justification for the Selected Bounded Contexts

The four bounded contexts were selected because they represent the main business areas of the Bottle Drop scenario.

### User & Access Context

User and role management is separated because all other contexts need access-related information, but user data should not be mixed with warehouse, bar, or bottle drop logic.

### Warehouse & Supply Context

Warehouse operations form a separate context because warehouse staff manage central beverage stock, empty bottle stock, refill request processing, and supply dispatches.

### Bar & Sales Context

Bar operations form a separate context because bartenders manage local bar stock and purchases. The bar has its own business rules, such as reducing stock after purchases and creating refill requests when stock falls below a threshold.

### Bottle Drop & Empties Context

Bottle drop operations form a separate context because bottle drop points have their own capacity rules, full-state behavior, and emptying process.

This division supports separation of concerns and prepares the system for a later microservice architecture where each bounded context can be implemented independently.

---

## 11. Assignment 3 Result

The Bottle Drop Platform is divided into the following bounded contexts:

1. User & Access Context
2. Warehouse & Supply Context
3. Bar & Sales Context
4. Bottle Drop & Empties Context

The relevant domain concepts were assigned to each bounded context. Shared concepts were identified and explained. The relationships between the contexts were defined and will be visualized in the context map using Vernon’s notation.
