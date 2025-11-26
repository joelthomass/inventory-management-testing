# Inventory Management System - Mutation Testing Project

**Course:** CSE 731 - Software Testing 
**Term:** I 2025-26 
**Institution:** IIIT Bangalore 
**Team Members:** MT2024070,MT2024084
**Submission Date:** November 25, 2025


---

## Project Overview

A Spring Boot REST API application for inventory management with comprehensive unit and integration testing, featuring mutation testing using PIT (Pitest).

**Key Features:**
- Complete CRUD operations for Products, Orders, and Stock Transactions
- 35 REST API endpoints
- Automated stock management
- Order lifecycle management with status transitions
- Stock transaction tracking
- Business validation and error handling

**Statistics:**
- **Total Lines of Code:** ~1,800 (excluding tests and documentation)
- **Test Cases:** 94 (55 unit tests + 39 integration tests)
- **Line Coverage:** 85%
- **Mutation Coverage:** 57%
- **Test Strength:** 76%

---

## Code Repository

**GitHub Repository:** https://github.com/YOUR-USERNAME/inventory-management-testing

**Branch:** main

**Clone Command:**
```bash
git clone https://github.com/YOUR-USERNAME/inventory-management-testing.git
cd inventory-management-testing
```

---

## Team Contributions

### Member 1: Joel Thomas-MT2024084
**Responsibilities (50%):**
- Domain modeling (Product, Order, OrderItem, StockTransaction entities)
- Repository layer implementation with custom queries
- ProductService and ProductController implementation
- Unit tests for ProductService (26 tests)
- Integration tests for ProductController (20 tests)
- Exception handling framework
- Validation utilities (ValidationUtils)

**Deliverables:**
- `src/main/java/com/iiitb/inventorymanagement/model/`
- `src/main/java/com/iiitb/inventorymanagement/repository/`
- `src/main/java/com/iiitb/inventorymanagement/service/ProductService.java`
- `src/main/java/com/iiitb/inventorymanagement/controller/ProductController.java`
- `src/test/java/com/iiitb/inventorymanagement/service/ProductServiceTest.java`
- `src/test/java/com/iiitb/inventorymanagement/controller/ProductControllerIntegrationTest.java`

### Member 2: Lomada Gnanendhar Reddy-MT2024084
**Responsibilities (50%):**
- OrderService and StockTransactionService implementation
- OrderController and StockTransactionController implementation
- Unit tests for OrderService (17 tests) and StockTransactionService (11 tests)
- Integration tests for OrderController (12 tests) and StockTransactionController (7 tests)
- Calculation utilities (CalculationUtils, OrderNumberGenerator)
- PIT mutation testing configuration and analysis
- Postman collection creation
- Documentation (README, test reports)

**Deliverables:**
- `src/main/java/com/iiitb/inventorymanagement/service/OrderService.java`
- `src/main/java/com/iiitb/inventorymanagement/service/StockTransactionService.java`
- `src/main/java/com/iiitb/inventorymanagement/controller/OrderController.java`
- `src/main/java/com/iiitb/inventorymanagement/controller/StockTransactionController.java`
- `src/test/java/com/iiitb/inventorymanagement/service/OrderServiceTest.java`
- `src/test/java/com/iiitb/inventorymanagement/service/StockTransactionServiceTest.java`
- `src/test/java/com/iiitb/inventorymanagement/controller/OrderControllerIntegrationTest.java`
- `src/test/java/com/iiitb/inventorymanagement/controller/StockTransactionControllerIntegrationTest.java`
- `pom.xml` (PIT configuration)
- `postman_collection.json`
- `README.md`

**Note:** Both team members collaborated on code reviews, debugging, and testing strategy discussions.

---

## Technology Stack

### Core Technologies
- **Language:** Java 17
- **Framework:** Spring Boot 3.4.12
- **Build Tool:** Maven 3.x
- **Database:** H2 (in-memory for testing), MySQL (production-ready)

### Testing Tools
- **Unit Testing:** JUnit 5 (Jupiter)
- **Mocking:** Mockito
- **Integration Testing:** Spring Boot Test, MockMvc
- **Mutation Testing:** PIT (Pitest) v1.15.3 with JUnit 5 plugin v1.2.1
- **API Testing:** Postman

### Dependencies
- Spring Web
- Spring Data JPA
- H2 Database
- MySQL Driver
- Lombok
- Validation API
- Spring Boot DevTools

---

## Project Structure
```
inventory-management/
├── src/
│   ├── main/
│   │   ├── java/com/iiitb/inventorymanagement/
│   │   │   ├── model/               # Domain entities
│   │   │   │   ├── Product.java
│   │   │   │   ├── Order.java
│   │   │   │   ├── OrderItem.java
│   │   │   │   └── StockTransaction.java
│   │   │   ├── repository/          # JPA repositories
│   │   │   │   ├── ProductRepository.java
│   │   │   │   ├── OrderRepository.java
│   │   │   │   └── StockTransactionRepository.java
│   │   │   ├── service/             # Business logic (~1150 lines)
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── OrderService.java
│   │   │   │   └── StockTransactionService.java
│   │   │   ├── controller/          # REST APIs (35 endpoints)
│   │   │   │   ├── ProductController.java
│   │   │   │   ├── OrderController.java
│   │   │   │   └── StockTransactionController.java
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── exception/           # Custom exceptions & handlers
│   │   │   └── util/                # Utility classes
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/iiitb/inventorymanagement/
│           ├── service/              # Unit tests (54 tests)
│           │   ├── ProductServiceTest.java
│           │   ├── OrderServiceTest.java
│           │   └── StockTransactionServiceTest.java
│           └── controller/           # Integration tests (39 tests)
│               ├── ProductControllerIntegrationTest.java
│               ├── OrderControllerIntegrationTest.java
│               └── StockTransactionControllerIntegrationTest.java
├── target/
│   ├── pit-reports/                 # Mutation testing reports
│   └── surefire-reports/            # Test execution reports
├── pom.xml                          # Maven configuration
├── postman_collection.json          # API testing collection
└── README.md
```

---

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Git
- Postman (optional, for API testing)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)


## Testing Strategy

### 1. Test Case Design Strategy

**Chosen Strategy:** Combination of **Equivalence Partitioning**, **Boundary Value Analysis**, and **State Transition Testing**

**Rationale:**
- **Equivalence Partitioning:** Divides input data into valid and invalid partitions (e.g., price > 0, quantity >= 0)
- **Boundary Value Analysis:** Tests edge cases (e.g., stock = 0, price = 0.01, quantity at reorder level)
- **State Transition Testing:** Tests order status transitions (PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED)

### 2. Test Categories

#### Unit Tests (55 tests)
**Purpose:** Test individual methods in isolation using mocks

**Coverage:**
- **ProductServiceTest (26 tests):** Product CRUD, stock management, validation
- **OrderServiceTest (17 tests):** Order creation, status updates, cancellation logic
- **StockTransactionServiceTest (11 tests):** Transaction recording, stock adjustments

**Key Test Scenarios:**
- Valid input handling
- Invalid input validation (negative prices, invalid SKU)
- Duplicate resource detection
- Not found scenarios
- Business logic validation (insufficient stock, invalid status transitions)

#### Integration Tests (39 tests)
**Purpose:** Test complete request-response flow with actual database

**Coverage:**
- **ProductControllerIntegrationTest (20 tests):** All 18 Product API endpoints
- **OrderControllerIntegrationTest (12 tests):** All 10 Order API endpoints
- **StockTransactionControllerIntegrationTest (7 tests):** All 7 Transaction API endpoints

**Key Test Scenarios:**
- HTTP status code validation (200, 201, 400, 404, 409, 500)
- JSON request/response validation
- Database state verification
- Error handling with proper error responses

### 3. Mutation Testing Strategy

**Mutation Operators Used (10 operators):**
1. **CONDITIONALS_BOUNDARY** - Changes < to <=, > to >= (unit level)
2. **INCREMENTS** - Changes ++x to --x, x++ to x-- (unit level)
3. **INVERT_NEGS** - Changes -x to +x (unit level)
4. **MATH** - Changes +, -, *, / operators (unit level)
5. **NEGATE_CONDITIONALS** - Changes ==, !=, <, > (integration level)
6. **VOID_METHOD_CALLS** - Removes void method calls (integration level)
7. **NULL_RETURNS** - Returns null instead of actual value (integration level)
8. **PRIMITIVE_RETURNS** - Changes primitive return values
9. **FALSE_RETURNS** - Returns false instead of true
10. **TRUE_RETURNS** - Returns true instead of false

**Target Classes:**
- `service.*` (ProductService, OrderService, StockTransactionService)
- `controller.*` (ProductController, OrderController, StockTransactionController)
- `util.*` (ValidationUtils, CalculationUtils, OrderNumberGenerator)

---

## Test Execution

### Run All Tests
```bash
mvn clean test
```

**Expected Output:**
```
Tests run: 94, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Run Unit Tests Only
```bash
mvn test -Dtest="*ServiceTest"
```

### Run Integration Tests Only
```bash
mvn test -Dtest="*IntegrationTest"
```

### Run Mutation Testing
```bash
mvn clean test-compile org.pitest:pitest-maven:mutationCoverage
```

**Duration:** ~1-2 minutes  
**Output Location:** `target/pit-reports/index.html`

### View Mutation Testing Report
```bash
# Linux/Mac
xdg-open target/pit-reports/index.html

# Windows
start target/pit-reports/index.html
```

---

## Mutation Testing Results

### Overall Metrics
- **Line Coverage:** 85% (406/476 lines in mutated classes)
- **Mutation Coverage:** 57% (112/196 mutations killed)
- **Test Strength:** 76% (excluding uncovered code)
- **Total Tests Run:** 311 test executions
- **Tests per Mutation:** 1.59 average

### Detailed Results by Mutator

| Mutator | Generated | Killed | Survived | No Coverage | Kill Rate |
|---------|-----------|--------|----------|-------------|-----------|
| NullReturnValsMutator | 72 | 51 | 2 | 19 | 71% |
| NegateConditionalsMutator | 61 | 43 | 4 | 14 | 70% |
| BooleanFalseReturnValsMutator | 3 | 2 | 0 | 1 | 67% |
| BooleanTrueReturnValsMutator | 16 | 7 | 1 | 8 | 44% |
| VoidMethodCallMutator | 20 | 5 | 14 | 1 | 25% |
| MathMutator | 9 | 2 | 5 | 2 | 22% |
| ConditionalsBoundaryMutator | 13 | 2 | 9 | 2 | 15% |
| PrimitiveReturnsMutator | 2 | 0 | 0 | 2 | 0% |

### Interpretation
- **Strong Areas:** Null handling (71%) and conditional negation (70%) show robust test coverage
- **Weak Areas:** Boundary conditions (15%) and math operations (22%) need additional tests
- **Coverage Gaps:** 49 mutations had no test coverage, indicating untested code paths

### Key Findings
1. **Service Layer:** 70%+ mutation coverage - well tested
2. **Controller Layer:** 60-65% mutation coverage - good coverage
3. **Utility Classes:** 40-50% mutation coverage - needs improvement
4. **Logging Statements:** Filtered out by PIT (considered junk mutations)

---

## API Documentation

### Product APIs (18 endpoints)
```
POST   /api/products                           # Create product
GET    /api/products/{id}                      # Get by ID
GET    /api/products/sku/{sku}                 # Get by SKU
GET    /api/products                           # Get all
GET    /api/products/category/{category}       # Get by category
GET    /api/products/active                    # Get active products
GET    /api/products/reorder                   # Get products needing reorder
GET    /api/products/search?term=              # Search products
PUT    /api/products/{id}                      # Update product
DELETE /api/products/{id}                      # Soft delete
PATCH  /api/products/{id}/stock                # Update stock
PATCH  /api/products/{id}/adjust-stock         # Adjust stock (+/-)
PATCH  /api/products/{id}/status               # Update status
GET    /api/products/{id}/stock-available      # Check availability
GET    /api/products/{id}/needs-reorder        # Check reorder needed
```

### Order APIs (10 endpoints)
```
POST   /api/orders                             # Create order
GET    /api/orders/{id}                        # Get by ID
GET    /api/orders/number/{orderNumber}        # Get by order number
GET    /api/orders                             # Get all
GET    /api/orders/status/{status}             # Get by status
GET    /api/orders/customer/{email}            # Get by customer
PATCH  /api/orders/{id}/status                 # Update status
PATCH  /api/orders/{id}/cancel                 # Cancel order
PATCH  /api/orders/{id}/confirm                # Confirm order
POST   /api/orders/calculate-total             # Calculate total
```

### Stock Transaction APIs (7 endpoints)
```
POST   /api/stock-transactions                 # Record transaction
GET    /api/stock-transactions/{id}            # Get by ID
GET    /api/stock-transactions                 # Get all
GET    /api/stock-transactions/product/{id}    # Get by product
GET    /api/stock-transactions/type/{type}     # Get by type
GET    /api/stock-transactions/date-range      # Get by date range
GET    /api/stock-transactions/performed-by/{user}  # Get by user
```

### Postman Collection
Import `postman_collection.json` into Postman to test all endpoints with pre-configured requests.

---

## Known Issues and Limitations

1. **Mutation Coverage:** Current coverage is 57%. Target was >80% but time constraints limited additional test creation.
2. **Boundary Mutations:** Low kill rate (15%) for ConditionalsBoundaryMutator - requires more edge case tests.
3. **Void Method Calls:** 14 survived mutations in logging and audit methods - intentionally not critical.
4. **Database:** Uses H2 in-memory for testing. Switch to MySQL for production by updating application.properties.

---

## Future Enhancements

1. **Increase Mutation Coverage:**
   - Add more boundary value tests
   - Test mathematical operations thoroughly
   - Add tests for utility methods

2. **Additional Features:**
   - User authentication and authorization
   - Product categories with hierarchies
   - Advanced reporting and analytics
   - Email notifications for low stock

3. **Performance Testing:**
   - Load testing with JMeter
   - Stress testing for concurrent orders
   - Database query optimization

4. **Security:**
   - Input sanitization improvements
   - Rate limiting
   - SQL injection prevention validation

---


