# Multi-Tenant Inventory Management System (Multi-TIM)

A SaaS-ready RESTful API for multi-tenant inventory management built with **Spring Boot 3**, **PostgreSQL**, and **Hibernate/JPA**.

## Features

- **Multi-Tenancy**: Multiple companies use one database but never see each other's data
- **Role-Based Access Control (RBAC)**: Admin vs. Viewer permissions using Spring Security
- **Audit Logging**: Automatically record who changed stock levels and when
- **JWT Authentication**: Secure token-based authentication
- **API Documentation**: Full Swagger/OpenAPI integration

## Tech Stack

- **Java 21**
- **Spring Boot 3.2**
- **PostgreSQL**
- **Hibernate/JPA**
- **Spring Security 6**
- **JWT (io.jsonwebtoken)**
- **SpringDoc OpenAPI**
- **Lombok**
- **Maven**

## Getting Started

### Prerequisites

- Java 21 or higher
- PostgreSQL 14 or higher
- Maven 3.8+

### Database Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE multitim_db;
```

2. Update database credentials in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/multitim_db
    username: postgres
    password: postgres
```

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Or create a JAR and run it
mvn clean package
java -jar target/multi-tim-1.0.0.jar
```

The application will start on `http://localhost:8080`

## API Documentation

Once the application is running, access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

Or the OpenAPI JSON spec at:
```
http://localhost:8080/api-docs
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login and get JWT tokens |
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/refresh` | Refresh access token |

### Products
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/products` | Get all products | Required |
| GET | `/api/products/{id}` | Get product by ID | Required |
| GET | `/api/products/search?name=` | Search products | Required |
| POST | `/api/products` | Create product | Admin |
| PUT | `/api/products/{id}` | Update product | Admin |
| DELETE | `/api/products/{id}` | Delete product | Admin |

### Warehouses
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/warehouses` | Get all warehouses | Required |
| GET | `/api/warehouses/{id}` | Get warehouse by ID | Required |
| GET | `/api/warehouses/search?name=` | Search warehouses | Required |
| POST | `/api/warehouses` | Create warehouse | Admin |
| PUT | `/api/warehouses/{id}` | Update warehouse | Admin |
| DELETE | `/api/warehouses/{id}` | Delete warehouse | Admin |

### Stock Management
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/stock` | Get all stock levels | Required |
| GET | `/api/stock/low-stock` | Get low stock items | Required |
| GET | `/api/stock/{productId}/{warehouseId}` | Get stock level | Required |
| PUT | `/api/stock/{productId}/{warehouseId}` | Update stock quantity | Admin |
| POST | `/api/stock/{productId}/{warehouseId}/adjust` | Adjust stock | Admin |
| GET | `/api/stock/audit/{stockLevelId}` | Get audit history | Required |
| GET | `/api/stock/audit` | Get tenant audit history | Required |

## Multi-Tenancy

The system uses a **header-based tenant identification** approach:

1. Include the `X-Tenant-ID` header in all requests
2. The tenant ID is automatically extracted and used to filter data
3. Users can only access data belonging to their tenant

Example request:
```bash
curl -X GET http://localhost:8080/api/products \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-ID: tenant-123"
```

## Role-Based Access Control

### ADMIN Role
- Full access to all endpoints
- Can create, update, and delete resources
- Can manage stock levels

### VIEWER Role
- Read-only access to resources
- Cannot modify data
- Can view audit logs

## Sample Requests

### Register a New User
```json
POST /api/auth/register
{
  "username": "admin",
  "email": "admin@example.com",
  "password": "password123",
  "tenantCode": "acme-corp",
  "role": "ADMIN"
}
```

### Login
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "password123",
  "tenantCode": "acme-corp"
}
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000,
  "user": {
    "id": "uuid",
    "username": "admin",
    "email": "admin@example.com",
    "role": "ADMIN",
    "tenantId": "uuid",
    "tenantName": "Acme Corp"
  }
}
```

### Create a Product
```json
POST /api/products
Authorization: Bearer YOUR_JWT_TOKEN
X-Tenant-ID: acme-corp

{
  "name": "Widget A",
  "description": "High-quality widget",
  "sku": "WGT-001",
  "price": 29.99,
  "unit": "EACH"
}
```

### Adjust Stock
```json
POST /api/stock/{productId}/{warehouseId}/adjust
Authorization: Bearer YOUR_JWT_TOKEN
X-Tenant-ID: acme-corp

{
  "adjustment": 100,
  "changeType": "RECEIPT",
  "reason": "Received shipment #12345"
}
```

## Project Structure

```
Multi-TIMs/
├── src/main/java/com/multitim/
│   ├── config/           # Configuration classes
│   ├── controller/       # REST controllers
│   ├── dto/              # Data Transfer Objects
│   ├── entity/           # JPA entities
│   ├── repository/       # Spring Data repositories
│   ├── security/         # Security configuration
│   └── service/          # Business logic services
├── src/main/resources/
│   └── application.yml   # Application configuration
└── pom.xml               # Maven dependencies
```

## Security

- Passwords are hashed using BCrypt
- JWT tokens expire after 24 hours
- Refresh tokens expire after 7 days
- All endpoints require authentication (except `/api/auth/**`)
- Admin-only endpoints are protected with `@PreAuthorize("hasRole('ADMIN')")`

## Audit Logging

All stock changes are automatically logged in the `stock_audit_log` table:
- Previous quantity
- New quantity
- Change amount
- Change type (ADJUSTMENT, SALE, RECEIPT, TRANSFER)
- Reason
- User who made the change
- Timestamp

## License

Proprietary - All rights reserved

## Support

For support, email support@multitim.com
