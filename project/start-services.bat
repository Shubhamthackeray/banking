@echo off
echo Starting Saga Bank Microservices...
echo.

echo Installing dependencies...
call mvn clean install -DskipTests

echo.
echo Starting RabbitMQ (make sure it's installed)...
start "RabbitMQ" rabbitmq-server

echo.
echo Waiting for RabbitMQ to start...
timeout /t 10

echo Starting Eureka Server...
start "Eureka Server" cmd /k "cd eureka-server && mvn spring-boot:run"

echo.
echo Waiting for Eureka Server to start...
timeout /t 30

echo Starting Account Service...
start "Account Service" cmd /k "cd account-service && mvn spring-boot:run"

echo Starting Transaction Service...
start "Transaction Service" cmd /k "cd transaction-service && mvn spring-boot:run"

echo Starting Saga Orchestrator...
start "Saga Orchestrator" cmd /k "cd saga-orchestrator && mvn spring-boot:run"

echo.
echo Waiting for services to start...
timeout /t 30

echo Starting API Gateway...
start "API Gateway" cmd /k "cd api-gateway && mvn spring-boot:run"

echo.
echo All services are starting up!
echo Check the following URLs:
echo - Eureka Dashboard: http://localhost:8761
echo - API Gateway: http://localhost:8080
echo - Accounts: http://localhost:8080/api/accounts
echo - Transfers: http://localhost:8080/api/transfers
echo.
pause