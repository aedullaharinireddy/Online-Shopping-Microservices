# Architecture

```mermaid
flowchart TD
    C[Client / Postman] --> G[API Gateway 8080]
    G --> U[User 8082]
    G --> P[Product 8081]
    G --> O[Order 8083]
    G --> Y[Payment 8084]
    O -->|check user| U
    O -->|reduce stock| P
    Y -->|check and confirm order| O
    O -->|order created| R[(RabbitMQ)]
    R --> Y
    U --> UD[(userdb)]
    P --> PD[(productdb)]
    O --> OD[(orderdb)]
    Y --> YD[(paymentdb)]
    G -.-> E[Eureka 8761]
    U -.-> E
    P -.-> E
    O -.-> E
    Y -.-> E
```
