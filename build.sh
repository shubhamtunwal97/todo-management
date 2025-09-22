#!/bin/bash

# TODO Management System - Build and Deployment Script
# This script builds both backend and frontend and starts the services

set -e  # Exit on any error

echo "============================================"
echo "TODO Management System - Build & Deploy"
echo "============================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
BACKEND_PORT=8080
FRONTEND_PORT=4200
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

# Function to print colored output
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

# Function to check if a command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if port is available
is_port_available() {
    ! lsof -i:$1 >/dev/null 2>&1
}

# Function to wait for service to be ready
wait_for_service() {
    local url=$1
    local service_name=$2
    local max_attempts=30
    local attempt=1

    print_status "Waiting for $service_name to be ready..."

    while [ $attempt -le $max_attempts ]; do
        if curl -s "$url" >/dev/null 2>&1; then
            print_success "$service_name is ready!"
            return 0
        fi

        if [ $attempt -eq $max_attempts ]; then
            print_error "$service_name failed to start within $max_attempts attempts"
            return 1
        fi

        echo -n "."
        sleep 2
        ((attempt++))
    done
}

# Function to cleanup background processes on exit
cleanup() {
    print_warning "Cleaning up processes..."
    if [ ! -z "$BACKEND_PID" ]; then
        kill $BACKEND_PID 2>/dev/null || true
        print_status "Backend process stopped"
    fi
    if [ ! -z "$FRONTEND_PID" ]; then
        kill $FRONTEND_PID 2>/dev/null || true
        print_status "Frontend process stopped"
    fi
    exit
}

# Set up cleanup trap
trap cleanup SIGINT SIGTERM

# Pre-flight checks
print_status "Performing pre-flight checks..."

# Check required tools
if ! command_exists java; then
    print_error "Java is not installed. Please install Java 17 or higher."
    exit 1
fi

if ! command_exists mvn; then
    print_error "Maven is not installed. Please install Maven."
    exit 1
fi

if ! command_exists node; then
    print_error "Node.js is not installed. Please install Node.js 16 or higher."
    exit 1
fi

if ! command_exists npm; then
    print_error "npm is not installed. Please install npm."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    print_error "Java 17 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

# Check if ports are available
if ! is_port_available $BACKEND_PORT; then
    print_error "Port $BACKEND_PORT is already in use. Please stop the service using this port."
    exit 1
fi

if ! is_port_available $FRONTEND_PORT; then
    print_error "Port $FRONTEND_PORT is already in use. Please stop the service using this port."
    exit 1
fi

print_success "Pre-flight checks passed!"

# Build Backend
print_status "Building Spring Boot backend..."
cd "$BACKEND_DIR"

if [ ! -f "pom.xml" ]; then
    print_error "Backend pom.xml not found!"
    exit 1
fi

# Clean and compile
print_status "Cleaning previous builds..."
mvn clean > /dev/null 2>&1

print_status "Compiling backend..."
mvn compile -q

print_status "Running backend tests..."
mvn test -q

print_status "Building backend JAR..."
mvn package -DskipTests -q

if [ ! -f "target/"*.jar ]; then
    print_error "Backend build failed - JAR file not found!"
    exit 1
fi

print_success "Backend build completed successfully!"

# Build Frontend
print_status "Building Angular frontend..."
cd "$FRONTEND_DIR"

if [ ! -f "package.json" ]; then
    print_error "Frontend package.json not found!"
    exit 1
fi

print_status "Installing frontend dependencies..."
npm install --silent

print_status "Running frontend tests..."
npm run test:headless --silent || print_warning "Some frontend tests failed, but continuing with build..."

print_status "Building frontend for production..."
npm run build:prod --silent

if [ ! -d "dist" ]; then
    print_error "Frontend build failed - dist directory not found!"
    exit 1
fi

print_success "Frontend build completed successfully!"

# Start Backend Service
print_status "Starting backend service on port $BACKEND_PORT..."
cd "$BACKEND_DIR"

# Find the JAR file
JAR_FILE=$(find target -name "*.jar" -type f | head -n 1)
if [ -z "$JAR_FILE" ]; then
    print_error "Backend JAR file not found!"
    exit 1
fi

# Start backend in background
java -jar "$JAR_FILE" --server.port=$BACKEND_PORT > backend.log 2>&1 &
BACKEND_PID=$!

print_status "Backend started with PID: $BACKEND_PID"

# Wait for backend to be ready
if ! wait_for_service "http://localhost:$BACKEND_PORT/api/todos" "Backend API"; then
    print_error "Backend failed to start properly. Check backend.log for details."
    exit 1
fi

# Start Frontend Service
print_status "Starting frontend service on port $FRONTEND_PORT..."
cd "$FRONTEND_DIR"

# Start frontend in background
npm start -- --port=$FRONTEND_PORT --host=0.0.0.0 > frontend.log 2>&1 &
FRONTEND_PID=$!

print_status "Frontend started with PID: $FRONTEND_PID"

# Wait for frontend to be ready
if ! wait_for_service "http://localhost:$FRONTEND_PORT" "Frontend"; then
    print_error "Frontend failed to start properly. Check frontend.log for details."
    exit 1
fi

# Success message
echo ""
print_success "============================================"
print_success "TODO Management System is now running!"
print_success "============================================"
echo ""
print_status "Backend API: http://localhost:$BACKEND_PORT"
print_status "API Endpoints: http://localhost:$BACKEND_PORT/api/todos"
print_status "Frontend App: http://localhost:$FRONTEND_PORT"
echo ""
print_status "Logs:"
print_status "  Backend: $BACKEND_DIR/backend.log"
print_status "  Frontend: $FRONTEND_DIR/frontend.log"
echo ""
print_warning "Press Ctrl+C to stop all services"

# Keep script running and show logs
echo ""
print_status "Monitoring services... (Ctrl+C to stop)"

# Monitor both services
while true; do
    # Check if backend is still running
    if ! kill -0 $BACKEND_PID 2>/dev/null; then
        print_error "Backend service stopped unexpectedly!"
        break
    fi

    # Check if frontend is still running
    if ! kill -0 $FRONTEND_PID 2>/dev/null; then
        print_error "Frontend service stopped unexpectedly!"
        break
    fi

    sleep 5
done

# If we reach here, one of the services stopped
cleanup