# Mini Bank

A banking REST API built with Java and Spring Boot. The project is mainly focused on practicing backend development, DDD, database management, authentication and handling financial transactions.

This is a personal project and a simulation of some basic banking operations.

## Technologies

- Java 21
- Spring Boot 4.2
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Security
- JWT
- Flyway
- Maven
- Docker

## Features

### Authentication
- User registration and login
- JWT authentication
- Password hashing using BCrypt
- Customer and Admin roles

### Accounts
- Create bank accounts
- Generate IBANs
- Get all accounts belonging to the logged-in user
- Get account details and balance
- Account ownership validation

### Transactions
- Deposits (Admin only)
- Withdrawals
- Transfers between accounts
- Check transfer details and status
- Transaction history
- Filter transactions by type and date
- Pagination
- Idempotency keys to prevent duplicate transfers

## Project Structure

The project is organized into four main layers:

- `domain` - Entities, value objects, business rules and domain exceptions.
- `application` - Application services and business use cases.
- `infrastructure` - Repositories, database access and security implementation.
- `presentation` - REST controllers, DTOs and exception handling.

## Running the Project

### Requirements

- JDK 21
- Docker Desktop
- Maven (or the included Maven Wrapper)

### 1. Clone the repository

```bash
git clone https://github.com/laertqeska/mini-bank.git
cd mini-bank
```

### 2. Configure environment variables

Create a `.env` file based on `.env.example` and configure your database credentials and JWT secret.

### 3. Start PostgreSQL

```bash
docker compose up -d db
```

### 4. Run the application

Open the project in IntelliJ IDEA and run `MiniBankApplication.java`.

The application runs on:

```text
http://localhost:8081
```

Alternatively, the entire application can be started using Docker Compose:

```bash
docker compose up --build -d
```

When running with Docker, the API is available on port `8080`.

## API

All API endpoints use the `/api/v1` prefix.

### Authentication

| Method | Endpoint |
|---|---|
| POST | `/auth/register` |
| POST | `/auth/login` |
| GET | `/users` |

### Accounts

| Method | Endpoint |
|---|---|
| POST | `/accounts` |
| GET | `/accounts` |
| GET | `/accounts/{id}` |

### Money Movement

| Method | Endpoint |
|---|---|
| POST | `/accounts/{id}/deposits` |
| POST | `/accounts/{id}/withdrawals` |
| POST | `/transfers` |
| GET | `/transfers/{id}` |

Transfers require an `Idempotency-Key` header.

### Transactions

| Method | Endpoint |
|---|---|
| GET | `/accounts/{id}/transactions` |
| GET | `/transactions/{id}` |

Transaction history supports pagination and optional filters:

```text
?page=0&size=20&type=DEPOSIT&from=...&to=...
```

## Testing

I'm using Postman to test the API endpoints, including:

- Registration and login
- Account creation and ownership
- Deposits and withdrawals
- Transfers between accounts
- Duplicate transfer requests
- Transaction history
- Unauthorized requests and insufficient funds

Automated tests and additional edge cases are still being worked on.

## Future Work

- Account freezing and closing
- Admin endpoints
- Reconciliation
- Refresh tokens and logout
- Integration and concurrency testing
- Prometheus metrics and API documentation
- CI/CD
