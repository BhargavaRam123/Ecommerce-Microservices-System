<!-- E-Commerce Microservices System - A Spring Boot based distributed system with Eureka, Gateway, and fault-tolerant inter-service communication -->

# E-Commerce Microservices System

A distributed E-Commerce backend system built with Spring Boot and Spring Cloud, implementing microservices architecture with service discovery, API Gateway, and inter-service communication.

## Architecture Overview

```
Client
  ↓
API Gateway (8080)
  ↓
Eureka Server (8761)
  ↓
  ├── Product Service (8081)
  └── Order Service (8082)
```

## Technologies Used

- **Spring Boot** 3.1.5
- **Spring Cloud** 2022.0.4
- **Netflix Eureka** - Service Discovery
- **Spring Cloud Gateway** - API Gateway
- **OpenFeign** - Inter-service Communication
- **Resilience4j** - Fault Tolerance (Circuit Breaker, Retry)
- **Spring Data JPA** - Data Persistence
- **H2 Database** - In-memory Database
- **Lombok** - Boilerplate Code Reduction
- **Maven** - Build Tool

## Microservices

### 1. Eureka Server (Port: 8761)

Service registry that maintains a list of all available microservices.

**URL:** http://localhost:8761

**Responsibilities:**
- Service registration
- Service discovery
- Health monitoring

### 2. API Gateway (Port: 8080)

Single entry point for all client requests with intelligent routing.

**Routes:**
- `/products/**` → PRODUCT-SERVICE
- `/orders/**` → ORDER-SERVICE

**Features:**
- Centralized routing
- Load balancing
- Service discovery integration

### 3. Product Service (Port: 8081)

Manages product inventory and operations.

**Base URL:** http://localhost:8080/products

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/products` | Add a new product |
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |
| PUT | `/products/reduce/{id}?quantity=X` | Reduce product quantity |

**Product Entity:**
```json
{
  "id": 1,
  "name": "Laptop",
  "price": 50000,
  "quantity": 10
}
```

### 4. Order Service (Port: 8082)

Handles order placement and management with communication to Product Service.

**Base URL:** http://localhost:8080/orders

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders` | Place a new order |
| GET | `/orders` | Get all orders |
| GET | `/orders/{id}` | Get order by ID |

**Order Request:**
```json
{
  "productId": 1,
  "quantity": 2
}
```

**Order Response:**
```json
{
  "orderId": 1,
  "status": "SUCCESS",
  "totalAmount": 40000
}
```

## Prerequisites

- JDK 17 or higher
- Maven 3.6+
- Git

## Getting Started

### Clone the Repository

```bash
git clone <repository-url>
cd microservices
```

### Build All Services

```bash
mvn clean install
```

### Start Services

#### Option 1: Using PowerShell Script (Recommended)

```powershell
.\start-all.ps1
```

#### Option 2: Manual Start (in separate terminals)

**1. Start Eureka Server**
```bash
cd eureka-server
mvn spring-boot:run
```

**2. Start API Gateway** (wait 15 seconds)
```bash
cd api-gateway
mvn spring-boot:run
```

**3. Start Product Service** (wait 10 seconds)
```bash
cd product-service
mvn spring-boot:run
```

**4. Start Order Service** (wait 10 seconds)
```bash
cd order-service
mvn spring-boot:run
```

## Usage Examples

### 1. Add a Product

```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mobile",
    "price": 20000,
    "quantity": 5
  }'
```

### 2. Get All Products

```bash
curl http://localhost:8080/products
```

### 3. Get Product by ID

```bash
curl http://localhost:8080/products/1
```

### 4. Place an Order

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

### 5. Get All Orders

```bash
curl http://localhost:8080/orders
```

### 6. Get Order by ID

```bash
curl http://localhost:8080/orders/1
```

## Order Flow

1. Client sends order request to API Gateway
2. API Gateway routes to Order Service
3. Order Service calls Product Service via Feign Client
4. Product Service validates stock availability
5. Product Service reduces product quantity
6. Order Service calculates total amount
7. Order Service saves order
8. Success response returned to client

## Fault Tolerance

The Order Service implements Resilience4j patterns:

### Circuit Breaker
- Sliding window size: 10
- Failure rate threshold: 50%
- Wait duration in open state: 10 seconds
- Minimum number of calls: 5

### Retry
- Max attempts: 3
- Wait duration: 2 seconds

### Fallback
When Product Service is unavailable, Order Service returns:
```json
{
  "status": "FAILED"
}
```

## Exception Handling

All services implement global exception handling with standardized error responses:

```json
{
  "timestamp": "2026-02-19T10:00:00",
  "message": "Error description",
  "status": 400
}
```

**Custom Exceptions:**
- `ProductNotFoundException` (404)
- `InsufficientStockException` (400)
- `OrderNotFoundException` (404)

## Database Access

Both Product Service and Order Service use H2 in-memory databases.

**H2 Console:**
- Product Service: http://localhost:8081/h2-console
- Order Service: http://localhost:8082/h2-console

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:productdb` / `jdbc:h2:mem:orderdb`
- Username: `sa`
- Password: (empty)

## Load Balancing

Spring Cloud LoadBalancer automatically distributes traffic when multiple instances are running.

**Example: Run multiple Product Service instances**
```bash
# Terminal 1
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081

# Terminal 2
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083

# Terminal 3
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8084
```

## Monitoring

### Eureka Dashboard
Access the Eureka dashboard to view all registered services:
- **URL:** http://localhost:8761
- View service instances, health status, and metadata

## Project Structure

```
microservices/
├── eureka-server/              # Service Registry
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── pom.xml
├── api-gateway/                # API Gateway
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── pom.xml
├── product-service/            # Product Management
│   ├── src/main/java/
│   │   └── com/ecommerce/product/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       └── exception/
│   ├── src/main/resources/
│   └── pom.xml
├── order-service/              # Order Management
│   ├── src/main/java/
│   │   └── com/ecommerce/order/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       ├── dto/
│   │       ├── client/
│   │       └── exception/
│   ├── src/main/resources/
│   └── pom.xml
├── pom.xml                     # Parent POM
└── start-all.ps1              # Startup script
```

## Testing the System

### Scenario: Complete Order Flow

1. **Add a product:**
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop", "price": 50000, "quantity": 10}'
```

2. **Verify product exists:**
```bash
curl http://localhost:8080/products/1
```

3. **Place an order:**
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "quantity": 2}'
```

4. **Check updated product quantity:**
```bash
curl http://localhost:8080/products/1
# Quantity should now be 8
```

5. **View order details:**
```bash
curl http://localhost:8080/orders/1
```

## Troubleshooting

### Services not registering with Eureka
- Wait 30 seconds for services to register
- Check Eureka dashboard at http://localhost:8761
- Verify eureka.client.service-url.defaultZone is correct

### Connection refused errors
- Ensure services are started in correct order
- Eureka Server must be running first
- Check if ports 8080, 8081, 8082, 8761 are available

### Order placement fails
- Verify Product Service is running and registered
- Check if product exists and has sufficient quantity
- Review Order Service logs for Feign client errors

## Future Enhancements

- [ ] Add authentication and authorization (Spring Security + JWT)
- [ ] Implement distributed tracing (Zipkin/Sleuth)
- [ ] Add centralized configuration (Spring Cloud Config)
- [ ] Implement API rate limiting
- [ ] Add Kafka for event-driven architecture
- [ ] Containerize with Docker
- [ ] Orchestrate with Kubernetes
- [ ] Add comprehensive unit and integration tests
- [ ] Implement API documentation (Swagger/OpenAPI)
- [ ] Add monitoring and metrics (Prometheus/Grafana)

## License

This project is for educational purposes.

## Contact

For questions or support, please open an issue in the repository.

