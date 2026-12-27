# Online Shopping Microservices

A backend built with Java 21, Spring Boot, Spring Cloud and MySQL.

| Service | Port | Purpose |
|---|---|---|
| discovery-server | 8761 | Eureka service registry |
| api-gateway | 8080 | Single entry point |
| product-service | 8081 | Products and stock |
| user-service | 8082 | Users |
| order-service | 8083 | Orders; checks the user and reduces stock |
| payment-service | 8084 | Simulated payments; confirms orders |

Requires RabbitMQ running locally. Order Service sends an 'order created' message to Payment Service.

## Run locally
1. In MySQL, create `productdb`, `userdb`, `orderdb` and `paymentdb`.
2. Set the `DB_PASSWORD` environment variable to your MySQL root password.
3. Run `./mvnw spring-boot:run` in each folder, starting with `discovery-server`.

## Run with Docker
Run `docker compose up --build -d` (tested in GitHub Codespaces).

## Submission documents
- [Architecture diagram](docs/architecture.md)
- [Postman collection](docs/postman_collection.json)
- [Database schema (SQL)](database/schema.sql)
- [Screenshots](screenshots)
