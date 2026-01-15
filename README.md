# Trade API Service

A RESTful API service for managing trade records built with Spring Boot and H2 database.

## Table of Contents
- [Overview](#overview)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Data Model](#data-model)
- [Testing](#testing)

## Overview

This Trade API service provides endpoints to manage trade records including creating trades, retrieving all trades with optional filters, and fetching specific trades by ID. The API is designed to be read-only after creation - trades cannot be modified or deleted.

## Technology Stack

- **Java 25**
- **Spring Boot 4.0.1**
- **Spring Data JPA** - For database operations
- **H2 Database** - In-memory database
- **Lombok** - Reduces boilerplate code with annotations
- **Maven** - Build tool
- **Tomcat** - Embedded web server

### Lombok Integration

This project uses **Project Lombok** to generate boilerplate code automatically:

- **@Data** - Generates getters, setters, toString, equals, and hashCode
- **@Builder** - Implements the Builder pattern for object creation
- **@NoArgsConstructor** - Generates no-argument constructor
- **@AllArgsConstructor** - Generates constructor with all arguments
- **@RequiredArgsConstructor** - Generates constructor for final fields (constructor injection)
- **@Slf4j** - Generates SLF4J logger field for logging

**Benefits:**
- Cleaner, more readable code
- Reduced boilerplate code significantly
- Automatic getter/setter generation
- Built-in logging capabilities
- Constructor injection made easy

## Getting Started

### Prerequisites
- Java 25 or higher
- Maven 3.x

### Installation

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### H2 Database Console

Access the H2 console at: `http://localhost:8080/h2-console`

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:tradedb`
- Username: `sa`
- Password: (leave empty)

## API Documentation

### Base URL
```
http://localhost:8080
```

### Data Model

#### Trade Object

```json
{
  "id": 1,
  "type": "buy",
  "userId": 23,
  "symbol": "ABX",
  "shares": 30,
  "price": 134,
  "timestamp": 1531522701000
}
```

**Field Description:**
- `id` (Long) - Auto-generated unique identifier (read-only)
- `type` (String) - Trade type: "buy" or "sell"
- `userId` (Long) - User identifier who made the trade
- `symbol` (String) - Stock/trade symbol (e.g., "ABX", "AAPL")
- `shares` (Integer) - Number of shares traded
- `price` (Integer) - Price per share
- `timestamp` (Long) - Unix timestamp in milliseconds

---

### Endpoints

#### 1. Create Trade

Creates a new trade record. The system automatically assigns a unique incremental ID.

**Endpoint:** `POST /trades`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "type": "buy",
  "userId": 23,
  "symbol": "ABX",
  "shares": 30,
  "price": 134,
  "timestamp": 1531522701000
}
```

**Note:** Do NOT include `id` in the request body. It will be auto-generated.

**Response:**
- **Code:** `201 Created`
- **Body:** Created trade object with auto-generated ID

**Example Response:**
```json
{
  "id": 1,
  "type": "buy",
  "userId": 23,
  "symbol": "ABX",
  "shares": 30,
  "price": 134,
  "timestamp": 1531522701000
}
```

**Curl Example:**
```bash
curl -X POST http://localhost:8080/trades \
  -H "Content-Type: application/json" \
  -d '{
    "type": "buy",
    "userId": 23,
    "symbol": "ABX",
    "shares": 30,
    "price": 134,
    "timestamp": 1531522701000
  }'
```

---

#### 2. Get All Trades

Retrieves all trades ordered by ID in ascending order. Supports optional filtering by trade type and/or user ID.

**Endpoint:** `GET /trades`

**Query Parameters:**
- `type` (optional) - Filter by trade type ("buy" or "sell")
- `userId` (optional) - Filter by user ID

**Examples:**

Get all trades:
```
GET /trades
```

Get only buy orders:
```
GET /trades?type=buy
```

Get trades for specific user:
```
GET /trades?userId=23
```

Get buy orders for specific user:
```
GET /trades?type=buy&userId=23
```

**Response:**
- **Code:** `200 OK`
- **Body:** Array of trade objects

**Example Response:**
```json
[
  {
    "id": 1,
    "type": "buy",
    "userId": 23,
    "symbol": "ABX",
    "shares": 30,
    "price": 134,
    "timestamp": 1531522701000
  },
  {
    "id": 2,
    "type": "sell",
    "userId": 122,
    "symbol": "XYZ",
    "shares": 50,
    "price": 200,
    "timestamp": 1531522702000
  }
]
```

**Curl Example:**
```bash
# Get all trades
curl http://localhost:8080/trades

# Get buy orders for user 23
curl "http://localhost:8080/trades?type=buy&userId=23"
```

---

#### 3. Get Trade by ID

Retrieves a specific trade by its unique identifier.

**Endpoint:** `GET /trades/{id}`

**Path Parameters:**
- `id` (required) - Trade ID

**Response (Success):**
- **Code:** `200 OK`
- **Body:** Trade object

**Example Response:**
```json
{
  "id": 1,
  "type": "buy",
  "userId": 23,
  "symbol": "ABX",
  "shares": 30,
  "price": 134,
  "timestamp": 1531522701000
}
```

**Response (Not Found):**
- **Code:** `404 Not Found`
- **Body:** Empty

**Curl Example:**
```bash
curl http://localhost:8080/trades/1
```

---

#### 4. Delete Trade (Not Allowed)

Attempts to delete a trade will return a method not allowed error. The API does not support deletion of trade records.

**Endpoint:** `DELETE /trades/{id}`

**Response:**
- **Code:** `405 Method Not Allowed`
- **Body:** Empty

**Curl Example:**
```bash
curl -X DELETE http://localhost:8080/trades/1
```

---

#### 5. Update Trade (Not Allowed)

Attempts to update a trade will return a method not allowed error. The API does not support modification of trade records.

**Endpoint:** `PUT /trades/{id}`

**Response:**
- **Code:** `405 Method Not Allowed`
- **Body:** Empty

**Curl Example:**
```bash
curl -X PUT http://localhost:8080/trades/1 \
  -H "Content-Type: application/json" \
  -d '{"type": "sell"}'
```

---

#### 6. Patch Trade (Not Allowed)

Attempts to partially update a trade will return a method not allowed error. The API does not support modification of trade records.

**Endpoint:** `PATCH /trades/{id}`

**Response:**
- **Code:** `405 Method Not Allowed`
- **Body:** Empty

**Curl Example:**
```bash
curl -X PATCH http://localhost:8080/trades/1 \
  -H "Content-Type: application/json" \
  -d '{"shares": 40}'
```

---

## HTTP Status Codes

| Code | Description |
|------|-------------|
| `200 OK` | Request succeeded |
| `201 Created` | Trade successfully created |
| `404 Not Found` | Trade with specified ID not found |
| `405 Method Not Allowed` | HTTP method not supported for this endpoint |

---

## Testing

### Unit Tests

This project follows **best practices** for unit testing with comprehensive test coverage:

#### Test Framework & Tools
- **JUnit 5** - Modern testing framework
- **Mockito** - Mocking framework for isolated unit tests
- **AssertJ** - Fluent assertion library
- **Spring Boot Test** - Spring integration testing support

#### Test Coverage Summary

| Test Suite | Tests | Type | Status | File |
|------------|-------|------|--------|------|
| **TradeControllerTest** | 11 | Unit Tests | ✅ Passing | `TradeControllerTest.java` |
| **TradeServiceTest** | 9 | Unit Tests | ✅ Passing | `TradeServiceTest.java` |
| **TradeRepositoryTest** | 13 | Integration Tests | ✅ Passing | `TradeRepositoryTest.java` |
| **AppApplicationTests** | 1 | Context Test | ✅ Passing | `AppApplicationTests.java` |
| **TOTAL** | **34** | - | **✅ 100%** | - |

---

#### Controller Unit Tests (11 Tests)

**File:** `src/test/java/com/trade/app/controller/TradeControllerTest.java`

Test suite for REST API endpoints using Mockito for isolated unit testing.

| Test Case | Endpoint | Scenario | Expected Result |
|-----------|----------|----------|-----------------|
| `createTrade_ShouldReturn201Created` | POST /trades | Create new trade | 201 Created |
| `getAllTrades_WithoutFilters_ShouldReturn200` | GET /trades | Get all trades | 200 OK with array |
| `getAllTrades_WithTypeFilter_ShouldReturn200` | GET /trades?type=buy | Filter by type | 200 OK filtered |
| `getAllTrades_WithUserIdFilter_ShouldReturn200` | GET /trades?userId=23 | Filter by userId | 200 OK filtered |
| `getAllTrades_WithBothFilters_ShouldReturn200` | GET /trades?type=buy&userId=23 | Filter by both | 200 OK filtered |
| `getAllTrades_WhenNoTradesExist_ShouldReturn200WithEmptyArray` | GET /trades | No trades found | 200 OK empty array |
| `getTradeById_WhenTradeExists_ShouldReturn200` | GET /trades/{id} | Trade exists | 200 OK with trade |
| `getTradeById_WhenTradeNotFound_ShouldReturn404` | GET /trades/{id} | Trade not found | 404 Not Found |
| `deleteTrade_ShouldReturn405` | DELETE /trades/{id} | Delete attempt | 405 Method Not Allowed |
| `updateTrade_ShouldReturn405` | PUT /trades/{id} | Update attempt | 405 Method Not Allowed |
| `patchTrade_ShouldReturn405` | PATCH /trades/{id} | Patch attempt | 405 Method Not Allowed |

**Example Test:**
```java
@Test
@DisplayName("POST /trades - Should create trade and return 201")
void createTrade_ShouldReturn201Created() {
    // Arrange
    Trade newTrade = Trade.builder()
            .type("buy")
            .userId(23L)
            .symbol("ABX")
            .shares(30)
            .price(134)
            .timestamp(1531522701000L)
            .build();

    when(tradeService.createTrade(any(Trade.class))).thenReturn(buyTrade);

    // Act
    ResponseEntity<Trade> response = tradeController.createTrade(newTrade);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getBody().getId()).isEqualTo(1L);
}
```

---

#### Service Unit Tests (9 Tests)

**File:** `src/test/java/com/trade/app/service/TradeServiceTest.java`

Test suite for business logic layer with mocked repository.

| Test Case | Method | Scenario | Expected Result |
|-----------|--------|----------|-----------------|
| `createTrade_ShouldReturnSavedTrade` | createTrade() | Save new trade | Trade with generated ID |
| `getAllTrades_WithoutFilters_ShouldReturnAllTrades` | getAllTrades() | Get all trades | All trades returned |
| `getAllTrades_WithTypeFilter_ShouldReturnFilteredTrades` | getAllTrades(type) | Filter by type | Only matching type |
| `getAllTrades_WithUserIdFilter_ShouldReturnFilteredTrades` | getAllTrades(userId) | Filter by userId | Only matching user |
| `getAllTrades_WithBothFilters_ShouldReturnFilteredTrades` | getAllTrades(type, userId) | Filter by both | Both conditions match |
| `getAllTrades_WithNoMatchingTrades_ShouldReturnEmptyList` | getAllTrades() | No matches | Empty list |
| `getTradeById_WhenTradeExists_ShouldReturnTrade` | getTradeById() | Trade exists | Optional with trade |
| `getTradeById_WhenTradeDoesNotExist_ShouldReturnEmptyOptional` | getTradeById() | Trade not found | Empty optional |
| `getAllTrades_ShouldCallRepositoryWithCorrectParameters` | getAllTrades() | Verify repo call | Correct params passed |

**Example Test:**
```java
@Test
@DisplayName("Should get trades filtered by both type and userId")
void getAllTrades_WithBothFilters_ShouldReturnFilteredTrades() {
    // Arrange
    List<Trade> expectedTrades = Arrays.asList(buyTrade);
    when(tradeRepository.findByTypeAndUserId("buy", 23L)).thenReturn(expectedTrades);

    // Act
    List<Trade> result = tradeService.getAllTrades("buy", 23L);

    // Assert
    assertThat(result).hasSize(1);
    assertThat(result.get(0).getType()).isEqualTo("buy");
    assertThat(result.get(0).getUserId()).isEqualTo(23L);
    verify(tradeRepository, times(1)).findByTypeAndUserId("buy", 23L);
}
```

---

#### Repository Integration Tests (13 Tests)

**File:** `src/test/java/com/trade/app/repository/TradeRepositoryTest.java`

Integration tests with real H2 database for data access layer.

| Test Case | Method | Scenario | Expected Result |
|-----------|--------|----------|-----------------|
| `save_ShouldGenerateId` | save() | Save new trade | Auto-generated ID |
| `findByTypeAndUserId_WithoutFilters_ShouldReturnAllTrades` | findByTypeAndUserId() | Get all | All trades returned |
| `findByTypeAndUserId_WithBuyType_ShouldReturnOnlyBuyTrades` | findByTypeAndUserId() | Filter buy | Only buy trades |
| `findByTypeAndUserId_WithSellType_ShouldReturnOnlySellTrades` | findByTypeAndUserId() | Filter sell | Only sell trades |
| `findByTypeAndUserId_WithUserId_ShouldReturnOnlyUserTrades` | findByTypeAndUserId() | Filter userId | Only user trades |
| `findByTypeAndUserId_WithBothFilters_ShouldReturnMatchingTrades` | findByTypeAndUserId() | Both filters | Matched trades |
| `findByTypeAndUserId_WithNoMatchingTrades_ShouldReturnEmptyList` | findByTypeAndUserId() | No matches | Empty list |
| `findById_ShouldReturnTrade` | findById() | Find existing | Trade found |
| `findById_WhenTradeNotFound_ShouldReturnEmpty` | findById() | Find non-existent | Empty optional |
| `findByTypeAndUserId_ShouldReturnTradesOrderedById` | findByTypeAndUserId() | Order check | Ordered by ID ASC |
| `save_MultipleTrades_ShouldGenerateSequentialIds` | save() | Multiple saves | Sequential IDs |
| `count_ShouldReturnCorrectCount` | count() | Count trades | Correct count |
| `deleteAll_ShouldRemoveAllTrades` | deleteAll() | Delete all | All removed |

**Example Test:**
```java
@Test
@DisplayName("Should find trades by both type and userId")
void findByTypeAndUserId_WithBothFilters_ShouldReturnMatchingTrades() {
    // Arrange
    tradeRepository.save(buyTrade1);  // type: buy, userId: 23
    tradeRepository.save(buyTrade2);  // type: buy, userId: 122
    tradeRepository.save(sellTrade1); // type: sell, userId: 122

    // Act
    List<Trade> result = tradeRepository.findByTypeAndUserId("buy", 122L);

    // Assert
    assertThat(result).hasSize(1);
    assertThat(result.get(0).getType()).isEqualTo("buy");
    assertThat(result.get(0).getUserId()).isEqualTo(122L);
}
```

---

### Running Tests

#### Run All Tests
```bash
mvn clean test
```

#### Run Specific Test Class
```bash
mvn test -Dtest=TradeControllerTest
mvn test -Dtest=TradeServiceTest
mvn test -Dtest=TradeRepositoryTest
```

#### Run Specific Test Method
```bash
mvn test -Dtest=TradeControllerTest#createTrade_ShouldReturn201Created
```

#### Run with Coverage Report
```bash
mvn clean test jacoco:report
```

View coverage report at: `target/site/jacoco/index.html`

---

### Test Best Practices Applied

1. **AAA Pattern** (Arrange-Act-Assert)
   - Clear separation of test phases
   - Easy to read and maintain

2. **Descriptive Test Names**
   - Self-documenting test cases
   - Clear intent and expected outcome

3. **@DisplayName Annotations**
   - Human-readable descriptions
   - Better test reports

4. **Test Isolation**
   - Each test is independent
   - `@BeforeEach` for setup
   - Clean database state

5. **Comprehensive Coverage**
   - Positive scenarios (happy paths)
   - Negative scenarios (error cases)
   - Edge cases (empty, not found)

6. **Proper Mocking**
   - Service layer mocks repository
   - Controller layer mocks service
   - Repository layer uses real DB (integration)

---

### Manual API Testing

#### Using test.http File

The project includes a `test.http` file with pre-configured test requests for all endpoints.

**For IntelliJ IDEA:**
1. Open `test.http`
2. Click the "Run" icon next to each request
3. View responses in the "HTTP Client" tool window

**For VS Code:**
1. Install "REST Client" extension
2. Open `test.http`
3. Click "Send Request" above each request

#### Test Data Samples in test.http

- 6 different trade creation examples
- Various filtering scenarios (by type, userId, both)
- Valid and invalid ID lookups
- Method not allowed tests (DELETE, PUT, PATCH)

---

## Project Structure

```
src/main/java/com/trade/app/
├── AppApplication.java          # Main Spring Boot application
├── controller/
│   └── TradeController.java     # REST API endpoints
├── model/
│   └── Trade.java               # JPA entity with Lombok
├── repository/
│   └── TradeRepository.java     # Data access layer
└── service/
    └── TradeService.java        # Business logic

src/test/java/com/trade/app/
├── AppApplicationTests.java              # Application context test
├── controller/
│   └── TradeControllerTest.java         # Controller unit tests (11 tests)
├── repository/
│   └── TradeRepositoryTest.java         # Repository integration tests (13 tests)
└── service/
    └── TradeServiceTest.java            # Service unit tests (9 tests)

src/main/resources/
└── application.properties       # Application configuration

test.http                        # Manual API test requests
```

### Test File Details

- **AppApplicationTests.java** - Verifies Spring context loads correctly
- **TradeControllerTest.java** - Tests all REST endpoints with mocked service layer
- **TradeServiceTest.java** - Tests business logic with mocked repository
- **TradeRepositoryTest.java** - Integration tests with real H2 database
- **test.http** - Manual API testing file with all endpoint examples

---

## Configuration

**Database Configuration** (`application.properties`):
```properties
spring.datasource.url=jdbc:h2:mem:tradedb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=update
```

**Server Configuration:**
- Port: `8080`
- Context Path: `/`

---

## API Summary with Test Coverage

| Method | Endpoint | Description | Response | Unit Tests | Integration Tests |
|--------|----------|-------------|----------|------------|-------------------|
| POST | `/trades` | Create new trade | 201 Created | ✅ 1 test | ✅ Covered |
| GET | `/trades` | Get all trades (with optional filters) | 200 OK | ✅ 5 tests | ✅ Covered |
| GET | `/trades/{id}` | Get specific trade by ID | 200 OK / 404 | ✅ 2 tests | ✅ Covered |
| DELETE | `/trades/{id}` | Delete trade (not supported) | 405 | ✅ 1 test | - |
| PUT | `/trades/{id}` | Update trade (not supported) | 405 | ✅ 1 test | - |
| PATCH | `/trades/{id}` | Patch trade (not supported) | 405 | ✅ 1 test | - |

### Test Coverage Details

#### POST /trades
- **Unit Tests:** Controller (1 test), Service (1 test), Repository (3 tests)
- **Scenarios:** Valid creation, auto-generated ID, sequential IDs
- **Coverage:** ✅ 100%

#### GET /trades
- **Unit Tests:** Controller (5 tests), Service (5 tests), Repository (5 tests)
- **Scenarios:** No filters, type filter, userId filter, both filters, empty results
- **Coverage:** ✅ 100%

#### GET /trades/{id}
- **Unit Tests:** Controller (2 tests), Service (2 tests), Repository (2 tests)
- **Scenarios:** Trade found, trade not found
- **Coverage:** ✅ 100%

#### DELETE /trades/{id}
- **Unit Tests:** Controller (1 test)
- **Scenarios:** Method not allowed
- **Coverage:** ✅ 100%

#### PUT /trades/{id}
- **Unit Tests:** Controller (1 test)
- **Scenarios:** Method not allowed
- **Coverage:** ✅ 100%

#### PATCH /trades/{id}
- **Unit Tests:** Controller (1 test)
- **Scenarios:** Method not allowed
- **Coverage:** ✅ 100%

**Overall Test Coverage: 34 tests, 100% passing**

---

## License

This project is for educational/demonstration purposes.