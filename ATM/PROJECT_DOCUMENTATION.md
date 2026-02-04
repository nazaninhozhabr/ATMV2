# ATM Project Documentation (Overview, OOP & SOLID, Database, and Core Logic)

This document describes the ATM project in the ATM folder, explains how Object‑Oriented Programming (OOP) and SOLID principles are implemented, details how the database is connected, and summarizes the program logic, including decisions, methods, loops, and lists. The intent is to provide a clear, practical explanation of the current system and how it is structured so a developer can understand the design and implementation choices quickly and accurately.

## 1) Project Overview

This project is a Java‑based ATM simulation that models user authentication, banking operations, receipts, and hardware state for a single ATM. It uses Hibernate ORM to persist users, accounts, transaction records, and ATM hardware data in PostgreSQL. The application is structured around a controller for user interaction, domain entities that represent persistent data, and service classes that implement business logic. The design emphasizes separation of concerns, maintainability, and a clear flow for customer and technician operations.

Key capabilities include:

- User authentication for customers and technicians
- Account operations: balance checks, deposits, withdrawals, and transfers
- Transaction logging for auditing
- Receipt generation with consumable tracking (paper and ink)
- Hardware management and diagnostics for technicians

The project uses a layered approach: the controller handles UI flow and input, services implement business logic, and entities model persisted data. Hibernate handles persistence so that most business logic does not need direct SQL.

## 2) OOP Implementation (Encapsulation, Abstraction, Inheritance, Polymorphism)

### Encapsulation

Encapsulation is a core design choice throughout the project. Data fields in entities are private, and access is provided through getters and setters. This protects state and allows validation or additional behavior later without changing external code.

Examples of encapsulation include:

- Account stores balance and user relationship privately, exposing access through getters and setters.
- User stores identity fields privately while providing getters and setters for controlled access.
- ATMHardware stores cash and consumables privately, exposing methods like getTotalCashAmount and canPrintReceipt to prevent external code from manipulating fields directly.

Service classes also encapsulate their internal workflows. For instance, CustomerServiceImpl hides database transactions, receipt printing, and logging inside private helper methods. The controller calls a single method to perform a customer operation without needing to know the internal steps.

### Abstraction

Abstraction is used to hide complexity and present simpler interfaces to the rest of the system. Examples include:

- ICustomerService and IHardwareService provide abstractions so the controller is not tied to a concrete implementation. This makes future changes or alternative implementations possible without rewriting the controller.
- ReceiptService abstracts receipt formatting and printing so transaction logic does not depend on formatting details.
- Hibernate abstracts database interactions by mapping entities to tables. The system does not directly construct SQL, but instead interacts with object representations.

### Inheritance

Inheritance is used implicitly in the entity model where all classes inherit from Object, and it is also present in the sense that service classes implement interfaces that define their contracts. Although classical class inheritance is minimal in this project, interface‑based inheritance is heavily used to define behavior without enforcing a specific implementation.

### Polymorphism

Polymorphism appears primarily through interface usage. The controller interacts with ICustomerService and ITechnicianService interfaces rather than concrete classes. That means any class implementing those interfaces can be substituted with no change to controller code. This is important for testing and extensibility, and it demonstrates runtime polymorphism in action.

## 3) SOLID Principles in the Project

### Single Responsibility Principle (SRP)

Each class has one clear reason to change:

- ATMController handles user interaction and routing only.
- CustomerServiceImpl handles banking operations only.
- TechnicianServiceImpl handles technician operations only.
- ReceiptService handles receipts only.
- Account, User, TransactionRecord, and ATMHardware are purely data models for persistence.

This ensures that changes in one area do not ripple across unrelated classes.

### Open/Closed Principle (OCP)

The project is designed to be open for extension but closed for modification. If a new receipt format or hardware strategy is needed, developers can add a new service or method without rewriting existing core logic. Interface‑based design makes this practical. For example, another class can implement IHardwareService to support a remote monitoring system without changing controller code.

### Liskov Substitution Principle (LSP)

The controller interacts with service interfaces. Any implementation that respects the interface contract can replace the existing one without breaking behavior. This is LSP in practice. For example, a mocked customer service can be substituted for testing and should still satisfy controller expectations.

### Interface Segregation Principle (ISP)

Interfaces are separated by responsibility. Customer operations are defined in ICustomerService, technician operations in ITechnicianService, and hardware functions in IHardwareService. This avoids forcing classes to implement methods they do not use and keeps dependencies focused.

### Dependency Inversion Principle (DIP)

High‑level components depend on abstractions rather than concrete classes. ATMController depends on interfaces (ICustomerService, ITechnicianService) and not on specific implementations. ReceiptService and CustomerServiceImpl depend on IHardwareService rather than HardwareServiceImpl directly. This keeps the design flexible and reduces coupling.

## 4) Database Connection and Persistence

### Hibernate Configuration

The database connection is defined in the Hibernate configuration file, which specifies the PostgreSQL driver, connection URL, username, and password. Hibernate uses these settings to create sessions and manage transactions. Mapped entities such as User, Account, TransactionRecord, and ATMHardware are registered in the configuration so Hibernate knows how to translate objects into database rows.

### Session Management

The system uses Hibernate sessions to interact with the database. A typical transaction flow looks like this:

1) Open session
2) Begin transaction
3) Load or create entities
4) Update state (balance changes, transaction records, hardware updates)
5) Commit transaction
6) Close session automatically

This sequence ensures data integrity and reduces manual SQL errors. If an exception occurs, the system rolls back the transaction to keep the database consistent.

### Persistent Entities

The project uses annotated entities to define the schema:

- User maps to the users table and stores identity and role data.
- Account maps to accounts and links to User.
- TransactionRecord maps to transactions and stores a timestamped audit log.
- ATMHardware maps to atm_hardware and stores cash and consumable levels.

The relationships are defined through annotations like @OneToOne and @ManyToOne, which map object references to foreign keys.

## 5) Core Logic: Decisions, Methods, Loops, and Lists

### If/Else Decision Logic

Decision logic is used for validation and flow control across the system. Examples include:

- If a withdrawal amount exceeds balance, the operation is canceled.
- If the ATM cannot make exact denominations, withdrawal is rejected.
- If ink or paper are low, the system prompts the customer to continue or cancel.
- If authentication fails, the system returns to the login flow.

These checks ensure that invalid operations are rejected early and that the system behaves safely under resource constraints.

### Methods and Function Organization

The project uses small, focused methods to keep the code readable and testable. Key examples include:

- CustomerServiceImpl.process handles shared logic for deposits and withdrawals.
- CustomerServiceImpl.logAction encapsulates transaction logging.
- ATMController has separate handler methods for each menu action, keeping UI and logic flow clear.
- ReceiptService methods split printing into distinct responsibilities: success receipts, failures, low supplies warnings, and low cash warnings.

Each method is cohesive and targeted, which reduces complexity and improves maintainability.

### Loops

Loops are used primarily for menu flow and repeated user interactions. The controller uses while loops to keep users in a menu until they log out or choose a different path. This is a natural fit for terminal‑based applications where user input determines the next step.

Loop design principles applied here:

- Keep the loop body focused on reading user input and routing to handlers.
- Exit loops on explicit user choice to avoid infinite flows.
- Use try/catch blocks around input parsing to handle invalid entries gracefully.

### ArrayList and Collection Usage

Collections appear in places where multiple items are expected. For example, transaction logs can be retrieved as a list of TransactionRecord entries for a technician view. Even if not heavily emphasized, the design supports list‑based data retrieval naturally through Hibernate queries, which return lists of entities. Using ArrayList or List ensures flexible storage of multiple results, and it aligns with Hibernate’s query results.

This is important for reporting, audits, and any features that require viewing multiple records at once.

## 6) How Transaction Flow Works

### Deposit

1) User enters deposit amount.
2) The system validates input.
3) The account balance is increased.
4) A TransactionRecord is created and saved.
5) ATM hardware cash levels are updated.
6) Receipt is printed if possible, or a warning is shown.

### Withdrawal

1) User enters withdrawal amount.
2) The system checks for exact denomination availability.
3) The system verifies account balance.
4) The system prompts if supplies are low or empty.
5) The account balance is reduced.
6) A TransactionRecord is created.
7) ATM hardware cash levels are updated.
8) Receipt is printed if possible.

### Transfer

1) User enters target card number and amount.
2) The system verifies target account and source balance.
3) The system prompts if supplies are low or empty.
4) Source and destination balances are updated.
5) TransactionRecord entries are created for both accounts.
6) Receipt is printed if possible.

The flow consistently separates validation, updates, logging, and receipt printing. This keeps logic predictable and robust.

## 7) Why This Design Is Effective

This ATM project is intentionally structured to showcase good software engineering practices. By separating UI, business logic, and persistence, the design reduces coupling and makes the system easier to test. Encapsulation ensures data integrity, abstraction keeps dependencies minimal, and SOLID principles guarantee that each class has a clear role and can be extended without instability.

The system is also practical: it handles real‑world constraints like cash denominations and limited paper or ink, which makes it closer to an actual ATM’s behavior. Transaction receipts and audit logs provide transparency and traceability, while technician tools allow for operational maintenance. All of these elements make the application more realistic, maintainable, and educational.

## 8) Summary

This project is a complete ATM simulation with strong OOP structure and consistent SOLID application. It connects to PostgreSQL using Hibernate, models persistent data with clear entities, and implements business rules in service classes. Decision logic ensures safe operations, loop‑driven menus provide a clean user experience, and collections support data retrieval and auditing. The result is a well‑organized, extensible codebase that demonstrates clean architecture and practical Java design in a real‑world style application.
