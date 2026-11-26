# Mini Bank

A Java/Spring Boot banking application focused on domain-driven design, transactional consistency, and reliable money transfers.

## Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway
- Maven

## Current Progress

- [x] Initial domain entities
- [x] Money, IBAN and IdempotencyKey value objects
- [x] Account business rules (in progress)
- [x] Initial database schema design (in progress)
- [ ] Database configuration and Flyway execution
- [ ] Repositories
- [ ] Application services
- [ ] REST API and authentication
- [ ] Unit and integration tests
- [ ] Docker and CI/CD

## Project Goals

- Maintain account balance consistency.
- Prevent duplicate transfers using API idempotency.
- Maintain an immutable financial ledger.
- Implement optimistic locking for concurrent account updates.
- Reconcile account balances against ledger entries.
