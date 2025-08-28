#!/bin/bash

echo "Starting Saga Bank Microservices..."
echo

echo "Installing dependencies..."
mvn clean install -DskipTests

echo
echo "Starting RabbitMQ (make sure it's installed)..."
rabbitmq-server &

echo
echo "Waiting for RabbitMQ to start..."
sleep 10

echo "Starting Eureka Server..."
cd eureka-server
mvn spring-boot:run &
EUREKA_PID=$!
cd ..

echo
echo "Waiting for Eureka Server to start..."
sleep 30

echo "Starting Account Service..."
cd account-service
mvn spring-boot:run &
ACCOUNT_PID=$!
cd ..

echo "Starting Transaction Service..."
cd transaction-service
mvn spring-boot:run &
TRANSACTION_PID=$!
cd ..

echo "Starting Saga Orchestrator..."
cd saga-orchestrator
mvn spring-boot:run &
SAGA_PID=$!
cd ..

echo
echo "Waiting for services to start..."
sleep 30

echo "Starting API Gateway..."
cd api-gateway
mvn spring-boot:run &
GATEWAY_PID=$!
cd ..

echo
echo "All services are starting up!"
echo "Check the following URLs:"
echo "- Eureka Dashboard: http://localhost:8761"
echo "- API Gateway: http://localhost:8080"
echo "- Accounts: http://localhost:8080/api/accounts"
echo "- Transfers: http://localhost:8080/api/transfers"
echo

# Function to cleanup processes
cleanup() {
    echo "Stopping all services..."
    kill $EUREKA_PID $ACCOUNT_PID $TRANSACTION_PID $SAGA_PID $GATEWAY_PID 2>/dev/null
    exit 0
}

trap cleanup SIGINT SIGTERM

wait