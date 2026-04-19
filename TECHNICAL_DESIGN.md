# Technical Design - Badminton Court Booking System Backend

## Overview

This document outlines the technical architecture for building a backend system for a badminton court booking platform in Johor Bahru, Malaysia. The system needs to handle court search, availability management, booking creation, TNG payment integration, and email notifications for booking confirmations and cancellations.

## Tech Stack Selection

### Backend Framework: Spring Boot 3.2.x
- **Justification**: Mature Java framework with excellent dependency injection, auto-configuration, and comprehensive ecosystem
- **Key Dependencies**: Spring Data JPA, Redis, AMQP (RabbitMQ), Mail, Validation, Security, Actuator

### Database: PostgreSQL 15+
- **Justification**: ACID compliance for transaction integrity (critical for bookings), JSONB support for flexible data, PostGIS for location-based searches

### Caching Layer: Redis 7.x
- **Justification**: Sub-millisecond latency, atomic operations for slot management, TTL support, cluster support for high availability

### Message Queue: RabbitMQ 3.12+
- **Justification**: Lightweight, excellent Spring AMQP support, flexible routing, reliable message delivery with DLQ support

### Payment Integration: Touch 'n Go (TNG) eWallet API
- **Approach**: RESTful integration with payment flow: Create Payment → User Authorization → Payment Callback → Webhook handling

## Database Schema Design

### Core Tables

1. **users** - User accounts and authentication
   - id (UUID, PK)
   - email (UNIQUE)
   - password_hash
   - full_name, phone_number
   - is_active, timestamps

2. **venues** - Physical locations containing courts
   - id (UUID, PK)
   - name, address, postal_code, city, state
   - latitude, longitude (for location search)
   - opening_time, closing_time
   - is_active, timestamps

3. **courts** - Individual courts within venues
   - id (UUID, PK)
   - venue_id (FK)
   - name, court_type, surface_type
   - amenities (JSONB)
   - hourly_price_weekday, hourly_price_weekend
   - is_active, timestamps

4. **bookings** - Booking records
   - id (UUID, PK)
   - user_id (FK), court_id (FK)
   - booking_date, start_time, end_time
   - status (PENDING, CONFIRMED, CANCELLED, COMPLETED)
   - total_price, is_weekend
   - cancellation_fee, cancelled_at, cancellation_reason
   - booking_reference (UNIQUE)
   - Constraints: valid time (8AM-10PM), no duplicate bookings

5. **payments** - Payment transactions
   - id (UUID, PK)
   - booking_id (FK)
   - payment_reference (UNIQUE), amount, currency
   - status (PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED)
   - payment_method, payment_url
   - refund_amount, refund_reference, refunded_at
   - metadata (JSONB for TNG response data)

6. **email_logs** - Audit trail for emails
   - id (UUID, PK)
   - recipient_email, subject, template_name
   - booking_id (FK)
   - status (PENDING, SENT, FAILED)
   - sent_at, error_message, retry_count

### Key Indexes
- idx_bookings_court_date_time: (court_id, booking_date, start_time, end_time)
- idx_bookings_date_status: (booking_date, status)
- idx_venues_postal_code, idx_venues_location
- idx_payments_reference, idx_payments_status

## API Design

### Court Search & Availability
- `GET /api/v1/courts/search` - Search by postal code, city, or geo-location
- `GET /api/v1/courts/{courtId}/availability` - Get available slots
- `GET /api/v1/courts/{courtId}` - Get court details
- `GET /api/v1/venues/{venueId}/courts` - Get all courts in venue

### Booking Operations
- `POST /api/v1/bookings` - Create booking (initiates payment)
- `GET /api/v1/bookings/{bookingId}` - Get booking details
- `GET /api/v1/bookings` - List user's bookings (paginated)
- `PUT /api/v1/bookings/{bookingId}/cancel` - Cancel booking with 50% fee
- `GET /api/v1/bookings/reference/{reference}` - Find by reference

### Payment Operations
- `POST /api/v1/payments/initiate` - Initiate TNG payment
- `POST /api/v1/payments/callback` - TNG webhook callback
- `GET /api/v1/payments/{paymentId}` - Get payment status
- `GET /api/v1/payments/booking/{bookingId}` - Get payment for booking

### User Operations
- `POST /api/v1/auth/register` - User registration
- `POST /api/v1/auth/login` - User login (JWT)
- `GET /api/v1/users/profile` - Get user profile
- `PUT /api/v1/users/profile` - Update profile

## Redis Caching Strategy

### Cache Keys
- `court:availability:{courtId}:{date}` (Hash) - Available slots, TTL: 5 min
- `search:results:{hash}` (JSON) - Search results, TTL: 2 min
- `court:details:{courtId}` (JSON) - Court info, TTL: 1 hour
- `venue:details:{venueId}` (JSON) - Venue info, TTL: 1 hour
- `booking:lock:{courtId}:{date}:{timeSlot}` (String) - Distributed lock, TTL: 10 min

### Cache Invalidation
- On booking creation/cancellation: Invalidate availability cache + search results
- On court/venue update: Invalidate details cache + search results
- Time-based TTL: Availability (5min), Search (2min), Details (1 hour)

### Pattern
Use Cache-Aside pattern: Check cache → Miss → Load from DB → Populate cache → Return

## Message Queue Design

### Exchanges & Queues

**Email Exchange (topic)**
- `email.booking.confirmation` (routing: booking.confirmed)
- `email.booking.cancelled` (routing: booking.cancelled)
- `email.payment.failed` (routing: payment.failed)

**Payment Exchange (direct)**
- `payment.processing`
- `payment.completed`
- `payment.failed`

**Dead Letter Exchange (direct)**
- `email.dlq`
- `payment.dlq`

### Message Formats
- BookingConfirmationMessage: booking details, court info, payment reference
- BookingCancellationMessage: booking details, cancellation fee, refund amount
- PaymentProcessingMessage: payment ID, reference, amount, payment URL
- PaymentCompletedMessage: payment status, TNG response data

### Consumer Behavior
- Max retries: 3
- On failure: Send to DLQ for manual review
- Acknowledgment: Manual for reliability
- Concurrency: 3-10 consumers per queue

## Architecture Components

### Package Structure
```
com.badminton.booking
├── config/          - Database, Redis, RabbitMQ, Security, TNG config
├── controller/      - REST endpoints
├── service/         - Business logic
├── repository/      - JPA repositories
├── model/           - JPA entities
├── dto/             - Request/Response DTOs
│   ├── request/
│   └── response/
├── exception/       - Custom exceptions
├── mapper/          - Entity-DTO mapping
├── queue/           - Message queue producers/consumers
├── cache/           - Caching services
├── security/        - JWT, authentication filter
└── util/            - Utility classes (DateUtil, PriceCalculator)
```

### Service Layer Design
**BookingService**
- `createBooking()` - SERIALIZABLE isolation, check availability, acquire lock, calculate price, create booking, initiate payment, invalidate cache, publish event
- `cancelBooking()` - REPEATABLE_READ isolation, validate ownership, check 24h rule, calculate 50% fee, process refund, update booking, release lock, send email

**PaymentService**
- `initiatePayment()` - Create payment record, call TNG API, update booking status
- `handlePaymentCallback()` - Idempotent processing, update payment/booking status, send confirmation email
- `processRefund()` - Process 50% refund via TNG API

**AvailabilityService**
- `checkAndLockAvailability()` - Redis distributed lock, check database for overlaps
- `releaseAvailabilityLock()` - Release distributed lock
- `invalidateAvailabilityCache()` - Remove cache entries

### Repository Pattern
Use Spring Data JPA with custom queries:
- Pessimistic write locks for overlap detection
- Specification API for dynamic queries
- JOIN FETCH for performance optimization

### Error Handling
- ResourceNotFoundException (404)
- ResourceAlreadyBookedException (409)
- PaymentException (400)
- InvalidBookingStatusException (400)
- CancellationNotAllowedException (400)
- GlobalExceptionHandler with proper HTTP status codes

### Transaction Management
- Booking creation: SERIALIZABLE (prevent double-booking)
- Payment callback: SERIALIZABLE (idempotency)
- Cancellation: REPEATABLE_READ
- Default timeout: 30 seconds

## Infrastructure Configuration

### Application Configuration (application.yml)
- Database: HikariCP connection pool (max 20, min 5)
- Redis: Lettuce pool (max 8)
- RabbitMQ: Manual ack, prefetch 1, concurrency 3-10
- Mail: SMTP with TLS
- Server: Port 8080, context-path /api/v1

### Environment-specific Configs
- **dev**: Localhost DB/Redis/RabbitMQ, DEBUG logging, short TTL
- **staging**: Staging infrastructure, INFO logging
- **prod**: Environment variables, WARN logging, file logging to /var/log

### Connection Pooling
- HikariCP for PostgreSQL (max 20 connections)
- Lettuce for Redis (max 8 connections)
- RabbitMQ connection factory with publisher confirms

## Critical Implementation Files

1. **src/main/java/com/badminton/booking/model/Booking.java**
   - Core booking entity with all business rules and constraints

2. **src/main/java/com/badminton/booking/service/BookingService.java**
   - Main business logic: createBooking(), cancelBooking() with proper transaction isolation

3. **src/main/resources/application.yml**
   - All infrastructure configuration: DB, Redis, RabbitMQ, Mail, TNG

4. **src/main/java/com/badminton/booking/service/AvailabilityService.java**
   - Critical for managing court availability and preventing double-booking with Redis locks

5. **src/main/java/com/badminton/booking/config/RabbitMQConfig.java**
   - Message queue configuration for async email notifications

6. **src/main/java/com/badminton/booking/service/PaymentService.java**
   - TNG payment integration with idempotent callback handling

## Business Rules Implementation

1. **2-week advance booking**:
   - Validate in createBooking(): `bookingDate <= today + 14 days`

2. **50% cancellation fee**:
   - Implemented in cancelBooking(): `cancellationFee = totalPrice * 0.50`

3. **Operating hours 8AM-10PM**:
   - Database constraint: `CHECK (start_time >= '08:00:00' AND end_time <= '22:00:00')`

4. **Pricing (RM10 weekday, RM15 weekend)**:
   - PriceCalculator: `isWeekend() ? weekendPrice : weekdayPrice`
   - Court entity: `hourly_price_weekday`, `hourly_price_weekend`

5. **Court allocation in email**:
   - EmailService includes: court.name, venue.name, allocated court number

## Data Flow: Booking Creation

1. Request validation (Controller)
2. Availability check + distributed lock (Service + Redis)
3. Price calculation (Service)
4. Booking creation (Service + Repository, SERIALIZABLE)
5. Payment initiation (Service + TNG API)
6. Cache invalidation (Service + Redis)
7. Async email queue (RabbitMQ)
8. Response with payment URL (Controller)

## Verification & Testing

### Unit Testing
- Service layer with mocked repositories
- PriceCalculator edge cases (weekend detection, holidays)
- Validation logic (booking time, advance limits)

### Integration Testing
- Booking flow with TestContainers (PostgreSQL, Redis, RabbitMQ)
- Payment callback idempotency
- Cache invalidation
- Distributed lock behavior

### End-to-End Testing
- Complete booking flow: search → availability → book → pay → confirm
- Cancellation flow with refund
- Concurrent booking attempts (double-booking prevention)

### Performance Testing
- Load test: 1000+ concurrent bookings
- Cache hit rate monitoring
- Message queue throughput
- Database query optimization

### Monitoring
- Spring Actuator: health, metrics, prometheus
- RabbitMQ management UI
- Redis monitoring
- Application logs with correlation IDs

## Development Setup

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7.x
- RabbitMQ 3.12+

### Local Development
1. Clone the repository
2. Copy `.env.example` to `.env` and configure environment variables
3. Start infrastructure: `docker-compose up -d`
4. Run database migrations: `mvn flyway:migrate`
5. Run application: `mvn spring-boot:run`
6. Access API: `http://localhost:8080/api/v1`
7. RabbitMQ Management: `http://localhost:15672` (guest/guest)
8. MailHog: `http://localhost:8025`

### Environment Variables
See `.env.example` for all required configuration variables including:
- Database connection settings
- Redis connection settings
- RabbitMQ connection settings
- JWT secret key
- TNG payment API credentials
- Email configuration

## Deployment Considerations

### Production Requirements
- Database: Managed PostgreSQL service (AWS RDS, etc.)
- Cache: Managed Redis service (AWS ElastiCache, etc.)
- Message Queue: Managed RabbitMQ (AWS MQ, etc.)
- Monitoring: CloudWatch, Prometheus, Grafana
- Logging: Centralized logging (ELK stack, CloudWatch Logs)

### Security
- HTTPS/TLS for all endpoints
- JWT token validation
- Rate limiting on public endpoints
- Input validation and sanitization
- SQL injection prevention (parameterized queries)
- XSS prevention (Thymeleaf auto-escaping)

### Scaling
- Horizontal scaling: Stateless services, session management via JWT
- Database scaling: Read replicas for queries
- Cache scaling: Redis cluster
- Message queue scaling: Multiple consumer instances
- Load balancing: Application load balancer

## Current Implementation Status

### Completed Components ✅
- ✅ Database schema with migrations (Flyway)
- ✅ Core JPA entities (User, Venue, Court, Booking, Payment, EmailLog)
- ✅ Repository layer with custom queries
- ✅ Service layer with business logic
- ✅ REST controllers for all endpoints
- ✅ Redis caching configuration
- ✅ RabbitMQ message queue setup
- ✅ JWT authentication and security
- ✅ Email service with Thymeleaf templates
- ✅ TNG payment integration client
- ✅ Error handling and validation
- ✅ Docker Compose for local development

### Known Issues ⚠️
- ⚠️ Lombok annotation processor not working with Maven compiler
- ⚠️ Manual getter/setter methods added to model classes
- ⚠️ Manual Logger fields added to service classes
- ⚠️ 180 compilation errors remaining (mostly in controllers and DTOs)

### Next Steps 🔧
1. Fix remaining Lombok compilation issues
2. Complete unit and integration tests
3. Add comprehensive API documentation
4. Set up CI/CD pipeline
5. Configure production monitoring and alerting
6. Performance optimization and load testing
7. Security audit and hardening

## Documentation

- API Documentation: Swagger/OpenAPI available at `/api/v1/swagger-ui.html`
- Database Schema: See `src/main/resources/db/migration/` for migration scripts
- Configuration: See `src/main/resources/application.yml` for all configuration options
- Docker: See `docker-compose.yml` for infrastructure setup

## Support and Maintenance

For issues, questions, or contributions, please refer to the project repository and documentation.