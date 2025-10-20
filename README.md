# 🅿️ Smart Parking System
## 📋 Overview
A backend system for managing smart parking operations. The system provides comprehensive parking lot management, vehicle check-in/check-out functionality, and automated fee calculation.

## 🎯 Key Features
- Parking Lot Management - Create and manage parking lots with multiple levels and slots
- Vehicle Parking - Check-in/check-out vehicles with automatic slot assignment
- Fee Calculation - Flexible pricing strategies (hourly, daily, monthly)
- RESTful API - Clean API design with comprehensive documentation
- Real-time Monitoring - Track active parking sessions and availability

# 🏗️ Design Rationale
## Architecture
The system follows a clean, modular architecture with clear separation of concerns:
- Domain Layer - Core business entities and logic
- Service Layer - Business operations and coordination
- Controller Layer - REST API endpoints
- Repository Layer - Data persistence abstraction
- Prcing Layer - External concerns (pricing, logging)

## Design Patterns
- Strategy Pattern - For flexible pricing strategies (PricingStrategy)
- Factory Pattern - For object creation (VehicleFactory, ParkingSlotFactory)
- DTO Pattern - For data transfer between layers
- Repository Pattern - For data access abstraction

## Key Design Decisions
1. Immutable DTOs - Using Java Records for data transfer objects
2. Factory-based Creation - Centralized object creation for maintainability
3. Strategy-based Pricing - Easily extensible pricing models
4. Comprehensive Error Handling - Global exception handling with meaningful messages

# 🚀 How to Build and Run
## Prerequisites
- Java 21+
- Gradle 7.6+

## Build the Project
```bash
./gradlew clean build
```
## Run the Application
```bash
./gradlew bootRun
```
## Run Tests
```bash
./gradlew test
```
## Access Points
- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:parkingdb
- Username: sa
- Password: password

# 📚 API Examples
## Admin Management
Create Parking Lot
```bash
curl -X POST "http://localhost:8080/api/v1/admin/parking-lots?name=Downtown%20Parking"
```
Add Level to Parking Lot
```bash
curl -X POST "http://localhost:8080/api/v1/admin/parking-lots/1/levels?levelName=Ground%20Floor"
```
Add Parking Slot
```bash
curl -X POST "http://localhost:8080/api/v1/admin/parking-lots/levels/1/slots?uniqueNumber=A-001&slotType=COMPACT"
```
## Parking Operations
Check-in Vehicle
```bash
curl -X POST "http://localhost:8080/api/v1/parking/check-in?licensePlate=ABC123&vehicleType=CAR&parkingLotId=1&pricingType=HOURLY"
```
Check-out by Ticket Number
```bash
curl -X POST "http://localhost:8080/api/v1/parking/check-out/ticket/TKT-123456"
```
Check-out by License Plate
```bash
curl -X POST "http://localhost:8080/api/v1/parking/check-out/vehicle/ABC123"
```
Get Active Tickets
```bash
curl -X GET "http://localhost:8080/api/v1/parking/active-tickets"
```
## Example Responses
Check-in Response
```json
{
"id": 1,
"ticketNumber": "TKT-686657A9",
"licensePlate": "ABC123",
"vehicleType": "CAR",
"slotId": 2,
"slotNumber": "A-001",
"slotType": "COMPACT",
"levelId": 1,
"entryTime": "2025-10-19T22:59:12.949065",
"exitTime": null,
"totalDuration": "Active session",
"pricingType": "HOURLY",
"calculatedFee": null
}
```
Check-out Response
```json
{
"id": 1,
"ticketNumber": "TKT-686657A9",
"licensePlate": "ABC123",
"vehicleType": "CAR",
"slotId": 2,
"slotNumber": "A-001",
"slotType": "COMPACT",
"levelId": 1,
"entryTime": "2025-10-19T22:59:12.949065",
"exitTime": "2025-10-19T23:00:26.0215159",
"totalDuration": "1 hour 1 minute",
"pricingType": "HOURLY",
"calculatedFee": 2.0
}
```
# 🧪 Testing
The project includes comprehensive test coverage:

## Unit Tests
- Service layer tests with Mockito
- Pricing strategy tests
- Factory tests

## Integration Tests
- Controller tests with MockMVC
- API endpoint validation
- Error handling tests

## Test Structure
```text
src/test/java/
├── service/          # Service unit tests
└── pricing/          # Pricing strategy tests
```
Run tests: ./gradlew test

# 🔧 Configuration
## Application Properties
Key configuration in application.yml:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:parkingdb
  jpa:
    hibernate:
      ddl-auto: create-drop
  h2:
    console:
      enabled: true
```

## Vehicle-Slot Compatibility
- CARS: COMPACT, LARGE, HANDICAPPED slots
- TRUCKS: LARGE slots only
- MOTORCYCLES: MOTORCYCLE, COMPACT slots

# 📋 Known Limitations & TODOs
## Current Limitations
- No authentication/authorization implemented
- In-memory H2 database (data lost on restart)
- Basic error handling without detailed error codes
- No pagination for large result sets
- No caching implementation

## Planned Enhancements
- Add JWT-based authentication
- Implement PostgreSQL persistence
- Add email/SMS notifications
- Implement reservation system

## Technical Debt
- Add more comprehensive integration tests
- Implement API versioning
- Implement rate limiting


# 🛠️ Technology Stack
- Java 21 - Programming language
- Spring Boot 3.5.6 - Application framework
- Spring Data JPA - Data persistence
- H2 Database - In-memory database
- MapStruct - Object mapping
- Lombok - Code generation
- JUnit 5 - Testing framework
- Mockito - Mocking framework
- SpringDoc OpenAPI - API documentation

# 👥 Development
### Project Structure
```text
src/main/java/smart/parking/
├── domain/           # Domain models, dtos and enums
├── controller/       # Controllers
├── service/          # Business logic
├── pricing/          # Pricing strategies
└── repository/       # Data access layer
```
## Code Style
- Follows Java naming conventions
- Uses Lombok for boilerplate reduction
- MapStruct for object mapping