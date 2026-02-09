# Book Reservation

## Run

```bash
docker compose up --build
```

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Tests And Coverage

- `./mvnw clean verify`
- Requires Docker (integration tests run on PostgreSQL via Testcontainers).
- JaCoCo coverage threshold: minimum `70%` instruction coverage.

## Pagination

- `GET /api/books?page=0&size=20` returns `X-Total-Count` header.
- `GET /api/books/scroll?page=0&size=20` returns slice-style data for infinite scroll without total count.
- All `size` parameters are limited to `50`.

## Transactions (business-critical operations)

- `ReservationServiceImpl#create` is transactional because reservation creation and decrementing available copies must be atomic.
- `ReservationServiceImpl#update` is transactional because changing reservation period/book may adjust book copies and reservation data together.
- `ReservationServiceImpl#cancel` and `ReservationServiceImpl#delete` are transactional because status/delete and restoring copies must be consistent.
