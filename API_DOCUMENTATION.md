# API Documentation - Badminton Court Booking System

## Base URL

```
http://localhost:8080/api/v1
```

## Authentication

Most endpoints require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## Response Format

### Success Response
```json
{
  "status": "success",
  "data": { ... }
}
```

### Error Response
```json
{
  "status": "error",
  "message": "Error description",
  "errorCode": "ERROR_CODE"
}
```

## Authentication Endpoints

### Register User

**Endpoint**: `POST /auth/register`

**Description**: Register a new user account

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "Password@123",
  "fullName": "John Doe",
  "phoneNumber": "+60 12-345-6789"
}
```

**Response**: `201 Created`
```json
{
  "status": "success",
  "message": "User registered successfully",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "phoneNumber": "+60 12-345-6789",
    "isActive": true,
    "createdAt": "2026-04-18T10:30:00",
    "updatedAt": "2026-04-18T10:30:00"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer"
}
```

**Error Responses**:
- `409 Conflict`: Email already registered
- `400 Bad Request`: Invalid input data

### Login

**Endpoint**: `POST /auth/login`

**Description**: Authenticate user and receive JWT token

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "Password@123"
}
```

**Response**: `200 OK`
```json
{
  "status": "success",
  "message": "Login successful",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "phoneNumber": "+60 12-345-6789",
    "isActive": true,
    "createdAt": "2026-04-18T10:30:00",
    "updatedAt": "2026-04-18T10:30:00"
  },
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer"
}
```

**Error Responses**:
- `401 Unauthorized`: Invalid email or password

### Validate Token

**Endpoint**: `POST /auth/validate`

**Headers**: `Authorization: Bearer <token>`

**Description**: Validate JWT token

**Response**: `200 OK`
```json
{
  "valid": true,
  "user": { ... },
  "message": "Token is valid"
}
```

### Refresh Token

**Endpoint**: `POST /auth/refresh`

**Headers**: `Authorization: Bearer <token>`

**Description**: Refresh JWT token

**Response**: `200 OK`
```json
{
  "status": "success",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "user": { ... }
}
```

### Logout

**Endpoint**: `POST /auth/logout`

**Headers**: `Authorization: Bearer <token>`

**Description**: Logout user (invalidate token)

**Response**: `200 OK`
```json
{
  "status": "success",
  "message": "Logged out successfully"
}
```

## Court Endpoints

### Search Courts

**Endpoint**: `GET /courts/search`

**Description**: Search courts by location, postal code, or city

**Query Parameters**:
- `postalCode` (optional): Filter by postal code
- `city` (optional): Filter by city (default: "Johor Bahru")
- `latitude` (optional): Latitude for geo-search
- `longitude` (optional): Longitude for geo-search
- `radius` (optional): Search radius in km (default: 10)
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "content": [
      {
        "courtId": "660e8400-e29b-41d4-a716-446655440000",
        "name": "Court 1A",
        "venue": {
          "venueId": "550e8400-e29b-41d4-a716-446655440000",
          "name": "Mount Austin Sports Complex",
          "address": "Jalan Austin Perdana 2, Taman Mount Austin",
          "city": "Johor Bahru",
          "postalCode": "81100"
        },
        "courtType": "indoor",
        "surfaceType": "air-conditioned",
        "amenities": {
          "lighting": true,
          "air_conditioning": true,
          "parking": true
        },
        "hourlyPriceWeekday": 12.00,
        "hourlyPriceWeekend": 18.00,
        "isActive": true
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20,
      "totalElements": 42,
      "totalPages": 3
    }
  }
}
```

### Get Court Availability

**Endpoint**: `GET /courts/{courtId}/availability`

**Description**: Get available time slots for a specific court and date

**Path Parameters**:
- `courtId`: Court UUID

**Query Parameters**:
- `date`: Date in format YYYY-MM-DD (default: today)

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "courtId": "660e8400-e29b-41d4-a716-446655440000",
    "courtName": "Court 1A",
    "date": "2026-04-18",
    "availableSlots": [
      {
        "startTime": "08:00:00",
        "endTime": "09:00:00",
        "isAvailable": true,
        "price": 12.00
      },
      {
        "startTime": "09:00:00",
        "endTime": "10:00:00",
        "isAvailable": true,
        "price": 12.00
      }
    ],
    "operatingHours": {
      "open": "08:00:00",
      "close": "22:00:00"
    }
  }
}
```

### Get Court Details

**Endpoint**: `GET /courts/{courtId}`

**Description**: Get detailed information about a specific court

**Path Parameters**:
- `courtId`: Court UUID

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "courtId": "660e8400-e29b-41d4-a716-446655440000",
    "name": "Court 1A",
    "courtType": "indoor",
    "surfaceType": "air-conditioned",
    "amenities": {
      "lighting": true,
      "air_conditioning": true,
      "changing_room": true,
      "parking": true,
      "water_cooler": true,
      "shower": false
    },
    "hourlyPriceWeekday": 12.00,
    "hourlyPriceWeekend": 18.00,
    "isActive": true,
    "venue": {
      "venueId": "550e8400-e29b-41d4-a716-446655440000",
      "name": "Mount Austin Sports Complex",
      "address": "Jalan Austin Perdana 2, Taman Mount Austin",
      "city": "Johor Bahru",
      "postalCode": "81100",
      "state": "Johor",
      "phone": "+60 7-234 5678",
      "email": "mountaustin@badmintonbooking.com",
      "openingTime": "08:00:00",
      "closingTime": "22:00:00"
    }
  }
}
```

### Get Venue Courts

**Endpoint**: `GET /venues/{venueId}/courts`

**Description**: Get all courts belonging to a venue

**Path Parameters**:
- `venueId`: Venue UUID

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "venueId": "550e8400-e29b-41d4-a716-446655440000",
    "venueName": "Mount Austin Sports Complex",
    "courts": [
      {
        "courtId": "660e8400-e29b-41d4-a716-446655440000",
        "name": "Court 1A",
        "courtType": "indoor",
        "hourlyPriceWeekday": 12.00,
        "hourlyPriceWeekend": 18.00,
        "isActive": true
      }
    ]
  }
}
```

## Booking Endpoints

### Create Booking

**Endpoint**: `POST /bookings`

**Headers**: `Authorization: Bearer <token>`

**Description**: Create a new booking (initiates payment)

**Request Body**:
```json
{
  "courtId": "660e8400-e29b-41d4-a716-446655440000",
  "bookingDate": "2026-04-25",
  "startTime": "10:00:00",
  "endTime": "12:00:00",
  "notes": "Birthday party booking"
}
```

**Response**: `201 Created`
```json
{
  "status": "success",
  "message": "Booking created successfully",
  "data": {
    "bookingId": "880e8400-e29b-41d4-a716-446655440000",
    "bookingReference": "BB1713424000123",
    "status": "PENDING_PAYMENT",
    "totalPrice": 24.00,
    "isWeekend": false,
    "court": {
      "courtId": "660e8400-e29b-41d4-a716-446655440000",
      "name": "Court 1A",
      "venueName": "Mount Austin Sports Complex"
    },
    "bookingDate": "2026-04-25",
    "startTime": "10:00:00",
    "endTime": "12:00:00",
    "payment": {
      "paymentId": "990e8400-e29b-41d4-a716-446655440000",
      "paymentUrl": "https://tng.com.my/pay/abc123",
      "amount": 24.00,
      "status": "PENDING"
    }
  }
}
```

**Error Responses**:
- `400 Bad Request`: Invalid booking data, outside operating hours, advance booking limit exceeded
- `409 Conflict`: Court already booked for the requested time slot
- `404 Not Found`: Court not found

### Get Booking Details

**Endpoint**: `GET /bookings/{bookingId}`

**Headers**: `Authorization: Bearer <token>`

**Description**: Get details of a specific booking

**Path Parameters**:
- `bookingId`: Booking UUID

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "bookingId": "880e8400-e29b-41d4-a716-446655440000",
    "bookingReference": "BB1713424000123",
    "status": "CONFIRMED",
    "totalPrice": 24.00,
    "isWeekend": false,
    "court": { ... },
    "payment": { ... }
  }
}
```

**Error Responses**:
- `404 Not Found`: Booking not found
- `403 Forbidden`: User does not have permission to view this booking

### Get User Bookings

**Endpoint**: `GET /bookings`

**Headers**: `Authorization: Bearer <token>`

**Description**: Get paginated list of user's bookings

**Query Parameters**:
- `status` (optional): Filter by status (PENDING, CONFIRMED, CANCELLED, COMPLETED)
- `startDate` (optional): Filter by start date
- `endDate` (optional): Filter by end date
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "content": [
      {
        "bookingId": "880e8400-e29b-41d4-a716-446655440000",
        "bookingReference": "BB1713424000123",
        "status": "CONFIRMED",
        "totalPrice": 24.00,
        "bookingDate": "2026-04-25",
        "startTime": "10:00:00",
        "endTime": "12:00:00"
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20,
      "totalElements": 5,
      "totalPages": 1
    }
  }
}
```

### Cancel Booking

**Endpoint**: `PUT /bookings/{bookingId}/cancel`

**Headers**: `Authorization: Bearer <token>`

**Description**: Cancel a booking (50% cancellation fee applies if within 24 hours)

**Path Parameters**:
- `bookingId`: Booking UUID

**Request Body**:
```json
{
  "reason": "Schedule conflict"
}
```

**Response**: `200 OK`
```json
{
  "status": "success",
  "message": "Booking cancelled successfully",
  "data": {
    "bookingId": "880e8400-e29b-41d4-a716-446655440000",
    "bookingReference": "BB1713424000123",
    "status": "CANCELLED",
    "cancellationFee": 12.00,
    "refundAmount": 12.00,
    "cancelledAt": "2026-04-18T15:30:00",
    "cancellationReason": "Schedule conflict"
  }
}
```

**Error Responses**:
- `400 Bad Request`: Cannot cancel booking (already completed, past date, etc.)
- `404 Not Found`: Booking not found
- `403 Forbidden`: User does not have permission to cancel this booking

### Get Booking by Reference

**Endpoint**: `GET /bookings/reference/{reference}`

**Headers**: `Authorization: Bearer <token>`

**Description**: Find booking by booking reference

**Path Parameters**:
- `reference`: Booking reference (e.g., "BB1713424000123")

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": { ... }
}
```

## Payment Endpoints

### Initiate Payment

**Endpoint**: `POST /payments/initiate`

**Headers**: `Authorization: Bearer <token>`

**Description**: Initiate payment for an existing booking

**Request Body**:
```json
{
  "bookingId": "880e8400-e29b-41d4-a716-446655440000",
  "paymentMethod": "TNG_EWALLET"
}
```

**Response**: `201 Created`
```json
{
  "status": "success",
  "message": "Payment initiated successfully",
  "data": {
    "paymentId": "990e8400-e29b-41d4-a716-446655440000",
    "paymentReference": "PAY1713424000123",
    "paymentUrl": "https://tng.com.my/pay/abc123",
    "amount": 24.00,
    "currency": "MYR",
    "status": "PENDING",
    "expiresAt": "2026-04-18T16:00:00"
  }
}
```

### Payment Callback (Webhook)

**Endpoint**: `POST /payments/callback`

**Description**: Webhook endpoint for TNG payment notifications

**Request Body**:
```json
{
  "paymentReference": "PAY1713424000123",
  "status": "COMPLETED",
  "transactionId": "TNG123456789",
  "amount": 24.00,
  "currency": "MYR",
  "paidAt": "2026-04-18T15:45:00",
  "signature": "abc123..."
}
```

**Response**: `200 OK`
```json
{
  "status": "success",
  "message": "Payment processed successfully"
}
```

### Get Payment Status

**Endpoint**: `GET /payments/{paymentId}`

**Headers**: `Authorization: Bearer <token>`

**Description**: Get current status of a payment

**Path Parameters**:
- `paymentId`: Payment UUID

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "paymentId": "990e8400-e29b-41d4-a716-446655440000",
    "paymentReference": "PAY1713424000123",
    "amount": 24.00,
    "currency": "MYR",
    "status": "COMPLETED",
    "paymentMethod": "TNG_EWALLET",
    "paymentCompletedAt": "2026-04-18T15:45:00",
    "booking": {
      "bookingId": "880e8400-e29b-41d4-a716-446655440000",
      "bookingReference": "BB1713424000123"
    }
  }
}
```

### Get Payment by Booking

**Endpoint**: `GET /payments/booking/{bookingId}`

**Headers**: `Authorization: Bearer <token>`

**Description**: Get payment for a specific booking

**Path Parameters**:
- `bookingId`: Booking UUID

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": { ... }
}
```

## User Endpoints

### Get User Profile

**Endpoint**: `GET /users/profile`

**Headers**: `Authorization: Bearer <token>`

**Description**: Get current user's profile

**Response**: `200 OK`
```json
{
  "status": "success",
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "phoneNumber": "+60 12-345-6789",
    "isActive": true,
    "createdAt": "2026-04-01T10:30:00",
    "updatedAt": "2026-04-15T14:20:00",
    "statistics": {
      "totalBookings": 15,
      "activeBookings": 2,
      "completedBookings": 12,
      "cancelledBookings": 1
    }
  }
}
```

### Update User Profile

**Endpoint**: `PUT /users/profile`

**Headers**: `Authorization: Bearer <token>`

**Description**: Update current user's profile

**Request Body**:
```json
{
  "fullName": "John Smith",
  "phoneNumber": "+60 12-999-8888"
}
```

**Response**: `200 OK`
```json
{
  "status": "success",
  "message": "Profile updated successfully",
  "data": { ... }
}
```

## Error Codes

| Error Code | HTTP Status | Description |
|------------|-------------|-------------|
| INVALID_INPUT | 400 | Invalid request data |
| AUTHENTICATION_FAILED | 401 | Invalid credentials or token |
| AUTHORIZATION_FAILED | 403 | User does not have permission |
| RESOURCE_NOT_FOUND | 404 | Resource does not exist |
| RESOURCE_CONFLICT | 409 | Resource already exists or is in conflict |
| PAYMENT_FAILED | 400 | Payment processing failed |
| BOOKING_NOT_ALLOWED | 400 | Booking violates business rules |
| CANCELLATION_NOT_ALLOWED | 400 | Cancellation violates business rules |

## Rate Limiting

- Public endpoints: 100 requests per 15 minutes
- Authenticated endpoints: 1000 requests per 15 minutes
- Payment endpoints: 10 requests per minute

## Pagination

Most list endpoints support pagination:

- `page`: Page number (0-indexed)
- `size`: Page size (default: 20, max: 100)

## Date Format

All dates use ISO 8601 format:
- `2026-04-18` (date)
- `2026-04-18T15:30:00` (datetime)
- `15:30:00` (time)

## Currency

All monetary values are in Malaysian Ringgit (MYR):
- Format: `24.00` (2 decimal places)

## Example Booking Flow

### 1. Search Courts
```bash
GET /api/v1/courts/search?postalCode=81100
```

### 2. Check Availability
```bash
GET /api/v1/courts/660e8400-e29b-41d4-a716-446655440000/availability?date=2026-04-25
```

### 3. Create Booking
```bash
POST /api/v1/bookings
Authorization: Bearer <token>
{
  "courtId": "660e8400-e29b-41d4-a716-446655440000",
  "bookingDate": "2026-04-25",
  "startTime": "10:00:00",
  "endTime": "12:00:00"
}
```

### 4. Complete Payment
- User is redirected to `paymentUrl` from step 3
- User completes payment on TNG platform
- TNG sends callback to `/api/v1/payments/callback`

### 5. Get Booking Details
```bash
GET /api/v1/bookings/880e8400-e29b-41d4-a716-446655440000
Authorization: Bearer <token>
```

### 6. Cancel Booking (if needed)
```bash
PUT /api/v1/bookings/880e8400-e29b-41d4-a716-446655440000/cancel
Authorization: Bearer <token>
{
  "reason": "Schedule conflict"
}
```

## Testing

### Using cURL

#### Register User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Password@123",
    "fullName": "Test User",
    "phoneNumber": "+60 12-345-6789"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Password@123"
  }'
```

#### Search Courts
```bash
curl -X GET "http://localhost:8080/api/v1/courts/search?city=Johor%20Bahru" \
  -H "Authorization: Bearer <your-token>"
```

#### Create Booking
```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "courtId": "660e8400-e29b-41d4-a716-446655440000",
    "bookingDate": "2026-04-25",
    "startTime": "10:00:00",
    "endTime": "12:00:00"
  }'
```

---

**Note**: This API documentation is automatically generated. For the most up-to-date API information, visit the Swagger UI at `/api/v1/swagger-ui.html`.