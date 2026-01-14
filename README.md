
# SmartLoad Optimization API

A high-performance REST API service for optimizing truck load combinations in logistics operations. Given a truck's capacity constraints and a list of available orders, the service finds the optimal combination that maximizes revenue while respecting weight, volume, route compatibility, and hazmat regulations.

## Features

- **Optimal Load Planning**: Maximizes carrier payout while respecting all constraints
- **Multi-Constraint Optimization**: Handles weight, volume, route, and hazmat requirements
- **High Performance**: Optimized algorithm handles up to 22 orders in under 800ms
- **Production-Ready**: Comprehensive validation, error handling, and health checks
- **Stateless Design**: No database required, fully in-memory processing
- **Docker Support**: Easy deployment with Docker and Docker Compose

## Algorithm

The service uses **Dynamic Programming with bitmask enumeration** to efficiently explore all valid combinations:

1. **Compatibility Grouping**: Orders are first grouped by route (origin/destination) and hazmat status
2. **Exhaustive Search with Pruning**: For each group, explores all 2^n combinations with early termination for constraint violations
3. **Optimal Selection**: Returns the combination with maximum revenue across all groups

Time Complexity: O(2^n × n) where n ≤ 22
Space Complexity: O(n)

## Technology Stack

- **Java 17**: Modern, performant JVM language
- **Spring Boot 3.2**: Production-grade framework
- **Maven**: Dependency management and build
- **Docker**: Containerization
- **JUnit 5**: Comprehensive testing

## Prerequisites

- Docker 20.10+
- Docker Compose 1.29+

OR for local development:

- Java 17+
- Maven 3.8+

## Quick Start

### Running with Docker (Recommended)

```bash
# Clone the repository
git clone https://github.com/himanshu21072002/SmartLoad.git
cd SmartLoad.git

# Build and start the service
docker compose up --build

# The service will be available at http://localhost:8080
```

### Running Locally

```bash
# Build the project
mvn clean package

# Run the application
java -jar target/load-optimizer-1.0.0.jar

# Or use Maven
mvn spring-boot:run
```

## API Documentation

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

**Response:**

```json
{
  "status": "UP"
}
```

### Optimize Load

**Endpoint:** `POST /api/v1/load-optimizer/optimize`

**Request Body:**

```json
{
  "truck": {
    "id": "truck-123",
    "max_weight_lbs": 44000,
    "max_volume_cuft": 3000
  },
  "orders": [
    {
      "id": "ord-001",
      "payout_cents": 250000,
      "weight_lbs": 18000,
      "volume_cuft": 1200,
      "origin": "Los Angeles, CA",
      "destination": "Dallas, TX",
      "pickup_date": "2025-12-05",
      "delivery_date": "2025-12-09",
      "is_hazmat": false
    },
    {
      "id": "ord-002",
      "payout_cents": 180000,
      "weight_lbs": 12000,
      "volume_cuft": 900,
      "origin": "Los Angeles, CA",
      "destination": "Dallas, TX",
      "pickup_date": "2025-12-04",
      "delivery_date": "2025-12-10",
      "is_hazmat": false
    },
    {
      "id": "ord-003",
      "payout_cents": 320000,
      "weight_lbs": 30000,
      "volume_cuft": 1800,
      "origin": "Los Angeles, CA",
      "destination": "Dallas, TX",
      "pickup_date": "2025-12-06",
      "delivery_date": "2025-12-08",
      "is_hazmat": true
    }
  ]
}

```

**Response:**

```json
{
  "truck_id": "truck-123",
  "selected_order_ids": ["ord-001", "ord-002"],
  "total_payout_cents": 430000,
  "total_weight_lbs": 30000,
  "total_volume_cuft": 2100,
  "utilization_weight_percent": 68.18,
  "utilization_volume_percent": 70.0
}
```

## Usage Examples

### Example 1: Basic Request

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d @sample-request.json
```

### Example 2: Complex Scenario

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d @sample-request-complex.json
```

### Example 3: Empty Orders

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "truck": {
      "id": "truck-empty",
      "max_weight_lbs": 44000,
      "max_volume_cuft": 3000
    },
    "orders": []
  }'
```

## Validation Rules

The API validates all inputs and returns appropriate error codes:

- **400 Bad Request**: Invalid input data

  - Missing required fields
  - Negative or zero values for weight/volume/payout
  - Invalid date formats
  - More than 22 orders
- **500 Internal Server Error**: Unexpected server errors

### Validation Example

Invalid request (missing required field):

```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d '{
    "truck": {
      "max_weight_lbs": 44000,
      "max_volume_cuft": 3000
    },
    "orders": []
  }'
```

Response:

```json
{
  "error": "Validation failed",
  "details": {
    "id": "Truck ID is required"
  }
}
```

## Constraint Handling

### Weight & Volume Constraints

- Orders are selected only if total weight ≤ truck's max_weight_lbs
- Orders are selected only if total volume ≤ truck's max_volume_cuft

### Route Compatibility

- All selected orders must have the same origin and destination
- Orders with different routes are automatically separated into different groups

### Hazmat Regulations

- Hazmat orders cannot be mixed with non-hazmat orders
- The algorithm automatically segregates hazmat and non-hazmat orders

### Time Windows

- Basic validation ensures pickup_date ≤ delivery_date for all orders
- Future enhancement: Complex time window conflict detection

## Performance Characteristics

- **Target Performance**: < 800ms for 22 orders
- **Typical Performance**:
  - 5 orders: < 10ms
  - 10 orders: < 50ms
  - 15 orders: < 200ms
  - 20 orders: < 500ms
  - 22 orders: < 800ms

Performance tested on:

- CPU: 2.5 GHz processor
- Memory: 512 MB JVM heap

## Architecture

```
assignment/
├── src/
│   ├── main/
│   │   ├── java/com/logistics/optimizer/
│   │   │   ├── OptimizerApplication.java      # Main application
│   │   │   ├── controller/
│   │   │   │   └── LoadOptimizerController.java  # REST endpoint
│   │   │   ├── service/
│   │   │   │   └── LoadOptimizationService.java  # Core algorithm
│   │   │   ├── model/
│   │   │   │   ├── Order.java
│   │   │   │   ├── Truck.java
│   │   │   │   ├── OptimizationRequest.java
│   │   │   │   └── OptimizationResponse.java
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java   # Error handling
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/logistics/optimizer/
│           └── service/
│               └── LoadOptimizationServiceTest.java
├── Dockerfile                 # Multi-stage build
├── docker-compose.yml         # Container orchestration
├── pom.xml                    # Maven configuration
├── sample-request.json        # Example request
└── README.md
```

## Development

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=LoadOptimizationServiceTest

# Run with coverage
mvn test jacoco:report
```

### Building

```bash
# Clean and build
mvn clean package

# Skip tests
mvn clean package -DskipTests

# Build Docker image manually
docker build -t load-optimizer:latest .
```

## Edge Cases Handled

1. **Empty orders list**: Returns empty selection
2. **No feasible combination**: Returns empty selection
3. **Single order**: Returns that order if it fits
4. **All orders exceed capacity**: Returns empty selection
5. **Hazmat mixing**: Automatically segregated
6. **Multiple routes**: Processed separately, best solution returned
7. **Exact capacity match**: Handled correctly
8. **Large payouts**: Uses 64-bit long integers

## Troubleshooting

### Service won't start

```bash
# Check if port 8080 is already in use
lsof -i :8080

# Use different port
docker compose run -p 8081:8080 load-optimizer
```

### Out of memory errors

```bash
# Increase JVM heap size in docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx1g -Xms512m
```

>>>>>>> master
>>>>>>>
>>>>>>
>>>>>
>>>>
>>>
>>
