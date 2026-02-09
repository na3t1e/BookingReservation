# Book Reservation Microservices

Monolith code was removed. The repository now contains only the microservices architecture.

## Run

```bash
docker compose up -d --build
```

## Stop

```bash
docker compose down
```

## Logs (Gateway)

```bash
docker compose logs --tail=200 gateway-service
```

Note: compose file is now in project root, so do not use `-f microservices/docker-compose.yml`.

## Build

```bash
./mvnw -f microservices/pom.xml clean package -DskipTests
```

## Main Endpoints (Gateway)

- `http://localhost:8080/api/readers`
- `http://localhost:8080/api/books`
- `http://localhost:8080/api/reservations`
- `http://localhost:8080/swagger-ui/index.html`

## Services

- `config-server`
- `discovery-server`
- `gateway-service`
- `reader-service`
- `catalog-service`
- `reservation-service`

More service-level details: `microservices/README.md`.
