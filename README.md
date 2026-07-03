# SOFFT Dashboard — Backend

The API server for the SOFFT/BAS World dashboard. It exposes sales, offers, orders, delivery, vehicle, and product data to the [frontend](../sofft-dashboard-frontend), handles authentication, and generates AI-based reports.

## Features

- REST endpoints for sales, offers, orders, deliveries, vehicles, products, addresses, and salespeople
- JWT-based authentication
- Anomaly detection endpoint for flagging unusual sales activity
- AI report generation via Spring AI + OpenAI
- Real-time updates over WebSocket
- Fake data generation for development (Datafaker)

## Tech Stack

- **Java 21** + **Spring Boot 3.5**
- **Spring Web**, **Spring Data JPA** — REST API and persistence
- **Spring Security** + **JJWT** — authentication
- **Spring AI** (`spring-ai-openai-spring-boot-starter`) — OpenAI integration for AI reports
- **PostgreSQL** / **MSSQL** — database drivers
- **Spring WebSocket** — live data
- **Caffeine** — caching
- **gRPC** / **Protobuf** — internal service communication
- **MapStruct** + **Lombok** — entity/DTO mapping and boilerplate reduction
- **Datafaker** — fake data generation
- **Gradle** — build tool
- **Docker** — containerized build and run

## Getting Started

### Prerequisites

- JDK 21
- An OpenAI API key (for AI report features)

### OpenAI API key

Each developer needs their own key:

1. Go to [platform.openai.com/account/api-keys](https://platform.openai.com/account/api-keys)
2. Log in or create an account
3. Click "Create new secret key"
4. Copy the key (starts with `sk-...`) and keep it somewhere safe

### Configuration

Create a `.env` file in the project root, e.g.:

```
OPENAI_API_KEY=sk-xxxxx-your-real-api-key-here
```

`bootRun` automatically loads variables from `.env`.

### Run

```bash
./gradlew bootRun
```

The app starts on port `9090` (see `Dockerfile.dev`).

### Build

```bash
./gradlew build
```

### Test

```bash
./gradlew test
```

### Run with Docker

```bash
docker build -f Dockerfile.dev -t sofft-dashboard-backend .
docker run -p 9090:9090 --env-file .env sofft-dashboard-backend
```

## Project Structure

```
src/main/java/com/dashboard/SOFFT/Dashboard/
  configuration/   # Spring configuration (security, CORS, etc.)
  controllers/     # REST endpoints
  dto/             # Data transfer objects
  enums/           # Enum types
  filters/         # Servlet filters (e.g. JWT auth filter)
  model/           # Domain models
  repository/      # JPA repositories, entities, mappers, projections
  services/        # Business logic
src/main/java/com/dashboard/SOFFT/dataFaker/  # Fake data generation for dev
src/main/proto/    # gRPC/Protobuf definitions
src/main/resources/ # application.properties, seed data
```
