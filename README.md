# Badminton Court Booking System

A comprehensive backend system for badminton court booking in Johor Bahru, Malaysia, featuring court search, availability management, booking creation, TNG eWallet payment integration, and automated email notifications.

## 🚀 Features

- **Court Search**: Search courts by location, postal code, or geolocation
- **Availability Management**: Real-time court availability with Redis caching
- **Booking System**: Create, manage, and cancel bookings with 50% cancellation fee
- **Payment Integration**: Touch 'n Go (TNG) eWallet API integration
- **Email Notifications**: Automated booking confirmations and cancellation emails
- **JWT Authentication**: Secure user authentication and authorization
- **Distributed Locking**: Redis-based locking to prevent double-booking
- **Message Queue**: Async email processing with RabbitMQ

## 🛠 Tech Stack

- **Backend**: Spring Boot 3.2.x, Java 21
- **Database**: PostgreSQL 15+ with Flyway migrations
- **Cache**: Redis 7.x
- **Message Queue**: RabbitMQ 3.12+
- **Security**: JWT with Spring Security
- **Build Tool**: Maven 3.9+
- **Testing**: JUnit 5, TestContainers

## 📋 Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 15+
- Redis 7.x
- RabbitMQ 3.12+

## 🚦 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd BadmintoBookingSystem
```

### 2. Configure Environment Variables

```bash
cp .env.example .env
# Edit .env with your configuration
```

### 3. Start Infrastructure

```bash
docker-compose up -d
```

This will start:
- PostgreSQL database
- Redis cache
- RabbitMQ message queue
- pgAdmin (database management UI)
- Redis Commander (Redis management UI)
- MailHog (email testing)

### 4. Run Database Migrations

```bash
mvn flyway:migrate
```

### 5. Start the Application

```bash
mvn spring-boot:run
```

### 6. Access the Application

- **API Base URL**: `http://localhost:8080/api/v1`
- **Swagger UI**: `http://localhost:8080/api/v1/swagger-ui.html`
- **RabbitMQ Management**: `http://localhost:15672` (guest/guest)
- **MailHog**: `http://localhost:8025`
- **pgAdmin**: `http://localhost:5050` (admin@badmintonbooking.com / admin)
- **Redis Commander**: `http://localhost:8081`

## 📚 Documentation

- **[Technical Design](TECHNICAL_DESIGN.md)** - Comprehensive technical architecture
- **[API Documentation](API_DOCUMENTATION.md)** - Complete API reference
- **[Database Schema](#database-schema)** - Database structure and relationships

## 🗄 Database Schema

### Core Tables

| Table | Description |
|-------|-------------|
| `users` | User accounts and authentication |
| `venues` | Physical locations containing courts |
| `courts` | Individual courts within venues |
| `bookings` | Booking records and status |
| `payments` | Payment transactions |
| `email_logs` | Email notification audit trail |

See [Technical Design](TECHNICAL_DESIGN.md) for detailed schema information.

## 🔑 Authentication

The system uses JWT (JSON Web Tokens) for authentication:

### Register User
```bash
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Password@123",
  "fullName": "John Doe",
  "phoneNumber": "+60 12-345-6789"
}
```

### Login
```bash
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Password@123"
}
```

### Use Token
```bash
Authorization: Bearer <your-jwt-token>
```

## 📖 API Endpoints

### Court Search & Availability
- `GET /api/v1/courts/search` - Search courts
- `GET /api/v1/courts/{courtId}/availability` - Get available slots
- `GET /api/v1/courts/{courtId}` - Get court details

### Booking Operations
- `POST /api/v1/bookings` - Create booking
- `GET /api/v1/bookings/{bookingId}` - Get booking details
- `PUT /api/v1/bookings/{bookingId}/cancel` - Cancel booking

### Payment Operations
- `POST /api/v1/payments/initiate` - Initiate payment
- `GET /api/v1/payments/{paymentId}` - Get payment status

See [API Documentation](API_DOCUMENTATION.md) for complete API reference.

## 🏢 Business Rules

1. **2-Week Advance Booking**: Bookings can be made up to 14 days in advance
2. **50% Cancellation Fee**: Cancellations incur a 50% non-refundable fee
3. **Operating Hours**: 8:00 AM - 10:00 PM daily
4. **Pricing**: RM10/hour (weekday), RM15/hour (weekend)
5. **Double-Booking Prevention**: Redis distributed locking ensures no double-booking

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Run with TestContainers
```bash
mvn test -Dspring.profiles.active=testcontainers
```

## 🔧 Development

### Code Structure
```
com.badminton.booking
├── config/          - Configuration classes
├── controller/      - REST controllers
├── service/         - Business logic
├── repository/      - Data access layer
├── model/           - JPA entities
├── dto/             - Data transfer objects
├── exception/       - Custom exceptions
├── queue/           - Message queue handlers
├── cache/           - Caching services
├── security/        - Security configuration
└── util/            - Utility classes
```

### Environment Profiles

- **dev**: Local development with DEBUG logging
- **staging**: Pre-production environment
- **prod**: Production environment

### Database Migrations

```bash
# Create new migration
mvn flyway:info

# Migrate to latest version
mvn flyway:migrate

# Clean database (dev only)
mvn flyway:clean
```

## 🐳 Docker Services

| Service | Port | Description |
|---------|------|-------------|
| PostgreSQL | 5432 | Database |
| Redis | 6379 | Cache |
| RabbitMQ | 5672, 15672 | Message Queue |
| pgAdmin | 5050 | Database UI |
| Redis Commander | 8081 | Redis UI |
| MailHog | 1025, 8025 | Email Testing |

## 🔒 Security Features

- JWT token-based authentication
- Password hashing with BCrypt
- Input validation and sanitization
- SQL injection prevention
- CORS configuration
- Rate limiting (configurable)

## 📊 Monitoring & Logging

- **Spring Boot Actuator**: Health checks, metrics
- **Application Logs**: Structured logging with correlation IDs
- **RabbitMQ Management**: Queue monitoring
- **Redis Monitoring**: Cache performance

## 🚀 Deployment

### Build for Production
```bash
mvn clean package -Pprod
```

### Run Docker Container
```bash
docker build -t badminton-booking-system .
docker run -p 8080:8080 badminton-booking-system
```

### Environment Variables
Set the following environment variables for production:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `RABBITMQ_HOST`, `RABBITMQ_PORT`
- `JWT_SECRET`
- `TNG_API_KEY`, `TNG_MERCHANT_ID`

## 🐛 Troubleshooting

### Lombok Not Working
If you encounter compilation errors related to Lombok:
1. Ensure Java 21 is being used: `java -version`
2. Check Maven version: `mvn -version`
3. Clean and rebuild: `mvn clean install`
4. For IntelliJ: Enable annotation processing in settings

### Database Connection Issues
1. Ensure PostgreSQL is running: `docker-compose ps`
2. Check connection settings in `.env`
3. Verify database exists: `docker exec -it badminton-booking-postgres psql -U postgres -c \l`

### Redis Connection Issues
1. Check Redis status: `docker-compose ps redis`
2. Test connection: `redis-cli -h localhost -p 6379 ping`

### RabbitMQ Connection Issues
1. Check RabbitMQ status: `docker-compose ps rabbitmq`
2. Verify credentials in `.env`
3. Check management UI: `http://localhost:15672`

## 📝 License

[Add your license information here]

## 👥 Team

[Add team member information here]

## 📞 Support

For support and questions:
- Email: support@badmintonbooking.com
- Issues: [GitHub Issues link]
- Documentation: [Documentation link]

---

**Note**: This project is currently under active development. Some features may be subject to change.