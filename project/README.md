# Saga Bank Microservices

A comprehensive bank management system built with Spring Boot microservices architecture implementing the Saga design pattern for distributed transactions.

## Architecture Overview

The application consists of the following microservices:

- **Eureka Server** (Port 8761) - Service Discovery
- **API Gateway** (Port 8080) - Gateway and Load Balancer
- **Account Service** (Port 8081) - Account management
- **Transaction Service** (Port 8082) - Transaction logging
- **Saga Orchestrator** (Port 8083) - Saga pattern implementation

## Features

- **Saga Pattern Implementation**: Ensures data consistency across distributed transactions
- **Event-Driven Architecture**: Uses RabbitMQ for asynchronous communication
- **Service Discovery**: Eureka server for service registration and discovery
- **API Gateway**: Single entry point for all client requests
- **Compensation Logic**: Automatic rollback on transaction failures
- **H2 Database**: In-memory databases for each service
- **REST APIs**: Full CRUD operations for accounts and transactions

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- RabbitMQ Server
- Git

## Quick Setup

### 1. Install RabbitMQ

**Windows:**
```bash
# Using Chocolatey
choco install rabbitmq

# Or download from https://www.rabbitmq.com/download.html
```

**MacOS:**
```bash
# Using Homebrew
brew install rabbitmq
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt-get update
sudo apt-get install rabbitmq-server
```

### 2. Start RabbitMQ
```bash
# Start RabbitMQ service
sudo systemctl start rabbitmq-server

# Or on Windows/MacOS
rabbitmq-server
```

### 3. Build and Run Services

**Option 1: Run All Services Individually**
```bash
# Build the project
mvn clean install

# Terminal 1 - Eureka Server
cd eureka-server
mvn spring-boot:run

# Terminal 2 - API Gateway (wait for Eureka to start)
cd api-gateway
mvn spring-boot:run

# Terminal 3 - Account Service
cd account-service
mvn spring-boot:run

# Terminal 4 - Transaction Service
cd transaction-service
mvn spring-boot:run

# Terminal 5 - Saga Orchestrator
cd saga-orchestrator
mvn spring-boot:run
```

**Option 2: Using Maven from Root**
```bash
# Build all modules
mvn clean install

# Run services (in separate terminals)
mvn -pl eureka-server spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl account-service spring-boot:run
mvn -pl transaction-service spring-boot:run
mvn -pl saga-orchestrator spring-boot:run
```

### 4. Verify Services

- **Eureka Dashboard**: http://localhost:8761
- **API Gateway**: http://localhost:8080
- **Account Service**: http://localhost:8081/api/accounts
- **Transaction Service**: http://localhost:8082/api/transactions
- **Saga Orchestrator**: http://localhost:8083/api/transfers

## API Usage

### Sample Accounts (Auto-created on startup)
The system creates 3 sample accounts on startup. Check the console logs for account IDs.

### 1. Get All Accounts
```bash
curl -X GET http://localhost:8080/api/accounts
```

### 2. Create Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC004",
    "accountHolderName": "Alice Brown",
    "balance": 1000.00,
    "accountType": "CHECKING"
  }'
```

### 3. Initiate Transfer (Saga Pattern)
```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountId": "REPLACE_WITH_ACTUAL_ID",
    "toAccountId": "REPLACE_WITH_ACTUAL_ID",
    "amount": 100.00,
    "description": "Test transfer"
  }'
```

### 4. Check Transfer Status
```bash
curl -X GET http://localhost:8080/api/transfers/{sagaId}
```

### 5. Get Account Transactions
```bash
curl -X GET http://localhost:8080/api/transactions/account/{accountId}
```

## Saga Pattern Flow

1. **Transfer Initiated**: Client calls `/api/transfers` with transfer details
2. **Debit Phase**: Saga orchestrator sends debit event to account service
3. **Credit Phase**: On successful debit, credit event is sent for destination account
4. **Completion**: Both operations successful → transfer completed
5. **Compensation**: If credit fails → compensating transaction credits back the debited amount

## Database Access

Each service uses H2 in-memory database with console access:

- **Account Service**: http://localhost:8081/h2-console
- **Transaction Service**: http://localhost:8082/h2-console
- **Saga Orchestrator**: http://localhost:8083/h2-console

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:[servicename]db`
- Username: `sa`
- Password: (empty)

## Monitoring

- **Eureka Dashboard**: http://localhost:8761
- **Health Endpoints**: 
  - http://localhost:8081/actuator/health
  - http://localhost:8082/actuator/health
  - http://localhost:8083/actuator/health

## Testing Scenarios

### 1. Successful Transfer
```bash
# Transfer money between accounts with sufficient balance
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId": "ID1", "toAccountId": "ID2", "amount": 50.00, "description": "Successful transfer"}'
```

### 2. Failed Transfer (Insufficient Balance)
```bash
# Try to transfer more than available balance
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId": "ID1", "toAccountId": "ID2", "amount": 10000.00, "description": "Should fail"}'
```

## Troubleshooting

### Common Issues

1. **RabbitMQ Connection Error**
   - Ensure RabbitMQ server is running
   - Check port 5672 is available

2. **Service Registration Issues**
   - Ensure Eureka server starts first
   - Check port 8761 is available

3. **Port Conflicts**
   - Verify ports 8080, 8081, 8082, 8083, 8761 are available
   - Modify application.yml files if needed

### Service Startup Order
1. RabbitMQ Server
2. Eureka Server (8761)
3. Account Service, Transaction Service, Saga Orchestrator (any order)
4. API Gateway (last)

## Project Structure
```
saga-bank-microservices/
├── common-lib/              # Shared events and DTOs
├── eureka-server/           # Service discovery
├── api-gateway/             # API gateway and routing
├── account-service/         # Account management
├── transaction-service/     # Transaction logging
├── saga-orchestrator/       # Saga pattern implementation
└── README.md
```

## Technologies Used

- **Spring Boot 3.2.0**
- **Spring Cloud 2023.0.0**
- **Spring Cloud Stream** (RabbitMQ)
- **Spring Data JPA**
- **H2 Database**
- **Netflix Eureka**
- **Spring Cloud Gateway**
- **Maven**

## License

This project is for educational purposes demonstrating microservices architecture with Saga pattern implementation.