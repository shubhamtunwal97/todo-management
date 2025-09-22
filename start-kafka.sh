#!/bin/bash

# Kafka Startup Script for TODO Management System

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is running
if ! docker info >/dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose >/dev/null 2>&1 && ! docker compose version >/dev/null 2>&1; then
    print_error "Docker Compose is not available. Please install Docker Compose."
    exit 1
fi

# Determine docker compose command
DOCKER_COMPOSE_CMD="docker-compose"
if docker compose version >/dev/null 2>&1; then
    DOCKER_COMPOSE_CMD="docker compose"
fi

print_status "Starting Kafka infrastructure for TODO Management System..."

# Stop existing containers if running
print_status "Stopping any existing containers..."
$DOCKER_COMPOSE_CMD down 2>/dev/null || true

# Start Kafka infrastructure
print_status "Starting Zookeeper and Kafka..."
$DOCKER_COMPOSE_CMD up -d zookeeper kafka

# Wait for Kafka to be ready
print_status "Waiting for Kafka to be ready..."
sleep 30

# Check Kafka health
print_status "Checking Kafka health..."
for i in {1..10}; do
    if docker exec todo-kafka kafka-broker-api-versions --bootstrap-server localhost:9092 >/dev/null 2>&1; then
        print_success "Kafka is healthy!"
        break
    fi

    if [ $i -eq 10 ]; then
        print_error "Kafka failed to start properly"
        $DOCKER_COMPOSE_CMD logs kafka
        exit 1
    fi

    print_status "Attempt $i/10: Kafka not ready yet, waiting 5 seconds..."
    sleep 5
done

# Create topics
print_status "Creating Kafka topics..."
$DOCKER_COMPOSE_CMD up --no-deps kafka-init

# Start Kafka UI
print_status "Starting Kafka UI..."
$DOCKER_COMPOSE_CMD up -d kafka-ui

# Wait a bit for UI to start
sleep 10

print_success "Kafka infrastructure started successfully!"

echo ""
print_success "=========================================="
print_success "Kafka Infrastructure is Ready!"
print_success "=========================================="
echo ""
print_status "Kafka Broker: localhost:9092"
print_status "Zookeeper: localhost:2181"
print_status "Kafka UI: http://localhost:8090"
echo ""
print_status "Available Topics:"
docker exec todo-kafka kafka-topics --list --bootstrap-server localhost:9092

echo ""
print_warning "To stop Kafka infrastructure, run:"
print_warning "  $DOCKER_COMPOSE_CMD down"
echo ""
print_warning "To stop and remove all data, run:"
print_warning "  $DOCKER_COMPOSE_CMD down -v"