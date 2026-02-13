# VisiSecure - Visitor & Staff Management System

A comprehensive **multi-tenant** Spring Boot API for secure visitor and staff management with AI-powered face recognition integration.

## Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Features](#features)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Security](#security)
- [Multi-Tenancy](#multi-tenancy)
- [Configuration](#configuration)
- [Development](#development)
- [Deployment](#deployment)

## Overview

VisiSecure is a sophisticated security management system designed for estates, buildings, and facilities. It provides real-time face recognition, visitor pre-registration, staff management, and comprehensive event logging.

### Key Capabilities
- **Multi-tenant architecture** - Supports multiple estates with complete data isolation
- **Role-based access control** - SUPER_ADMIN, ESTATE_ADMIN, and STAFF roles
- **JWT-based authentication** - Secure token-based authentication with tenant context
- **Real-time event logging** - Tracks all recognition events with snapshots
- **Face enrollment** - Secure multi-angle capture with liveness detection
- **Visitor pre-registration** - Host-initiated visitor registration with face enrollment links

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    VisiSecure API                           │
│                  (Spring Boot 3.2.1)                        │
├─────────────────────────────────────────────────────────────┤
│  Auth Layer        │  Business Layer      │  Data Layer    │
│  - JWT Auth        │  - Tenant Service    │  - PostgreSQL  │
│  - Role Security   │  - User Service      │  - JPA/Hiber   │
│  - Tenant Context  │  - Visitor Service   │  - UUID IDs    │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                    AI Recognition Service                   │
│         (RTSP Camera → Face Detection → Vector DB)         │
└─────────────────────────────────────────────────────────────┘
```

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Security**: Spring Security with JWT
- **Database**: PostgreSQL 14+
- **ORM**: Hibernate/JPA
- **Migrations**: Flyway (optional)
- **Build Tool**: Maven

### Security
- **Authentication**: JWT (JSON Web Tokens)
- **Password Hashing**: BCrypt
- **Authorization**: Role-based access control (RBAC)
- **Token Claims**: user_id, tenant_id, role, email

### Database
- **Primary DB**: PostgreSQL
- **ID Strategy**: UUID v4
- **Extensions**: uuid-ossp
- **Features**: JSONB support, indexes, triggers

## Features

### 1. Tenant Management
- Create and manage multiple estates/tenants
- Tenant isolation through database-level separation
- Subdomain-based tenant identification

### 2. Person Management

#### Staff Registration
- Admin registers staff with full details
- Face enrollment required for access
- Role assignment (STAFF, ESTATE_ADMIN)

#### Visitor Pre-registration
- Host registers visitor with visit details
- Automatic enrollment link generation
- Validity period configuration

### 3. Face Enrollment
- Multi-angle image capture (3-7 images)
- Liveness detection integration
- AI embedding generation
- Secure encrypted storage reference

### 4. Real-Time Recognition
- Camera integration via RTSP streams
- Face detection and embedding generation
- Vector database search (FAISS/Milvus)
- Event logging with snapshots

### 5. Event Logging & Alerts
- Comprehensive detection logging
- Snapshot storage (local/S3)
- Alert generation for unknown/watchlist persons
- Audit trail for all actions

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+
- Git

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd VisiSecure
```

2. **Create PostgreSQL database**
```sql
CREATE DATABASE visiSecureDB;
```

3. **Configure database credentials**
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/visiSecureDB
spring.datasource.username=postgres
spring.datasource.password=your_password
```

4. **Build the application**
```bash
./mvnw clean install
```

5. **Run the application**
```bash
./mvnw spring-boot:run
```

The application will:
- Start on port 8080
- Automatically create database tables (ddl-auto=update)
- Insert default SUPER_ADMIN user on first run

### Default Credentials
```
Email: admin@visisecure.com
Password: admin123
Role: SUPER_ADMIN
```

## API Documentation

### Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@visisecure.com",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "fullName": "System Administrator",
  "email": "admin@visisecure.com",
  "role": "SUPER_ADMIN",
  "tenantId": null,
  "tenantName": null
}
```

#### Register User (Admin only)
```http
POST /api/auth/register
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "phone": "+1234567890",
  "tenantId": "6ba7b810-9dad-11d1-80b4-00c04fd430c8"
}
```

### Tenant Management (SUPER_ADMIN only)

#### Create Tenant
```http
POST /api/tenants
Authorization: Bearer <super-admin-token>
Content-Type: application/json

{
  "name": "Sunset Estate",
  "subdomain": "sunset-estate",
  "address": "123 Main St, City",
  "contactEmail": "admin@sunset.com",
  "contactPhone": "+1234567890"
}
```

#### Get All Tenants
```http
GET /api/tenants
Authorization: Bearer <super-admin-token>
```

#### Get Tenant by ID
```http
GET /api/tenants/{id}
Authorization: Bearer <super-admin-token>
```

#### Update Tenant
```http
PUT /api/tenants/{id}
Authorization: Bearer <super-admin-token>
Content-Type: application/json

{
  "name": "Updated Estate Name",
  "address": "456 New St, City"
}
```

#### Update Tenant Status
```http
PATCH /api/tenants/{id}/status?status=ACTIVE
Authorization: Bearer <super-admin-token>
```

### Staff Management (SUPER_ADMIN, ESTATE_ADMIN)

#### Create Staff Member
```http
POST /api/staff
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "Jane Smith",
  "email": "jane.smith@company.com",
  "password": "password123",
  "phone": "+1234567890",
  "employeeId": "EMP001",
  "department": "Security",
  "position": "Security Officer",
  "hireDate": "2024-01-15"
}
```

**Response:**
```json
{
  "responseCode": "01",
  "responseDesc": "Created successfully",
  "data": {
    "staffId": "550e8400-e29b-41d4-a716-446655440001",
    "userId": "550e8400-e29b-41d4-a716-446655440002",
    "fullName": "Jane Smith",
    "email": "jane.smith@company.com",
    "phone": "+1234567890",
    "role": "STAFF",
    "employeeId": "EMP001",
    "department": "Security",
    "position": "Security Officer",
    "hireDate": "2024-01-15",
    "faceEnrollmentStatus": "PENDING",
    "status": "ACTIVE"
  }
}
```

#### Get All Staff
```http
GET /api/staff
Authorization: Bearer <token>
```

#### Get Staff by ID
```http
GET /api/staff/{id}
Authorization: Bearer <token>
```

#### Update Staff
```http
PUT /api/staff/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "Jane Smith Updated",
  "department": "Operations",
  "position": "Senior Security Officer"
}
```

#### Delete Staff
```http
DELETE /api/staff/{id}
Authorization: Bearer <token>
```

#### Get Staff by Enrollment Status
```http
GET /api/staff/enrollment-status/PENDING
Authorization: Bearer <token>
```

### Visitor Management (All Authenticated Users)

#### Register Visitor
```http
POST /api/visitors
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "Visitor Name",
  "email": "visitor@example.com",
  "phone": "+1234567890",
  "hostId": "550e8400-e29b-41d4-a716-446655440000",
  "visitDate": "2024-02-15",
  "validUntil": "2024-02-15T18:00:00",
  "purpose": "Business Meeting"
}
```

**Response:**
```json
{
  "responseCode": "01",
  "responseDesc": "Created successfully",
  "data": {
    "visitorId": "550e8400-e29b-41d4-a716-446655440003",
    "fullName": "Visitor Name",
    "email": "visitor@example.com",
    "phone": "+1234567890",
    "hostId": "550e8400-e29b-41d4-a716-446655440000",
    "hostName": "Host Name",
    "visitDate": "2024-02-15",
    "validUntil": "2024-02-15T18:00:00",
    "purpose": "Business Meeting",
    "faceEnrollmentStatus": "PENDING",
    "status": "PENDING",
    "enrollmentLink": null,
    "enrollmentLinkExpiresAt": null
  }
}
```

#### Get All Visitors
```http
GET /api/visitors
Authorization: Bearer <token>
```

#### Get Visitors by Status
```http
GET /api/visitors/status/PENDING
Authorization: Bearer <token>
```

**Statuses:** `PENDING`, `APPROVED`, `REJECTED`, `CHECKED_IN`, `CHECKED_OUT`, `EXPIRED`

#### Get Visitors by Date
```http
GET /api/visitors/date/2024-02-15
Authorization: Bearer <token>
```

#### Check-in Visitor
```http
POST /api/visitors/{id}/check-in
Authorization: Bearer <token>
```

#### Check-out Visitor
```http
POST /api/visitors/{id}/check-out
Authorization: Bearer <token>
```

#### Generate Enrollment Link
```http
POST /api/visitors/{id}/enrollment-link
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": {
    "visitorId": "550e8400-e29b-41d4-a716-446655440003",
    "fullName": "Visitor Name",
    "enrollmentLink": "/enroll/a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "linkExpiresAt": "2024-02-22T10:30:00",
    "message": "Enrollment link generated successfully"
  }
}
```

### Camera Management (SUPER_ADMIN, ESTATE_ADMIN)

#### Add Camera
```http
POST /api/cameras
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Main Entrance Camera",
  "rtspUrl": "rtsp://192.168.1.100:554/stream1",
  "location": "Main Building - Entrance",
  "coordinates": "40.7128,-74.0060"
}
```

#### Get All Cameras
```http
GET /api/cameras
Authorization: Bearer <token>
```

#### Get Cameras by Status
```http
GET /api/cameras/status/ACTIVE
Authorization: Bearer <token>
```

**Statuses:** `ACTIVE`, `INACTIVE`, `OFFLINE`, `ERROR`

#### Update Camera Health Status
```http
POST /api/cameras/{id}/health-check?status=ONLINE
Authorization: Bearer <token>
```

### Event Logging (All Authenticated Users)

#### Create Event Log (AI Service Integration)
```http
POST /api/events
Authorization: Bearer <token>
Content-Type: application/json

{
  "cameraId": "550e8400-e29b-41d4-a716-446655440004",
  "personId": "550e8400-e29b-41d4-a716-446655440001",
  "personType": "STAFF",
  "snapshotPath": "/snapshots/2024/02/15/image001.jpg",
  "snapshotUrl": "https://s3.amazonaws.com/bucket/snapshots/image001.jpg",
  "status": "RECOGNIZED",
  "confidenceScore": 95.50,
  "eventTime": "2024-02-15T10:30:00"
}
```

**Response:**
```json
{
  "responseCode": "01",
  "responseDesc": "Created successfully",
  "data": {
    "eventId": "550e8400-e29b-41d4-a716-446655440005",
    "cameraId": "550e8400-e29b-41d4-a716-446655440004",
    "cameraName": "Main Entrance Camera",
    "personId": "550e8400-e29b-41d4-a716-446655440001",
    "personType": "STAFF",
    "personName": "Jane Smith",
    "snapshotPath": "/snapshots/2024/02/15/image001.jpg",
    "snapshotUrl": "https://s3.amazonaws.com/bucket/snapshots/image001.jpg",
    "status": "RECOGNIZED",
    "confidenceScore": 95.50,
    "eventTime": "2024-02-15T10:30:00",
    "createdAt": "2024-02-15T10:30:05"
  }
}
```

#### Get All Events (Paginated)
```http
GET /api/events?page=0&size=20&sort=eventTime,desc
Authorization: Bearer <token>
```

#### Get Unknown Persons
```http
GET /api/events/unknown-persons
Authorization: Bearer <token>
```

#### Get Event Statistics
```http
GET /api/events/statistics
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": {
    "totalEvents": 1500,
    "recognizedCount": 1200,
    "unknownCount": 250,
    "watchlistCount": 50,
    "staffRecognized": 800,
    "visitorRecognized": 400
  }
}
```

### Alert Management (All Authenticated Users)

Alerts are **automatically created** when:
- Unknown person is detected
- Watchlist match is found
- Camera goes offline

#### Create Alert Manually (Admin Only)
```http
POST /api/alerts
Authorization: Bearer <token>
Content-Type: application/json

{
  "eventLogId": "550e8400-e29b-41d4-a716-446655440005",
  "alertType": "SUSPICIOUS_ACTIVITY",
  "severity": "HIGH",
  "message": "Suspicious behavior detected at main entrance"
}
```

**Alert Types:**
- `UNKNOWN_PERSON` - Unknown face detected
- `WATCHLIST_MATCH` - Watchlist person detected
- `SUSPICIOUS_ACTIVITY` - Suspicious behavior detected
- `CAMERA_OFFLINE` - Camera disconnected
- `CAMERA_ERROR` - Camera malfunction
- `FACE_ENROLLMENT_FAILED` - Face enrollment error
- `SYSTEM_ERROR` - System error

**Severities:** `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`

#### Get All Alerts (Paginated)
```http
GET /api/alerts?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <token>
```

#### Get Open Alerts
```http
GET /api/alerts/open
Authorization: Bearer <token>
```

#### Get Alerts by Status
```http
GET /api/alerts/status/OPEN
Authorization: Bearer <token>
```

**Statuses:** `OPEN`, `ACKNOWLEDGED`, `RESOLVED`

#### Get Alerts by Severity
```http
GET /api/alerts/severity/CRITICAL
Authorization: Bearer <token>
```

#### Acknowledge Alert
```http
POST /api/alerts/{id}/acknowledge
Authorization: Bearer <token>
Content-Type: application/json

{
  "notes": "Alert acknowledged. Security team notified."
}
```

#### Resolve Alert
```http
POST /api/alerts/{id}/resolve
Authorization: Bearer <token>
Content-Type: application/json

{
  "resolution": "Person identified and verified. All clear."
}
```

#### Get Alert Statistics
```http
GET /api/alerts/statistics
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": {
    "totalAlerts": 250,
    "openAlerts": 15,
    "acknowledgedAlerts": 30,
    "resolvedAlerts": 205,
    "criticalAlerts": 5,
    "highAlerts": 20,
    "mediumAlerts": 100,
    "lowAlerts": 125
  }
}
```

### Watchlist Management (SUPER_ADMIN, ESTATE_ADMIN)

Watchlist contains persons of interest who should trigger alerts when detected.

#### Add Person to Watchlist
```http
POST /api/watchlist
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "John Doe",
  "reason": "Banned from premises - security threat",
  "riskLevel": "HIGH",
  "faceEmbeddingId": "face-embedding-uuid-from-vector-db"
}
```

**Risk Levels:**
- `LOW` - Minor concern
- `MEDIUM` - Moderate concern
- `HIGH` - Serious concern
- `CRITICAL` - Immediate threat

#### Get All Watchlist Entries
```http
GET /api/watchlist
Authorization: Bearer <token>
```

#### Get Active Watchlist Entries
```http
GET /api/watchlist/active
Authorization: Bearer <token>
```

#### Get Watchlist by Risk Level
```http
GET /api/watchlist/risk-level/CRITICAL
Authorization: Bearer <token>
```

#### Update Watchlist Entry
```http
PUT /api/watchlist/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "John Doe Updated",
  "reason": "Updated reason",
  "riskLevel": "CRITICAL",
  "isActive": true
}
```

#### Deactivate Watchlist Entry
```http
DELETE /api/watchlist/{id}
Authorization: Bearer <token>
```

#### Find by Face Embedding ID
```http
GET /api/watchlist/by-face-embedding/{faceEmbeddingId}
Authorization: Bearer <token>
```

#### Get Watchlist Statistics
```http
GET /api/watchlist/statistics
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": {
    "totalEntries": 50,
    "activeEntries": 45,
    "inactiveEntries": 5,
    "criticalRisk": 3,
    "highRisk": 10,
    "mediumRisk": 20,
    "lowRisk": 17
  }
}
```

### Admin Operations (SUPER_ADMIN only)

#### Audit Logs
Track all system activities for compliance and security auditing.

```http
# Get all audit logs (paginated)
GET /api/admin/audit-logs?page=0&size=20

# Get audit log by ID
GET /api/admin/audit-logs/{id}

# Get logs by user
GET /api/admin/audit-logs/user/{userId}

# Get logs by tenant
GET /api/admin/audit-logs/tenant/{tenantId}

# Get logs by entity
GET /api/admin/audit-logs/entity/STAFF/{entityId}

# Get logs by action
GET /api/admin/audit-logs/action/CREATE

# Get failed operations
GET /api/admin/audit-logs/success/false

# Get logs by date range
GET /api/admin/audit-logs/date-range?start=2024-02-01T00:00:00&end=2024-02-15T23:59:59
```

**Actions:** `CREATE`, `UPDATE`, `DELETE`, `LOGIN`, `LOGOUT`  
**Entity Types:** `USER`, `STAFF`, `VISITOR`, `CAMERA`, `TENANT`, `ALERT`, `WATCHLIST`

---

#### Exception Logs
View and manage system errors and exceptions.

```http
# Get all exceptions (paginated)
GET /api/admin/exceptions?page=0&size=20

# Get unhandled exceptions
GET /api/admin/exceptions/unhandled

# Count unhandled exceptions
GET /api/admin/exceptions/count/unhandled

# Get exception details
GET /api/admin/exceptions/{id}

# Mark exception as handled
PATCH /api/admin/exceptions/{id}/mark-handled

# Delete exception
DELETE /api/admin/exceptions/{id}
```

---

### Health Check
```http
GET /api/health
```

**Response:**
```json
{
  "status": "UP",
  "service": "VisiSecure API",
  "version": "1.0.0"
}
```

### Role-Based Access Matrix

| Endpoint | SUPER_ADMIN | ESTATE_ADMIN | STAFF |
|----------|-------------|--------------|-------|
| `/api/auth/login` | ✓ | ✓ | ✓ |
| `/api/auth/register` | ✓ | ✓ | ✗ |
| `/api/tenants/**` | ✓ | ✗ | ✗ |
| `/api/staff/**` | ✓ | ✓ | ✗ |
| `/api/visitors/**` | ✓ | ✓ | ✓ |
| `/api/cameras/**` | ✓ | ✓ | ✗ |
| `/api/events/**` | ✓ | ✓ | ✓ |
| `/api/alerts/**` (GET) | ✓ | ✓ | ✓ |
| `/api/alerts/**` (POST/PUT) | ✓ | ✓ | ✗ |
| `/api/watchlist/**` | ✓ | ✓ | ✗ |
| `/api/admin/**` | ✓ | ✗ | ✗ |

## Database Schema

### Core Tables

#### tenants
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| name | VARCHAR(100) | Tenant name |
| subdomain | VARCHAR(50) | Unique subdomain |
| address | VARCHAR(255) | Physical address |
| contact_email | VARCHAR(100) | Contact email |
| contact_phone | VARCHAR(20) | Contact phone |
| status | VARCHAR(20) | ACTIVE, INACTIVE, SUSPENDED |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update time |

#### users
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| full_name | VARCHAR(100) | User's full name |
| email | VARCHAR(100) | Email address |
| password | VARCHAR(255) | BCrypt hashed password |
| phone | VARCHAR(20) | Phone number |
| role | VARCHAR(20) | SUPER_ADMIN, ESTATE_ADMIN, STAFF |
| tenant_id | UUID | Foreign key to tenants |
| status | VARCHAR(20) | ACTIVE, INACTIVE, SUSPENDED |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update time |
| last_login_at | TIMESTAMP | Last login time |

#### staff
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| user_id | UUID | Reference to users table |
| employee_id | VARCHAR(50) | Employee ID |
| department | VARCHAR(100) | Department |
| position | VARCHAR(100) | Job position |
| hire_date | DATE | Hire date |
| face_enrollment_status | VARCHAR(20) | PENDING, COMPLETED |
| face_embedding_id | VARCHAR(100) | Vector DB reference |

#### visitors
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| full_name | VARCHAR(100) | Visitor name |
| email | VARCHAR(100) | Email |
| phone | VARCHAR(20) | Phone |
| tenant_id | UUID | Reference to tenant |
| host_id | UUID | Reference to host user |
| visit_date | DATE | Scheduled visit date |
| valid_until | TIMESTAMP | Validity expiration |
| purpose | VARCHAR(255) | Visit purpose |
| face_enrollment_status | VARCHAR(20) | PENDING, COMPLETED |
| status | VARCHAR(20) | PENDING, APPROVED, REJECTED |
| enrollment_link | VARCHAR(255) | Face enrollment URL |
| enrollment_link_expires_at | TIMESTAMP | Link expiration |

#### cameras
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| name | VARCHAR(100) | Camera name |
| tenant_id | UUID | Reference to tenant |
| rtsp_url | VARCHAR(255) | RTSP stream URL |
| location | VARCHAR(255) | Physical location |
| coordinates | VARCHAR(100) | GPS coordinates |
| status | VARCHAR(20) | ACTIVE, INACTIVE |
| last_seen_at | TIMESTAMP | Last health check |

#### event_logs
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| camera_id | UUID | Reference to camera |
| tenant_id | UUID | Reference to tenant |
| person_id | UUID | Recognized person ID |
| person_type | VARCHAR(20) | STAFF, VISITOR, UNKNOWN |
| snapshot_path | VARCHAR(500) | Local snapshot path |
| snapshot_url | VARCHAR(500) | Cloud snapshot URL |
| status | VARCHAR(20) | RECOGNIZED, UNKNOWN, WATCHLIST |
| confidence_score | DECIMAL(5,2) | AI confidence % |
| event_time | TIMESTAMP | Event timestamp |

#### alerts
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| tenant_id | UUID | Reference to tenant |
| event_log_id | UUID | Reference to event |
| alert_type | VARCHAR(50) | UNKNOWN_PERSON, WATCHLIST |
| severity | VARCHAR(20) | LOW, MEDIUM, HIGH, CRITICAL |
| message | TEXT | Alert description |
| status | VARCHAR(20) | OPEN, ACKNOWLEDGED, RESOLVED |
| acknowledged_by | UUID | User who acknowledged |
| acknowledged_at | TIMESTAMP | Acknowledgment time |
| resolved_by | UUID | User who resolved |
| resolved_at | TIMESTAMP | Resolution time |

#### watchlist
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| tenant_id | UUID | Reference to tenant |
| full_name | VARCHAR(100) | Person name |
| reason | TEXT | Watchlist reason |
| risk_level | VARCHAR(20) | LOW, MEDIUM, HIGH, CRITICAL |
| face_embedding_id | VARCHAR(100) | Vector DB reference |
| is_active | BOOLEAN | Active status |

#### audit_logs
| Column | Type | Description |
|--------|------|-------------|
| id | UUID | Primary key |
| tenant_id | UUID | Reference to tenant |
| user_id | UUID | User who performed action |
| action | VARCHAR(50) | CREATE, UPDATE, DELETE, etc. |
| entity_type | VARCHAR(50) | Type of entity modified |
| entity_id | UUID | ID of modified entity |
| old_values | JSONB | Previous values |
| new_values | JSONB | New values |
| ip_address | VARCHAR(45) | Client IP |
| user_agent | TEXT | Client user agent |

## Security

### JWT Token Structure
```json
{
  "sub": "550e8400-e29b-41d4-a716-446655440000",
  "tenantId": "6ba7b810-9dad-11d1-80b4-00c04fd430c8",
  "role": "SUPER_ADMIN",
  "email": "admin@visisecure.com",
  "fullName": "System Administrator",
  "iat": 1707657600,
  "exp": 1707744000
}
```

### Security Headers
The application uses Spring Security with the following configurations:
- CSRF disabled for stateless JWT authentication
- CORS configuration for frontend integration
- Stateless session management
- BCrypt password encoding (strength 10)

### Password Policy
- Minimum 6 characters
- Stored as BCrypt hash
- No plaintext password storage

## Multi-Tenancy

### Tenant Isolation Strategy
- **Database Level**: Foreign key relationships ensure data isolation
- **Application Level**: JWT tokens contain tenant_id for context
- **Query Level**: Repository methods filter by tenant_id

### Tenant Context Flow
1. User authenticates and receives JWT
2. JWT contains `tenant_id` claim
3. `TenantContextFilter` extracts tenant_id from JWT
4. `TenantContext` ThreadLocal stores current tenant
5. Service layer uses tenant context for data isolation

### Cross-Tenant Operations
- SUPER_ADMIN can operate across all tenants
- ESTATE_ADMIN limited to their assigned tenant
- STAFF limited to their tenant

## Configuration

### Application Properties

```properties
# Application
spring.application.name=VisiSecure
server.port=8080

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/visiSecureDB
spring.datasource.username=postgres
spring.datasource.password=Passw@rd
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Connection Pool
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.connection-timeout=20000

# JWT
jwt.secret=visisecure-secret-key-for-jwt-signing-must-be-at-least-256-bits-long
jwt.expiration=86400000

# Logging
logging.level.com.visisecure=DEBUG
logging.level.org.springframework.security=DEBUG
```

### Environment Variables
You can externalize configuration using environment variables:
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/visiSecureDB
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=secret
export JWT_SECRET=your-secret-key
export JWT_EXPIRATION=86400000
```

## Development

### Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/visisecure/
│   │       ├── VisiSecureApplication.java
│   │       ├── annotation/
│   │       │   └── Auditable.java
│   │       ├── aspect/
│   │       │   └── AuditLogAspect.java
│   │       ├── config/
│   │       │   └── DataInitializer.java
│   │       ├── controller/
│   │       │   ├── AlertController.java
│   │       │   ├── AuditLogController.java
│   │       │   ├── AuthController.java
│   │       │   ├── CameraController.java
│   │       │   ├── EventLogController.java
│   │       │   ├── ExceptionLogController.java
│   │       │   ├── HealthController.java
│   │       │   ├── StaffController.java
│   │       │   ├── TenantController.java
│   │       │   ├── VisitorController.java
│   │       │   └── WatchlistController.java
│   │       ├── dto/
│   │       │   ├── AlertDTO.java
│   │       │   ├── ApiResponse.java
│   │       │   ├── AuthRequest.java
│   │       │   ├── CameraDTO.java
│   │       │   ├── ErrorResponse.java
│   │       │   ├── EventLogDTO.java
│   │       │   ├── LoginData.java
│   │       │   ├── StaffDTO.java
│   │       │   ├── TenantDTO.java
│   │       │   ├── UserData.java
│   │       │   ├── VisitorDTO.java
│   │       │   └── WatchlistDTO.java
│   │       ├── entity/
│   │       │   ├── Alert.java
│   │       │   ├── AuditLog.java
│   │       │   ├── Camera.java
│   │       │   ├── EventLog.java
│   │       │   ├── ExceptionLog.java
│   │       │   ├── Role.java
│   │       │   ├── Staff.java
│   │       │   ├── Tenant.java
│   │       │   ├── User.java
│   │       │   ├── Visitor.java
│   │       │   └── Watchlist.java
│   │       ├── exception/
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   └── ResourceNotFoundException.java
│   │       ├── repository/
│   │       │   ├── AlertRepository.java
│   │       │   ├── AuditLogRepository.java
│   │       │   ├── CameraRepository.java
│   │       │   ├── EventLogRepository.java
│   │       │   ├── ExceptionLogRepository.java
│   │       │   ├── StaffRepository.java
│   │       │   ├── TenantRepository.java
│   │       │   ├── UserRepository.java
│   │       │   ├── VisitorRepository.java
│   │       │   └── WatchlistRepository.java
│   │       ├── security/
│   │       │   ├── config/
│   │       │   │   ├── SecurityConfig.java
│   │       │   │   └── TenantContextFilter.java
│   │       │   └── jwt/
│   │       │       ├── CustomUserDetailsService.java
│   │       │       ├── JwtAuthenticationEntryPoint.java
│   │       │       ├── JwtAuthenticationFilter.java
│   │       │       ├── JwtTokenProvider.java
│   │       │       └── UserPrincipal.java
│   │       ├── service/
│   │       │   ├── AlertService.java
│   │       │   ├── AuditLogService.java
│   │       │   ├── AuthService.java
│   │       │   ├── CameraService.java
│   │       │   ├── EventLogService.java
│   │       │   ├── ExceptionLogService.java
│   │       │   ├── StaffService.java
│   │       │   ├── TenantService.java
│   │       │   ├── VisitorService.java
│   │       │   └── WatchlistService.java
│   │       └── util/
│   │           └── TenantContext.java
│   └── resources/
│       ├── application.properties
│       └── db/
│           └── migration/
│               ├── V1__initial_schema.sql
│               └── V2__add_exception_logging.sql
└── test/
    └── java/
        └── com/visisecure/
```

### Running Tests
```bash
./mvnw test
```

### Code Style
- Java 17 features
- Lombok for boilerplate reduction
- Constructor injection with `@RequiredArgsConstructor`
- UUID for all entity IDs

## Deployment

### Docker Deployment

#### Dockerfile
```dockerfile
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
COPY target/VisiSecure-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

#### docker-compose.yml
```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/visisecure
      - SPRING_DATASOURCE_USERNAME=postgres
      - SPRING_DATASOURCE_PASSWORD=password
    depends_on:
      - db
  
  db:
    image: postgres:14-alpine
    environment:
      - POSTGRES_DB=visisecure
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres-data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

volumes:
  postgres-data:
```

### Production Checklist
- [ ] Change default SUPER_ADMIN password
- [ ] Use strong JWT secret key
- [ ] Configure HTTPS
- [ ] Set up database backups
- [ ] Configure log aggregation
- [ ] Set up monitoring (Prometheus/Grafana)
- [ ] Configure CORS for production domain
- [ ] Enable SQL logging only in development
- [ ] Set up email service for notifications
- [ ] Configure S3 for snapshot storage

## API Versioning
Current API version: **v1**

Base URL: `/api`

Future versions will use: `/api/v2`, etc.

## Contributing
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License
[Your License Here]

## Support
For support, contact: [support@visisecure.com]

## Changelog

### v1.1.0 (2026-02-12)
- **Alert Management System**
  - Automatic alert generation for unknown persons and watchlist matches
  - Alert lifecycle management (OPEN → ACKNOWLEDGED → RESOLVED)
  - Severity levels (LOW, MEDIUM, HIGH, CRITICAL)
  - Alert types: UNKNOWN_PERSON, WATCHLIST_MATCH, SUSPICIOUS_ACTIVITY, CAMERA_OFFLINE
  - Alert statistics and reporting
  
- **Watchlist Management System**
  - Add persons of interest to watchlist
  - Risk level classification (LOW, MEDIUM, HIGH, CRITICAL)
  - Face embedding integration for automatic detection
  - Soft delete (deactivate) functionality
  - Watchlist statistics and reporting
  
- **Staff Management**
  - Staff registration with employee details
  - Face enrollment status tracking
  - Department and position management
  
- **Visitor Management**
  - Visitor pre-registration with host assignment
  - Check-in/Check-out functionality
  - Face enrollment link generation
  - Visit date and validity tracking
  
- **Camera Management**
  - RTSP camera configuration
  - Health status monitoring
  - Location and coordinates tracking
  
- **Event Logging**
  - AI recognition event tracking
  - Automatic alert integration
  - Statistics and analytics
  
- **Audit & Exception Logging**
  - Comprehensive activity logging
  - Exception tracking with stack traces
  - Performance monitoring

### v1.0.0 (2026-02-11)
- Initial release
- JWT-based authentication
- Multi-tenant support
- Tenant management
- User management with role-based access
- PostgreSQL database support
- UUID-based identifiers
