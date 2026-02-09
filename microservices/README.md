# Book Reservation Microservices

This directory contains the full microservices architecture of the project.

## Services

- `config-server` (Spring Cloud Config Server)
- `discovery-server` (Eureka)
- `gateway-service` (Spring Cloud Gateway)
- `reader-service` (Reactor API + Spring Data JDBC)
- `catalog-service` (Reactor API + Spring Data R2DBC)
- `reservation-service` (Spring Data JPA + Feign + Circuit Breaker)

## Key Requirements Covered

- Eureka registration: all business services and gateway are Eureka clients.
- Centralized configuration: all services import config from Config Server.
- Gateway entrypoint: public APIs are routed through `gateway-service`.
- Feign communication: `reservation-service` calls `reader-service` and `catalog-service` via Feign.
- Circuit breaker: `reservation-service` wraps remote calls with circuit breakers (`readerService`, `catalogService`).
- Reactive + JDBC: `reader-service` exposes reactive endpoints and uses Spring Data JDBC.
- Reactive + R2DBC: `catalog-service` uses WebFlux + Spring Data R2DBC.

## Run

From project root:

```bash
./mvnw -f microservices/pom.xml clean package -DskipTests
docker compose up -d --build
```

Check service status:

```bash
docker compose ps
```

Read last logs (single shot):

```bash
docker compose logs --tail=200 gateway-service
```

Read streaming logs:

```bash
docker compose logs -f --tail=200 gateway-service
```

If startup is very long:

- make sure Docker Desktop is running and your user has access to Docker pipe
- use project-root compose file (`docker compose ...`), not `-f microservices/docker-compose.yml`
- do not use broken/mixed quotes around `-Command` in PowerShell
- first startup is slower because images are built and dependencies are downloaded
- use `docker compose up -d --build` and then inspect `ps`/`logs`

PowerShell example (correct quoting):

```powershell
docker compose logs --tail=200 gateway-service
```

Gateway URL:

- `http://localhost:8080`
- `http://localhost:8080/swagger-ui/index.html`

Examples:

- `GET /api/readers`
- `GET /api/books`
- `POST /api/reservations`
