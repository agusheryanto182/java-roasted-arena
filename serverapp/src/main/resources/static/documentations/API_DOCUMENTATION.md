# Roasted Arena - API Documentation

## Overview

Roasted Arena adalah platform untuk sharing karya kreatif dan menerima feedback dari komunitas. User bisa memberikan dua jenis feedback:

- **ROASTING** - Kritik konstruktif atau feedback negatif
- **TOSTING** - Pujian atau feedback positif

Base URL: `http://localhost:8080/api`

---

## Table of Contents

1. [Creations API](#creations-api)
2. [Feedbacks API](#feedbacks-api)
3. [Error Responses](#error-responses)
4. [Data Models](#data-models)

---

## Creations API

### 1. Create New Creation

Membuat karya baru yang bisa di-roast atau di-toast oleh user lain.

**Endpoint:** `POST /creations`

**Request Body:**

```json
{
  "ownerName": "John Doe",
  "title": "My Awesome Website Design",
  "description": "A modern, responsive website design for e-commerce platform",
  "cover": "https://example.com/cover-image.jpg",
  "link": "https://example.com/my-project"
}
```

**Response:** `201 Created`

```json
{
  "id": 1,
  "ownerName": "John Doe",
  "title": "My Awesome Website Design",
  "description": "A modern, responsive website design for e-commerce platform",
  "cover": "https://example.com/cover-image.jpg",
  "link": "https://example.com/my-project",
  "createdAt": "2025-11-06T10:30:00",
  "feedbackCount": 0
}
```

**Validation Rules:**

- `ownerName`: Required, max 50 characters
- `title`: Required, max 255 characters
- `description`: Required
- `cover`: Optional (URL or path)
- `link`: Optional (URL)

---

### 2. Get All Creations

Mendapatkan list semua karya dengan pagination dan sorting.

**Endpoint:** `GET /creations`

**Query Parameters:**

- `page` (optional): Page number, default = 0
- `size` (optional): Items per page, default = 10
- `sort` (optional): Sort field, default = createdAt
- `direction` (optional): Sort direction (ASC/DESC), default = DESC

**Example:** `GET /creations?page=0&size=10&sort=createdAt&direction=DESC`

**Response:** `200 OK`

```json
{
  "content": [
    {
      "id": 1,
      "ownerName": "John Doe",
      "title": "My Awesome Website Design",
      "description": "A modern, responsive website design...",
      "cover": "https://example.com/cover-image.jpg",
      "link": "https://example.com/my-project",
      "createdAt": "2025-11-06T10:30:00",
      "feedbackCount": 5,
      "roastingCount": 2,
      "tostingCount": 3,
      "averageRoastingLevel": 3.5,
      "averageTostingLevel": 4.2
    }
  ],
  "page": 0,
  "size": 10,
  "totalPages": 1
}
```

---

### 3. Get Creation by ID

Mendapatkan detail karya tertentu beserta semua feedbacknya.

**Endpoint:** `GET /creations/{id}`

**Response:** `200 OK`

```json
{
  "id": 1,
  "ownerName": "John Doe",
  "title": "My Awesome Website Design",
  "description": "A modern, responsive website design for e-commerce platform",
  "cover": "https://example.com/cover-image.jpg",
  "link": "https://example.com/my-project",
  "createdAt": "2025-11-06T10:30:00",
  "feedbacks": [
    {
      "id": 1,
      "type": "ROASTING",
      "feelLevel": 3,
      "content": "The color scheme needs improvement",
      "authorName": "Jane Smith",
      "createdAt": "2025-11-06T11:00:00"
    },
    {
      "id": 2,
      "type": "TOSTING",
      "feelLevel": 5,
      "content": "Amazing layout and user experience!",
      "authorName": "Bob Wilson",
      "createdAt": "2025-11-06T11:30:00"
    }
  ],
  "feedbackCount": 5,
  "roastingCount": 2,
  "tostingCount": 3,
  "averageRoastingLevel": 3.5,
  "averageTostingLevel": 4.2
}
```

**Error Response:** `404 Not Found`

```json
{
  "error": "Creation not found",
  "message": "Creation with id 999 does not exist"
}
```

## Feedbacks API

### 1. Create Feedback for Creation

Memberikan feedback (roasting atau tosting) pada sebuah karya.

**Endpoint:** `POST /creations/{creationId}/feedbacks`

**Request Body:**

```json
{
  "type": "ROASTING",
  "feelLevel": 3,
  "content": "The design looks outdated. Consider using modern UI trends.",
  "authorName": "Jane Smith"
}
```

**Response:** `201 Created`

```json
{
  "id": 1,
  "type": "ROASTING",
  "feelLevel": 3,
  "content": "The design looks outdated. Consider using modern UI trends.",
  "authorName": "Jane Smith",
  "ipAddress": "192.168.1.100",
  "clientToken": "abc123xyz456",
  "createdAt": "2025-11-06T11:00:00"
}
```

**Validation Rules:**

- `type`: Required, must be "ROASTING" or "TOSTING"
- `feelLevel`: Required, integer 1-5
- `content`: Required
- `authorName`: Required, max 50 characters

**Note:**

- `ipAddress` dan `clientToken` akan di-capture otomatis dari request
- IP address untuk tracking dan preventing spam
- Client token untuk session management

---

### 2. Get All Feedbacks for Creation

Mendapatkan semua feedback untuk karya tertentu.

**Endpoint:** `GET /creations/{creationId}/feedbacks`

**Query Parameters:**

- `type` (optional): Filter by type (ROASTING/TOSTING)
- `sort` (optional): Sort field, default = createdAt
- `direction` (optional): Sort direction (ASC/DESC), default = DESC

**Example:** `GET /creations/1/feedbacks?type=ROASTING&sort=createdAt&direction=DESC`

**Response:** `200 OK`

```json
[
  {
    "id": 1,
    "type": "ROASTING",
    "feelLevel": 3,
    "content": "The design looks outdated",
    "authorName": "Jane Smith",
    "createdAt": "2025-11-06T11:00:00"
  },
  {
    "id": 2,
    "type": "ROASTING",
    "feelLevel": 4,
    "content": "Navigation is confusing",
    "authorName": "Bob Wilson",
    "createdAt": "2025-11-06T11:30:00"
  }
]
```

---

### 3. Get Feedback by ID

Mendapatkan detail feedback tertentu.

**Endpoint:** `GET /feedbacks/{id}`

**Response:** `200 OK`

```json
{
  "id": 1,
  "creationId": 1,
  "type": "ROASTING",
  "feelLevel": 3,
  "content": "The design looks outdated",
  "authorName": "Jane Smith",
  "ipAddress": "192.168.1.100",
  "clientToken": "abc123xyz456",
  "createdAt": "2025-11-06T11:00:00"
}
```

## Statistics API

### Get Creation Statistics

Mendapatkan statistik untuk sebuah karya.

**Endpoint:** `GET /creations/{id}/statistics`

**Response:** `200 OK`

```json
{
  "creationId": 1,
  "totalFeedbacks": 10,
  "roastingCount": 6,
  "tostingCount": 4,
  "averageRoastingLevel": 3.5,
  "averageTostingLevel": 4.2
}
```

---

## Error Responses

### Standard Error Format

```json
{
  "timestamp": "2025-11-06T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "title",
      "message": "Title is required"
    }
  ]
}
```

### HTTP Status Codes

- `200 OK` - Request berhasil
- `201 Created` - Resource berhasil dibuat
- `204 No Content` - Request berhasil, no response body
- `400 Bad Request` - Validation error atau invalid request
- `404 Not Found` - Resource tidak ditemukan
- `500 Internal Server Error` - Server error

---

## Data Models

### Creation Model

```json
{
  "id": "Integer (Auto-generated)",
  "ownerName": "String (max 50 chars, required)",
  "title": "String (max 255 chars, required)",
  "description": "Text (required)",
  "cover": "Text (optional)",
  "link": "Text (optional)",
  "createdAt": "Timestamp (auto-generated)"
}
```

### Feedback Model

```json
{
  "id": "Integer (Auto-generated)",
  "creationId": "Integer (required, FK to Creation)",
  "type": "Enum: ROASTING | TOSTING (required)",
  "feelLevel": "Integer 1-5 (required)",
  "content": "Text (required)",
  "authorName": "String (max 50 chars, required)",
  "ipAddress": "String (max 50 chars, auto-captured)",
  "clientToken": "String (max 50 chars, auto-generated)",
  "createdAt": "Timestamp (auto-generated)"
}
```

### FeedbackType Enum

- `ROASTING` - Critical/negative feedback
- `TOSTING` - Positive/appreciative feedback

---

## Implementation Guidelines

### Backend Tasks Breakdown

#### Task 1: Setup & Configuration

- [ ] Configure database connection (MySQL)
- [ ] Test database connectivity

#### Task 2: Creations API Implementation

- [ ] Create CreationRepository interface
- [ ] Create CreationService with business logic
- [ ] Create CreationController with all endpoints
- [ ] Add validation annotations
- [ ] Add pagination and sorting

#### Task 3: Feedbacks API Implementation

- [ ] Create FeedbackRepository interface
- [ ] Create FeedbackService with business logic
- [ ] Create FeedbackController with all endpoints
- [ ] Implement IP address capture
- [ ] Implement client token generation
- [ ] Add validation annotations
- [ ] Write unit tests

#### Task 4: Statistics & Analytics

- [ ] Implement statistics calculation methods
- [ ] Create StatisticsService
- [ ] Create StatisticsController
- [ ] Write unit tests

#### Task 5: Error Handling & Validation

- [ ] Create global exception handler
- [ ] Create custom exceptions
- [ ] Add comprehensive validation
- [ ] Create standard error response format

#### Task 6: Testing & Documentation

- [ ] Test error scenarios
- [ ] Generate API documentation -> Postman

---
