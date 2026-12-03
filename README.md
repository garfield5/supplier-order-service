# Supplier Order Service

A synthetic supplier application for creating and retrieving orders. Each order contains one product code and a quantity.

## Run locally

Use JDK 21 and Docker Compose. The `local` Spring profile uses the synthetic Compose credentials and connects to PostgreSQL on localhost port 5432.

```sh
docker compose up -d --wait
sh ./mvnw spring-boot:run "-Dspring-boot.run.profiles=local"
```

On Windows, substitute `.\mvnw.cmd` for `sh ./mvnw`. Run `docker compose down` to stop PostgreSQL and retain the local data in its named volume.

Run `./mvnw test` for unit tests or `./mvnw verify` for unit and integration tests. Integration tests require Docker and start their own PostgreSQL container independently of Compose.

## API

| Request | Successful response |
| --- | --- |
| `POST /orders` with `{"productCode":"SKU-001","quantity":2}` | `201 Created` with the order and a `Location` header |
| `GET /orders/{id}` | `200 OK` with the order, including its generated ID |

`productCode` must be nonblank and at most 64 characters. `quantity` must be a positive integer. Invalid requests return `400`. Unknown order IDs return `404`.
