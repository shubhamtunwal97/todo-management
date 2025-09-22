# TODO Management System

A full-stack TODO management application built with Spring Boot backend and Angular frontend, featuring Kafka integration for event-driven architecture.

## 🏗️ Architecture Overview

```
┌─────────────────┐    HTTP/REST    ┌─────────────────┐    Kafka Events    ┌─────────────────┐
│                 │  ──────────────▶ │                 │  ──────────────▶   │                 │
│  Angular        │                 │  Spring Boot    │                    │  Apache Kafka   │
│  Frontend       │ ◀────────────── │  Backend        │ ◀──────────────    │  Message Broker │
│  (Port 4200)    │                 │  (Port 8080)    │                    │  (Port 9092)    │
└─────────────────┘                 └─────────────────┘                    └─────────────────┘
```

## 🚀 Quick Start

### Prerequisites

- **Java 17+** - for Spring Boot backend
- **Node.js 16+** - for Angular frontend
- **Maven 3.6+** - for backend dependency management
- **npm** - for frontend dependency management
- **Docker & Docker Compose** - for Kafka setup (optional)

### 1. Start Kafka Infrastructure (Optional)

If you want to test Kafka integration:

```bash
# Start Kafka, Zookeeper, and Kafka UI
./start-kafka.sh

# Or manually with Docker Compose
docker-compose up -d
```

**Kafka Services:**
- Kafka Broker: `localhost:9092`
- Zookeeper: `localhost:2181`
- Kafka UI: `http://localhost:8090`

### 2. Build and Run the Application

**Option A: Automated Script (Recommended)**

```bash
# Unix/Linux/macOS
./build.sh

# Windows PowerShell
./build.ps1
```

**Option B: Manual Setup**

```bash
# 1. Build and start backend
cd backend
mvn clean package
java -jar target/todo-management-backend-1.0.0.jar

# 2. Build and start frontend (in new terminal)
cd frontend
npm install
npm start
```

### 3. Access the Application

- **Frontend**: http://localhost:4200
- **Backend API**: http://localhost:8080/api/todos
- **Kafka UI**: http://localhost:8090 (if running)

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/todos
```

### Endpoints

#### GET `/api/todos`
Retrieve all TODO items.

**Response:**
```json
[
  {
    "id": "1",
    "description": "Complete project documentation",
    "completionDate": "25.12.2023"
  }
]
```

#### POST `/api/todos`
Create a new TODO item.

**Request Body:**
```json
{
  "description": "New task description",
  "completionDate": "31.12.2023"
}
```

**Response:**
```json
{
  "id": "2",
  "description": "New task description",
  "completionDate": "31.12.2023"
}
```

#### DELETE `/api/todos/{id}`
Delete a specific TODO item.

**Response:** `204 No Content`

### HTTP Status Codes

- `200 OK` - Successful GET request
- `201 Created` - Successful POST request
- `204 No Content` - Successful DELETE request
- `400 Bad Request` - Invalid request data
- `404 Not Found` - TODO item not found
- `500 Internal Server Error` - Server error

## 🏗️ Project Structure

```
todo-management/
├── backend/                    # Spring Boot application
│   ├── src/main/java/
│   │   └── com/todo/management/
│   │       ├── TodoManagementApplication.java
│   │       ├── config/         # Configuration classes
│   │       ├── controller/     # REST controllers
│   │       ├── model/          # Data models
│   │       ├── repository/     # Data repositories
│   │       ├── service/        # Business logic
│   │       └── kafka/          # Kafka producers/consumers
│   ├── src/test/java/         # Unit tests
│   └── pom.xml                # Maven configuration
├── frontend/                  # Angular application
│   ├── src/app/
│   │   ├── components/        # Angular components
│   │   ├── models/           # TypeScript interfaces
│   │   └── services/         # HTTP services
│   ├── package.json          # npm configuration
│   └── angular.json          # Angular CLI configuration
├── docker-compose.yml        # Kafka infrastructure
├── build.sh                  # Unix build script
├── build.ps1                 # Windows build script
├── start-kafka.sh           # Kafka startup script
└── README.md                # This file
```

## 🔧 Technology Stack

### Backend
- **Framework:** Spring Boot 3.1.5
- **API:** JAX-RS for REST endpoints
- **Storage:** In-memory (ConcurrentHashMap)
- **Messaging:** Apache Kafka with Spring Kafka
- **Testing:** JUnit 5, Mockito
- **Build:** Maven

### Frontend
- **Framework:** Angular 16
- **Styling:** Bootstrap 5, SCSS
- **HTTP Client:** Angular HttpClient
- **Testing:** Jasmine, Karma
- **Build:** Angular CLI

### Infrastructure
- **Message Broker:** Apache Kafka
- **Container:** Docker & Docker Compose
- **UI:** Kafka UI for monitoring

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

**Test Coverage:**
- Model validation tests
- Repository CRUD operations
- Service business logic
- REST controller endpoints
- Kafka producer functionality

### Frontend Tests
```bash
cd frontend
npm test                    # Interactive mode
npm run test:headless      # CI mode
```

**Test Coverage:**
- Component logic
- Service HTTP calls
- User interaction simulation
- Error handling

## 🎯 Features

### Core Functionality
- ✅ Create TODO items with description and completion date
- ✅ View all TODO items in a responsive list
- ✅ Delete TODO items with confirmation
- ✅ Date formatting (DD.MM.YYYY)
- ✅ Real-time error handling

### UI/UX Features
- ✅ Responsive design for mobile and desktop
- ✅ Bootstrap-based modern UI
- ✅ Loading states and error messages
- ✅ Color-coded due dates (overdue, today, future)
- ✅ Form validation

### Technical Features
- ✅ RESTful API with proper HTTP status codes
- ✅ CORS configuration for frontend integration
- ✅ Comprehensive error handling
- ✅ Kafka event publishing for TODO operations
- ✅ In-memory storage with thread safety
- ✅ Extensive unit test coverage

## 🔄 Kafka Integration

### Event Types

The application publishes the following Kafka events:

1. **TODO Created Event** (topic: `todo-events`)
```json
{
  "id": "1",
  "description": "Task description",
  "completionDate": "25.12.2023",
  "eventType": "TODO_CREATED",
  "timestamp": 1703347200000
}
```

2. **TODO Deleted Event** (topic: `todo-events`)
```json
{
  "id": "1",
  "eventType": "TODO_DELETED",
  "timestamp": 1703347200000
}
```

### Consumer Integration

The application can also consume TODO creation events from Kafka:

- **Topic:** `todo-creation`
- **Consumer Group:** `todo-management-group`

Send a message to create a TODO via Kafka:
```json
{
  "description": "Task from Kafka",
  "completionDate": "31.12.2023"
}
```

## 🚀 Deployment

### Production Build

The build scripts automatically create production-ready builds:

**Backend:**
- Runs all tests
- Creates executable JAR file
- Optimizes for production

**Frontend:**
- Runs all tests
- Creates minified, optimized bundle
- Enables production optimizations

### Environment Configuration

**Backend Configuration** (`application.yml`):
```yaml
server:
  port: 8080

spring:
  kafka:
    bootstrap-servers: localhost:9092
```

**Frontend Configuration:**
- API base URL: `http://localhost:8080/api/todos`
- Build output: `dist/` directory

## 🔧 Development

### Adding New Features

1. **Backend Changes:**
   - Add new endpoints in `controller/`
   - Implement business logic in `service/`
   - Update models in `model/`
   - Write tests in `src/test/java/`

2. **Frontend Changes:**
   - Add components in `components/`
   - Update services in `services/`
   - Add models in `models/`
   - Write tests in `*.spec.ts` files

### Code Quality

- Backend follows Spring Boot best practices
- Frontend follows Angular style guide
- Comprehensive test coverage (>80%)
- ESLint and TSLint for code quality
- Proper error handling and logging

## 📊 Monitoring

### Application Logs

**Backend:** Check `backend/backend.log`
**Frontend:** Check `frontend/frontend.log`

### Kafka Monitoring

Access Kafka UI at `http://localhost:8090` to monitor:
- Topic messages
- Consumer lag
- Broker health
- Message throughput

## 🛠️ Troubleshooting

### Common Issues

**Port Already in Use:**
```bash
# Check what's using the port
lsof -i :8080
lsof -i :4200

# Kill the process
kill -9 <PID>
```

**Kafka Connection Issues:**
```bash
# Restart Kafka infrastructure
docker-compose down
docker-compose up -d

# Check Kafka logs
docker logs todo-kafka
```

**Build Failures:**
```bash
# Clean and rebuild backend
cd backend
mvn clean install

# Clean and rebuild frontend
cd frontend
rm -rf node_modules
npm install
```

## 📝 License

This project is created for demonstration purposes and follows best practices for enterprise-grade applications.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Run the test suite
6. Create a pull request

---

**Built with ❤️ using Spring Boot and Angular**