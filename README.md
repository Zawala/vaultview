# Client Portal

![VaultView](VaultView.png)

A reactive Spring Boot + Vue 3 web application that serves as the client-facing portal for an ISO 20022 payments platform. It manages customer wallets, processes payment events from Kafka, maintains a double-entry ledger, and exposes a dashboard with aggregated wallet statistics.

## Screenshots

### Dashboard

![Dashboard](images/dashboard.png)

### Wallets

![Wallets](images/wallets.png)

### Wallet Details

![Wallet Details](images/wallet-details.png)

### Transactions

![Transactions](images/transactions.png)

### Users

![Users](images/image.png)

## Architecture Overview

| Layer     | Technology                                    |
| --------- | --------------------------------------------- |
| Backend   | Spring Boot 3.4 (WebFlux / reactive)          |
| Frontend  | Vue 3 + TypeScript + Tailwind CSS (Vite)      |
| Database  | PostgreSQL via R2DBC (reactive, non-blocking) |
| Messaging | Apache Kafka                                  |
| Auth      | OAuth2 Resource Server (JWT)                  |
| API Docs  | SpringDoc OpenAPI (WebFlux)                   |
| Build     | Maven + npm                                   |

## Key Features

- **Wallet management** — create and manage customer wallets keyed by E.164 phone number; track status (ACTIVE / SUSPENDED / CLOSED) and multi-currency balances
- **Kafka event consumer** — listens on `wallet-deposits` and `wallet-credits` topics; processes ISO 20022 payment events idempotently using the `MsgId` as an idempotency key
- **Double-entry ledger** — every payment event produces a `LedgerEntry` (DEPOSIT/PAYMENT × CREDIT/DEBIT) with an encrypted running balance
- **Encrypted balances** — wallet balances and ledger amounts are encrypted at rest using AES-256-GCM; decrypted only in-process before returning to the UI
- **Dashboard API** — `GET /api/dashboard/stats` returns aggregated wallet and ledger statistics for the Vue dashboard
- **Auto-provisioning** — wallets are created automatically on first payment event if they do not yet exist

## Domain Model

```
Wallet (phoneNumber PK, status, createdBy, …)
  └─ WalletBalance (walletPhoneNumber FK, currency, encryptedCachedBalance)
  └─ LedgerEntry  (id, walletPhoneNumber FK, currency, entryType, direction,
                   encryptedAmount, encryptedBalanceAfter, idempotencyKey,
                   referenceId, createdAt)
```

Supported currencies are defined in the `SupportedCurrency` enum.

## Project Structure

```
src/
  main/
    java/com/zw/clientportal/
      config/          # Spring & Kafka configuration
      domain/          # JPA/R2DBC entities and enums
      repository/      # Reactive R2DBC repositories
      security/        # OAuth2 / JWT security config
      service/         # Business logic (Kafka consumer, encryption, …)
      web/rest/        # REST controllers (Wallet, Ledger, Dashboard, User, …)
    resources/
      config/          # application.yml, liquibase migrations
    webapp/app/
      wallets/         # Wallet list & detail views
      ledger/          # Ledger entry views
      dashboard/       # Dashboard component
      account/         # User account pages
      admin/           # Admin pages
```

## Development

### Prerequisites

- Java 21+
- Node 20+ (or use the `./npmw` wrapper — Maven installs Node locally)
- PostgreSQL (or start with Docker, see below)
- Kafka broker

### Start services

```bash
docker compose -f src/main/docker/services.yml up -d
```

### Run backend

```bash
./mvnw
```

### Run frontend (with hot reload)

```bash
./npmw install
./npmw start
```

The frontend dev server proxies API calls to the Spring Boot backend at `http://localhost:8080`.

### Environment / secrets

| Property                                               | Purpose                                               |
| ------------------------------------------------------ | ----------------------------------------------------- |
| `application.wallet.balance-encryption-key`            | Base64-encoded 256-bit AES key for balance encryption |
| `spring.security.oauth2.resourceserver.jwt.issuer-uri` | JWT issuer (Keycloak or compatible)                   |
| `spring.r2dbc.url`                                     | PostgreSQL R2DBC connection URL                       |
| Kafka broker URL                                       | Configured in `application.yml` under `spring.kafka`  |

## Building for Production

```bash
./mvnw -Pprod clean verify
java -jar target/*.jar
```

Or as a Docker image:

```bash
npm run java:docker
docker compose -f src/main/docker/app.yml up -d
```

## Testing

```bash
# Backend
./mvnw verify

# Frontend
./npmw test
```

## Code Quality

```bash
docker compose -f src/main/docker/sonar.yml up -d
./mvnw -Pprod clean verify sonar:sonar -Dsonar.login=admin -Dsonar.password=admin
```

## Monitoring

Grafana + Prometheus configuration is available in `src/main/docker/monitoring.yml`.
