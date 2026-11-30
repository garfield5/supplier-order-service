# Supplier Order Service

A synthetic supplier application for creating and retrieving orders. Each order contains one product code and a quantity.

## Run locally

Use JDK 21 and a local PostgreSQL database named `supplier_orders`. Set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` for a local role that can create tables in that database. Set `SPRING_DATASOURCE_URL` if it differs from `jdbc:postgresql://localhost:5432/supplier_orders`. The app uses Hibernate schema updates for this local fixture.

```sh
sh ./mvnw verify
sh ./mvnw spring-boot:run
```

On Windows, run `.\mvnw.cmd verify` and `.\mvnw.cmd spring-boot:run`. The tests use mocked persistence and run without PostgreSQL.

## API

| Request | Successful response |
| --- | --- |
| `POST /orders` with `{"productCode":"SKU-001","quantity":2}` | `201 Created` with the order and a `Location` header |
| `GET /orders/{id}` | `200 OK` with the order, including its generated ID |

`productCode` must be nonblank and at most 64 characters. `quantity` must be a positive integer. Invalid requests return `400`. Unknown order IDs return `404`.
