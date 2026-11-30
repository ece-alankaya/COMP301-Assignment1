# Vehicle Service Management – student starter

Compilable starter template for COMP 301 Assignment 1. Java 21, Spring Boot 4.2.0, Maven, Spring Web, Spring Data JPA, H2 and Spring `RestClient`. This is not a completed solution: implement all `TODO` items and complete the assignment rubric.

## Run locally (no Docker)
1. Start instructor `parts-inventory-service` at port 8081.
2. Run `mvn spring-boot:run` here. Vehicle service listens on port 8080.
3. Health check: `GET http://localhost:8080/api/health`.
4. H2 console: `http://localhost:8080/h2-console`; JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password.

## Included
- Customer, Vehicle, ServiceAppointment and AppointmentItem entity skeletons with relationships
- JPQL and Named Query repository declarations
- Customer and vehicle registration/list endpoints
- `RestClient` wrapper skeleton and appointment service/controller TODOs

## Your implementation
Complete appointment creation and retrieval; remote part lookup and availability checks; error mapping (404, 409, 503, 400); server-side prices/totals; all required endpoints; `@RestControllerAdvice`; tests; and JSON-safe DTO responses (avoid bidirectional entity serialization recursion). Refer to the lab handout for full requirements.

# Smart Vehicle Service & Parts Reservation Platform

## COMP 301 – Assignment 1

### Student Information
- Name: Ece Alankaya
- Course: COMP 301 – Software Architectures and Tools
- Assignment: Synchronous Communication Between Microservices

## Project Description

This project implements a vehicle service management application that communicates synchronously with the instructor-provided Parts Inventory Service using Spring RestClient.

The application manages customers, vehicles, service appointments and appointment items. Part prices and availability are retrieved from the remote service before creating an appointment.

## Technologies

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Spring Web
- Spring RestClient
- Spring Boot DevTools
- H2 Database
- Lombok
- Maven

## Architecture

- Controller Layer
- Service Layer
- Repository Layer
- Entity Layer
- Remote Client Layer

Centralized exception handling is implemented using `@RestControllerAdvice`.

## Run Instructions

1. Open the projects in IntelliJ IDEA.
2. Configure Java 21 and load Maven dependencies.
3. Run the instructor-provided Parts Inventory Service on port 8081.
4. Run Vehicle Service Management on port 8080.
5. Use Postman to send HTTP requests.

## API Endpoints

| Method | Endpoint |
|---|---|
| POST | /api/customers |
| POST | /api/customers/{id}/vehicles |
| GET | /api/customers/{id}/vehicles |
| POST | /api/appointments |
| GET | /api/appointments/{id} |
| GET | /api/customers/{id}/appointments |
| GET | /api/vehicles/{id}/appointments |
| GET | /api/customers/{id}/appointments/total |

## Test Instructions

Use Postman with the base URL `http://localhost:8080`.

| Test Scenario | Expected HTTP Status |
|---|---|
| Register customer | 200 |
| Register vehicle | 200 |
| Retrieve customer vehicles | 200 |
| Create appointment with available parts | 201 |
| Insufficient part stock | 409 |
| Unknown part ID | 404 |
| Parts Inventory Service unavailable | 503 |
| Invalid request data | 400 |
| Retrieve appointments and total value | 200 |

To test service unavailability, stop the Parts Inventory Service while keeping Vehicle Service Management running.

## Database

The application uses H2 Database with JPA entity relationships, JPQL and Named Queries.

## Microservice Communication

All remote HTTP calls are synchronous. Appointment prices are calculated on the server using current part prices retrieved from the Parts Inventory Service. Appointments are rejected if the required parts are unavailable.