# Employee Service

Microservice built with **Java 17**, **Spring Boot 2.7.18**, and **Maven** for managing employee records.

## Tech Stack
- Java 17
- Spring Boot 2.7.18 (Web, Data JPA, Validation, Actuator)
- H2 In-Memory Database (configurable for MySQL/Oracle)
- Springdoc OpenAPI / Swagger UI
- JUnit 5 & Mockito
- Docker & GitHub Actions CI

## Running Locally
```bash
mvn spring-boot:run
```

## Running Tests
```bash
mvn test
```

## API Documentation & Health
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`
- **H2 Console:** `http://localhost:8080/h2-console`

## Postman Collection
Import `postman/employee-service.postman_collection.json` into Postman to test all endpoints (`GET`, `POST` batch/single, `PUT`, `DELETE`, `SEARCH`, and `Health Check`).

## Docker
```bash
docker build -t employee-service:1.0.0 .
docker run -p 8080:8080 employee-service:1.0.0
```
