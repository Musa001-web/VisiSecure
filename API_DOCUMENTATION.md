# VisiSecure API Documentation

## New APIs Documentation - Alert & Watchlist Management

This document provides detailed documentation for the newly added Alert Management and Watchlist Management APIs.

---

## Table of Contents
1. [Alert Management](#alert-management)
2. [Watchlist Management](#watchlist-management)
3. [Integration with Event Logging](#integration-with-event-logging)
4. [Use Cases](#use-cases)
5. [Error Handling](#error-handling)

---

## Alert Management

### Overview
The Alert Management system automatically generates security alerts based on AI recognition events. Alerts can also be created manually by security personnel.

### Alert Lifecycle
```
OPEN → ACKNOWLEDGED → RESOLVED
```

### Alert Types
| Type | Description | Auto-Created |
|------|-------------|--------------|
| `UNKNOWN_PERSON` | Unknown face detected | ✓ Yes |
| `WATCHLIST_MATCH` | Watchlist person detected | ✓ Yes |
| `SUSPICIOUS_ACTIVITY` | Suspicious behavior detected | ✗ Manual |
| `CAMERA_OFFLINE` | Camera disconnected | ✗ Manual |
| `CAMERA_ERROR` | Camera malfunction | ✗ Manual |
| `FACE_ENROLLMENT_FAILED` | Face enrollment error | ✗ Manual |
| `SYSTEM_ERROR` | System error | ✗ Manual |

### Severity Levels
| Level | Color | Response Time |
|-------|-------|---------------|
| `CRITICAL` | 🔴 Red | Immediate |
| `HIGH` | 🟠 Orange | 15 minutes |
| `MEDIUM` | 🟡 Yellow | 1 hour |
| `LOW` | 🟢 Green | 4 hours |

---

### API Endpoints

#### 1. Create Alert (Manual)
```http
POST /api/alerts
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "eventLogId": "550e8400-e29b-41d4-a716-446655440005",
  "alertType": "SUSPICIOUS_ACTIVITY",
  "severity": "HIGH",
  "message": "Person loitering near restricted area for extended period"
}
```

**Response:**
```json
{
  "responseCode": "01",
  "responseDesc": "Created successfully",
  "data": {
    "alertId": "550e8400-e29b-41d4-a716-446655440006",
    "tenantId": "550e8400-e29b-41d4-a716-446655440000",
    "tenantName": "Sunset Estate",
    "eventLogId": "550e8400-e29b-41d4-a716-446655440005",
    "alertType": "SUSPICIOUS_ACTIVITY",
    "severity": "HIGH",
    "message": "Person loitering near restricted area for extended period",
    "status": "OPEN",
    "acknowledgedById": null,
    "acknowledgedByName": null,
    "acknowledgedAt": null,
    "resolvedById": null,
    "resolvedByName": null,
    "resolvedAt": null,
    "createdAt": "2024-02-15T10:35:00"
  }
}
```

---

#### 2. Get All Alerts
```http
GET /api/alerts?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <token>
```

**Query Parameters:**
- `page` - Page number (default: 0)
- `size` - Page size (default: 20)
- `sort` - Sort field and direction (e.g., `createdAt,desc`)

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": {
    "content": [
      {
        "alertId": "550e8400-e29b-41d4-a716-446655440006",
        "alertType": "UNKNOWN_PERSON",
        "severity": "HIGH",
        "message": "Unknown person detected at camera 'Main Entrance'",
        "status": "OPEN",
        "createdAt": "2024-02-15T10:35:00"
      }
    ],
    "totalElements": 150,
    "totalPages": 8,
    "size": 20,
    "number": 0
  }
}
```

---

#### 3. Get Open Alerts
```http
GET /api/alerts/open
Authorization: Bearer <token>
```

**Use Case:** Security dashboard showing all unhandled alerts.

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": [
    {
      "alertId": "550e8400-e29b-41d4-a716-446655440006",
      "alertType": "UNKNOWN_PERSON",
      "severity": "HIGH",
      "message": "Unknown person detected",
      "status": "OPEN",
      "createdAt": "2024-02-15T10:35:00"
    },
    {
      "alertId": "550e8400-e29b-41d4-a716-446655440007",
      "alertType": "WATCHLIST_MATCH",
      "severity": "CRITICAL",
      "message": "Watchlist match: 'John Doe' detected",
      "status": "OPEN",
      "createdAt": "2024-02-15T10:30:00"
    }
  ]
}
```

---

#### 4. Acknowledge Alert
```http
POST /api/alerts/{id}/acknowledge
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "notes": "Alert received. Security team dispatched to location."
}
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Alert acknowledged successfully",
  "data": {
    "alertId": "550e8400-e29b-41d4-a716-446655440006",
    "status": "ACKNOWLEDGED",
    "acknowledgedById": "550e8400-e29b-41d4-a716-446655440001",
    "acknowledgedByName": "Security Officer",
    "acknowledgedAt": "2024-02-15T10:40:00"
  }
}
```

---

#### 5. Resolve Alert
```http
POST /api/alerts/{id}/resolve
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "resolution": "Person identified as delivery driver. Verified with reception. All clear."
}
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Alert resolved successfully",
  "data": {
    "alertId": "550e8400-e29b-41d4-a716-446655440006",
    "status": "RESOLVED",
    "resolvedById": "550e8400-e29b-41d4-a716-446655440001",
    "resolvedByName": "Security Officer",
    "resolvedAt": "2024-02-15T11:00:00"
  }
}
```

---

#### 6. Get Alert Statistics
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

---

## Watchlist Management

### Overview
The Watchlist Management system allows security administrators to maintain a list of persons of interest. When a watchlisted person is detected by the AI system, a **CRITICAL** alert is automatically generated.

### Risk Levels
| Level | Description | Action Required |
|-------|-------------|-----------------|
| `CRITICAL` | Immediate security threat | Immediate response required |
| `HIGH` | Serious concern | Response within 15 minutes |
| `MEDIUM` | Moderate concern | Response within 1 hour |
| `LOW` | Minor concern | Standard monitoring |

### Watchlist Entry Fields
- **Full Name**: Person's name
- **Reason**: Why person is on watchlist
- **Risk Level**: Severity assessment
- **Face Embedding ID**: Reference to vector DB for facial recognition
- **Is Active**: Whether entry is currently active

---

### API Endpoints

#### 1. Add Person to Watchlist
```http
POST /api/watchlist
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe",
  "reason": "Banned from premises - previously involved in theft incident",
  "riskLevel": "HIGH",
  "faceEmbeddingId": "face-embed-uuid-12345"
}
```

**Response:**
```json
{
  "responseCode": "01",
  "responseDesc": "Created successfully",
  "data": {
    "watchlistId": "550e8400-e29b-41d4-a716-446655440008",
    "tenantId": "550e8400-e29b-41d4-a716-446655440000",
    "tenantName": "Sunset Estate",
    "fullName": "John Doe",
    "reason": "Banned from premises - previously involved in theft incident",
    "riskLevel": "HIGH",
    "faceEmbeddingId": "face-embed-uuid-12345",
    "isActive": true,
    "createdById": "550e8400-e29b-41d4-a716-446655440001",
    "createdByName": "Security Manager",
    "createdAt": "2024-02-15T09:00:00",
    "updatedAt": "2024-02-15T09:00:00"
  }
}
```

---

#### 2. Get All Watchlist Entries
```http
GET /api/watchlist
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": [
    {
      "watchlistId": "550e8400-e29b-41d4-a716-446655440008",
      "fullName": "John Doe",
      "reason": "Banned from premises",
      "riskLevel": "HIGH",
      "isActive": true
    },
    {
      "watchlistId": "550e8400-e29b-41d4-a716-446655440009",
      "fullName": "Jane Smith",
      "reason": "Former employee - restraining order",
      "riskLevel": "CRITICAL",
      "isActive": true
    }
  ]
}
```

---

#### 3. Get Active Watchlist
```http
GET /api/watchlist/active
Authorization: Bearer <token>
```

**Use Case:** Get only currently active watchlist entries for AI system sync.

---

#### 4. Get Watchlist by Risk Level
```http
GET /api/watchlist/risk-level/CRITICAL
Authorization: Bearer <token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": [
    {
      "watchlistId": "550e8400-e29b-41d4-a716-446655440009",
      "fullName": "Jane Smith",
      "reason": "Former employee - restraining order",
      "riskLevel": "CRITICAL",
      "isActive": true
    }
  ]
}
```

---

#### 5. Update Watchlist Entry
```http
PUT /api/watchlist/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "fullName": "John Doe Updated",
  "reason": "Updated reason for watchlist",
  "riskLevel": "CRITICAL",
  "isActive": true
}
```

---

#### 6. Deactivate Watchlist Entry
```http
DELETE /api/watchlist/{id}
Authorization: Bearer <token>
```

**Note:** This performs a soft delete by setting `isActive` to `false`.

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Watchlist entry deactivated successfully",
  "data": null
}
```

---

#### 7. Find by Face Embedding ID
```http
GET /api/watchlist/by-face-embedding/{faceEmbeddingId}
Authorization: Bearer <token>
```

**Use Case:** AI service uses this endpoint to check if a detected face matches any watchlist entry.

---

#### 8. Get Watchlist Statistics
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

---

## Integration with Event Logging

### Automatic Alert Generation

When the AI Recognition Service sends an event to `/api/events`, the system automatically creates alerts based on the event status:

#### Scenario 1: Unknown Person Detected
```
1. AI Service detects unknown face
2. POST /api/events with status=UNKNOWN
3. System automatically creates alert:
   - Type: UNKNOWN_PERSON
   - Severity: HIGH
   - Message: "Unknown person detected at camera 'X'"
4. Security team receives alert
```

**Example Event Creation:**
```http
POST /api/events
Authorization: Bearer <ai-service-token>
Content-Type: application/json

{
  "cameraId": "550e8400-e29b-41d4-a716-446655440004",
  "personId": null,
  "personType": null,
  "snapshotPath": "/snapshots/unknown/20240215_103045.jpg",
  "status": "UNKNOWN",
  "confidenceScore": 0,
  "eventTime": "2024-02-15T10:30:45"
}
```

**Auto-Generated Alert:**
```json
{
  "alertId": "550e8400-e29b-41d4-a716-446655440010",
  "alertType": "UNKNOWN_PERSON",
  "severity": "HIGH",
  "message": "Unknown person detected at camera 'Main Entrance' on 2024-02-15T10:30:45",
  "status": "OPEN"
}
```

---

#### Scenario 2: Watchlist Match
```
1. AI Service detects face matching watchlist
2. POST /api/events with status=WATCHLIST and personId=watchlistId
3. System looks up watchlist entry for risk level
4. System creates alert with mapped severity:
   - CRITICAL watchlist → CRITICAL alert
   - HIGH watchlist → HIGH alert
   - etc.
```

**Example Event Creation:**
```http
POST /api/events
Authorization: Bearer <ai-service-token>
Content-Type: application/json

{
  "cameraId": "550e8400-e29b-41d4-a716-446655440004",
  "personId": "550e8400-e29b-41d4-a716-446655440008",
  "personType": null,
  "snapshotPath": "/snapshots/watchlist/20240215_103500.jpg",
  "status": "WATCHLIST",
  "confidenceScore": 98.5,
  "eventTime": "2024-02-15T10:35:00"
}
```

**Auto-Generated Alert:**
```json
{
  "alertId": "550e8400-e29b-41d4-a716-446655440011",
  "alertType": "WATCHLIST_MATCH",
  "severity": "HIGH",  // Matches watchlist risk level
  "message": "Watchlist match: 'John Doe' detected at camera 'Main Entrance' on 2024-02-15T10:35:00",
  "status": "OPEN"
}
```

---

## Use Cases

### Use Case 1: Security Dashboard
**Scenario:** Security officer monitoring live feed

```
1. Officer opens dashboard
2. GET /api/alerts/open - Shows 3 open alerts
3. Officer clicks on CRITICAL alert
4. Alert shows: "Watchlist match: 'Jane Smith' detected"
5. Officer clicks "Acknowledge"
6. POST /api/alerts/{id}/acknowledge
7. Officer dispatches security team
8. Later, officer marks as resolved
9. POST /api/alerts/{id}/resolve
```

---

### Use Case 2: Adding Banned Person
**Scenario:** Security manager banning a person from premises

```
1. Manager receives incident report
2. POST /api/watchlist
   {
     "fullName": "Trouble Maker",
     "reason": "Vandalism - banned permanently",
     "riskLevel": "HIGH",
     "faceEmbeddingId": "face-uuid-from-ai"
   }
3. Entry added to watchlist
4. Next time person appears on camera:
   - AI detects face
   - Matches watchlist
   - POST /api/events (status=WATCHLIST)
   - System creates CRITICAL alert
   - Security notified immediately
```

---

### Use Case 3: Monthly Security Report
**Scenario:** Generating monthly security statistics

```
1. GET /api/alerts/statistics
   - Total alerts: 250
   - Critical: 5
   - High: 20
   - Average resolution time: 15 minutes

2. GET /api/watchlist/statistics
   - Active entries: 45
   - Critical risk: 3
   - Matches this month: 12

3. GET /api/events/statistics
   - Unknown persons: 50
   - Watchlist matches: 12
   - Recognized staff: 800
```

---

## Error Handling

### Common Error Codes

| Code | Description | Example Scenario |
|------|-------------|------------------|
| `400` | Bad Request | Invalid alert type or status |
| `401` | Unauthorized | Missing or invalid token |
| `403` | Forbidden | User lacks required role |
| `404` | Not Found | Alert or watchlist entry not found |
| `500` | Internal Error | Database or system error |

### Error Response Format
```json
{
  "responseCode": "404",
  "responseDesc": "Alert not found with id : '550e8400-e29b-41d4-a716-446655440099'",
  "data": null
}
```

### Validation Errors
```json
{
  "responseCode": "400",
  "responseDesc": "Invalid risk level value",
  "data": null
}
```

---

## Best Practices

### For Security Teams
1. **Acknowledge alerts promptly** - Don't leave alerts in OPEN status
2. **Use detailed resolution messages** - Helps with future audits
3. **Review watchlist regularly** - Deactivate entries no longer relevant
4. **Monitor statistics** - Track trends in security incidents

### For Administrators
1. **Set appropriate risk levels** - Don't overuse CRITICAL
2. **Include face embeddings** - Enables automatic detection
3. **Document reasons clearly** - Helps other security staff
4. **Regular cleanup** - Remove inactive entries periodically

### For AI Service Integration
1. **Always include snapshot paths** - Essential for investigation
2. **Set confidence scores** - Helps prioritize alerts
3. **Use correct person IDs** - Links events to watchlist entries
4. **Handle errors gracefully** - Don't fail if alert creation fails

---

## Admin Operations

### Audit Log Management (SUPER_ADMIN only)

The Audit Log system tracks all activities performed in the system for compliance and security auditing purposes. Every create, update, delete, login, and logout action is recorded with details of who performed the action and what changed.

#### 1. Get All Audit Logs
```http
GET /api/admin/audit-logs?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <super-admin-token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440100",
      "tenantId": "550e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440001",
      "action": "CREATE",
      "entityType": "STAFF",
      "entityId": "550e8400-e29b-41d4-a716-446655440101",
      "oldValues": null,
      "newValues": {
        "fullName": "Jane Smith",
        "email": "jane@company.com",
        "department": "Security"
      },
      "success": true,
      "executionTimeMs": 150,
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "createdAt": "2024-02-15T10:30:00"
    }
  ]
}
```

**Actions Tracked:** `CREATE`, `UPDATE`, `DELETE`, `LOGIN`, `LOGOUT`

**Entity Types:** `USER`, `STAFF`, `VISITOR`, `CAMERA`, `TENANT`, `ALERT`, `WATCHLIST`

---

#### 2. Get Audit Log by ID
```http
GET /api/admin/audit-logs/{id}
Authorization: Bearer <super-admin-token>
```

---

#### 3. Get Audit Logs by User
```http
GET /api/admin/audit-logs/user/{userId}
Authorization: Bearer <super-admin-token>
```

**Use Case:** Track all activities performed by a specific user.

---

#### 4. Get Audit Logs by Tenant
```http
GET /api/admin/audit-logs/tenant/{tenantId}
Authorization: Bearer <super-admin-token>
```

---

#### 5. Get Audit Logs by Entity
```http
GET /api/admin/audit-logs/entity/STAFF/550e8400-e29b-41d4-a716-446655440101
Authorization: Bearer <super-admin-token>
```

**Use Case:** View complete history of a specific entity (e.g., track all changes to a staff member).

---

#### 6. Get Audit Logs by Action
```http
GET /api/admin/audit-logs/action/DELETE
Authorization: Bearer <super-admin-token>
```

**Use Case:** Find all delete operations for security review.

---

#### 7. Get Audit Logs by Success Status
```http
GET /api/admin/audit-logs/success/false
Authorization: Bearer <super-admin-token>
```

**Use Case:** Find all failed operations that may indicate issues or attacks.

---

#### 8. Get Audit Logs by Date Range
```http
GET /api/admin/audit-logs/date-range?start=2024-02-01T00:00:00&end=2024-02-15T23:59:59
Authorization: Bearer <super-admin-token>
```

---

#### 9. Get Audit Logs by Tenant and Date Range
```http
GET /api/admin/audit-logs/tenant/{tenantId}/date-range?start=2024-02-01T00:00:00&end=2024-02-15T23:59:59
Authorization: Bearer <super-admin-token>
```

**Use Case:** Generate compliance reports for a specific tenant and time period.

---

### Exception Log Management (SUPER_ADMIN only)

The Exception Log system captures all errors and exceptions that occur in the system. This helps administrators identify bugs, system issues, and potential security problems.

#### 1. Get All Exceptions
```http
GET /api/admin/exceptions?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <super-admin-token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440200",
      "tenantId": "550e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440001",
      "exceptionType": "ResourceNotFoundException",
      "exceptionMessage": "User not found with id : 'invalid-uuid'",
      "stackTrace": "com.visisecure.exception.ResourceNotFoundException: User not found...",
      "requestMethod": "GET",
      "requestUrl": "/api/staff/invalid-uuid",
      "requestHeaders": "Accept: application/json\nContent-Type: application/json",
      "responseStatus": 404,
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "handled": false,
      "createdAt": "2024-02-15T11:30:00"
    }
  ]
}
```

---

#### 2. Get Unhandled Exceptions
```http
GET /api/admin/exceptions/unhandled
Authorization: Bearer <super-admin-token>
```

**Use Case:** Find exceptions that haven't been reviewed yet.

---

#### 3. Count Unhandled Exceptions
```http
GET /api/admin/exceptions/count/unhandled
Authorization: Bearer <super-admin-token>
```

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Success",
  "data": 15
}
```

---

#### 4. Get Exception by ID
```http
GET /api/admin/exceptions/{id}
Authorization: Bearer <super-admin-token>
```

**Use Case:** View full details including complete stack trace for debugging.

---

#### 5. Mark Exception as Handled
```http
PATCH /api/admin/exceptions/{id}/mark-handled
Authorization: Bearer <super-admin-token>
```

**Use Case:** After investigating and fixing the issue, mark it as handled.

**Response:**
```json
{
  "responseCode": "00",
  "responseDesc": "Exception marked as handled",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440200",
    "handled": true,
    "createdAt": "2024-02-15T11:30:00"
  }
}
```

---

#### 6. Delete Exception
```http
DELETE /api/admin/exceptions/{id}
Authorization: Bearer <super-admin-token>
```

**Use Case:** Clean up old exceptions after resolution.

---

### Admin Dashboard Use Cases

#### Use Case 1: Security Audit
**Scenario:** Monthly security compliance audit

```
1. GET /api/admin/audit-logs/date-range?start=2024-02-01&end=2024-02-29
   - Review all actions in the month
   
2. GET /api/admin/audit-logs/action/DELETE
   - Check all deletions for authorization
   
3. GET /api/admin/audit-logs/success/false
   - Review failed operations
   
4. GET /api/admin/exceptions/unhandled
   - Check for unhandled errors
```

#### Use Case 2: Debugging Production Issues
**Scenario:** Users reporting errors

```
1. GET /api/admin/exceptions?sort=createdAt,desc
   - View recent exceptions
   
2. GET /api/admin/exceptions/{id}
   - Examine full stack trace
   
3. PATCH /api/admin/exceptions/{id}/mark-handled
   - Mark as handled after fix
```

#### Use Case 3: User Activity Investigation
**Scenario:** Suspicious user activity reported

```
1. GET /api/admin/audit-logs/user/{userId}
   - View all actions by user
   
2. GET /api/admin/audit-logs/date-range?start=...&end=...
   - Filter by time period
   
3. Review entity changes and login/logout times
```

---

## Quick Reference

### Alert API Summary
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/alerts` | Admin | Create alert manually |
| GET | `/api/alerts` | All | List all alerts (paginated) |
| GET | `/api/alerts/open` | All | Get open alerts |
| GET | `/api/alerts/status/{status}` | All | Filter by status |
| GET | `/api/alerts/severity/{severity}` | All | Filter by severity |
| POST | `/api/alerts/{id}/acknowledge` | All | Acknowledge alert |
| POST | `/api/alerts/{id}/resolve` | All | Resolve alert |
| GET | `/api/alerts/statistics` | All | Get statistics |

### Watchlist API Summary
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/watchlist` | Admin | Add entry |
| GET | `/api/watchlist` | Admin | List all entries |
| GET | `/api/watchlist/active` | Admin | Get active entries |
| GET | `/api/watchlist/risk-level/{level}` | Admin | Filter by risk |
| PUT | `/api/watchlist/{id}` | Admin | Update entry |
| DELETE | `/api/watchlist/{id}` | Admin | Deactivate entry |
| GET | `/api/watchlist/by-face-embedding/{id}` | Admin | Find by face ID |
| GET | `/api/watchlist/statistics` | Admin | Get statistics |

### Audit Log API Summary (SUPER_ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/audit-logs` | List all audit logs (paginated) |
| GET | `/api/admin/audit-logs/{id}` | Get audit log by ID |
| GET | `/api/admin/audit-logs/user/{userId}` | Get logs by user |
| GET | `/api/admin/audit-logs/tenant/{tenantId}` | Get logs by tenant |
| GET | `/api/admin/audit-logs/entity/{type}/{id}` | Get logs by entity |
| GET | `/api/admin/audit-logs/action/{action}` | Get logs by action (CREATE/UPDATE/DELETE) |
| GET | `/api/admin/audit-logs/success/{success}` | Get logs by success status (true/false) |
| GET | `/api/admin/audit-logs/date-range` | Get logs by date range |
| GET | `/api/admin/audit-logs/tenant/{tenantId}/date-range` | Get tenant logs by date range |

### Exception Log API Summary (SUPER_ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/exceptions` | List all exceptions (paginated) |
| GET | `/api/admin/exceptions/unhandled` | Get unhandled exceptions |
| GET | `/api/admin/exceptions/count/unhandled` | Count unhandled exceptions |
| GET | `/api/admin/exceptions/{id}` | Get exception details |
| PATCH | `/api/admin/exceptions/{id}/mark-handled` | Mark exception as handled |
| DELETE | `/api/admin/exceptions/{id}` | Delete exception |

---

## Complete API Endpoint Count

| Module | Endpoints | Access Level |
|--------|-----------|--------------|
| **Authentication** | 3 | Public + Admin |
| **Tenant Management** | 6 | SUPER_ADMIN only |
| **Staff Management** | 6 | SUPER_ADMIN, ESTATE_ADMIN |
| **Visitor Management** | 10 | All Authenticated |
| **Camera Management** | 7 | SUPER_ADMIN, ESTATE_ADMIN |
| **Event Logging** | 8 | All Authenticated |
| **Alert Management** | 9 | All Authenticated (View), Admin (Create) |
| **Watchlist Management** | 9 | SUPER_ADMIN, ESTATE_ADMIN |
| **Audit Logging** | 9 | SUPER_ADMIN only |
| **Exception Logging** | 6 | SUPER_ADMIN only |
| **Health Check** | 1 | Public |
| **TOTAL** | **74** | |

---

*Last Updated: February 2024*
*API Version: 1.0*
