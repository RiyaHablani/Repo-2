# Comprehensive Library Management System Documentation

## Overview

This document provides a complete technical overview of the Library Management System implemented across five progressive milestones. Each milestone builds upon the previous one to create a production-ready, enterprise-grade library management solution with advanced security, monitoring, and reporting capabilities.

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                 CLIENT LAYER                                        │
├─────────────────────────────────────────────────────────────────────────────────────┤
│  Web Browser  │  Mobile App  │  API Clients  │  Swagger UI  │  Monitoring Tools   │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                         │ HTTPS/REST APIs
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              PRESENTATION LAYER                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│  AuthController  │  UserController  │  BookController  │  BorrowingController      │
│  AuditController │  ReportingController │ TestController │ ActuatorEndpoints        │
│  ├─ JWT Authentication                 ├─ Data Masking    ├─ RBAC Authorization   │
│  ├─ Input Validation                   ├─ Error Handling  ├─ Response Formatting  │
│  └─ OpenAPI Documentation              └─ Security Headers                        │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                         │ Service Calls
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              BUSINESS LOGIC LAYER                                  │
├─────────────────────────────────────────────────────────────────────────────────────┤
│  UserService     │  BookService     │  BorrowingService  │  AuditService          │
│  NotificationService │ ReportingService │ EmailService   │ SmsService             │
│  ├─ Business Rule Enforcement          ├─ Transaction Management                   │
│  ├─ Data Validation                    ├─ Audit Logging                           │
│  ├─ Role-Based Access Control          ├─ Notification Processing                 │
│  └─ Encryption/Decryption              └─ Performance Monitoring                  │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                         │ Repository Calls
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                               DATA ACCESS LAYER                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│  UserRepository  │  BookRepository  │  BorrowingTransactionRepository              │
│  AuditLogRepository │ NotificationRepository │ Custom Query Methods               │
│  ├─ JPA/Hibernate ORM                 ├─ Dynamic Query Generation                 │
│  ├─ Database Connection Pooling       ├─ Transaction Management                   │
│  ├─ Caching Strategy                  ├─ Performance Optimization                │
│  └─ Index Management                  └─ Data Integrity Enforcement              │
└─────────────────────────────────────────────────────────────────────────────────────┘
                                         │ SQL/Database Operations
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                               PERSISTENCE LAYER                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                MySQL Database                                      │
│  ├─ User Table (Authentication & Profile Data)                                    │
│  ├─ Books Table (Catalog Management)                                              │
│  ├─ Borrowing_Transactions Table (Transaction History)                            │
│  ├─ Audit_Logs Table (Security & Compliance)                                      │
│  ├─ Notifications Table (Communication Tracking)                                   │
│  ├─ Indexes & Constraints (Performance & Data Integrity)                          │
│  └─ Backup & Recovery (Data Protection)                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

## Milestone Summary

### Milestone 1: Foundation, User Management, and Authentication
**Difficulty: Easy/Medium**

**Key Implementations:**
- Spring Boot project setup with comprehensive dependencies
- JWT-based authentication system with stateless security
- User entity with role-based access control (MEMBER, LIBRARIAN, ADMIN)
- BCrypt password hashing with configurable cost factor
- Swagger/OpenAPI documentation integration
- Global exception handling and input validation

**Security Features:**
- Stateless JWT authentication
- Password encryption with BCrypt
- Role hierarchical access control
- Input validation with JSR-303 annotations
- Environment-based configuration for sensitive data

**Technical Highlights:**
- Spring Security configuration with JWT filter
- RESTful API design with proper HTTP status codes
- Data Transfer Objects (DTOs) for API contract definition
- Comprehensive error handling with custom exceptions

---

### Milestone 2: Book Catalog & RBAC
**Difficulty: Medium**

**Key Implementations:**
- Book entity design with barcode-based quick search
- Advanced Role-Based Access Control (RBAC) enforcement
- Multi-field search and filtering capabilities
- Pagination support for all list endpoints
- Dynamic query generation with Spring Data JPA

**RBAC Implementation:**
- **MEMBERS**: Search, view, and filter books
- **LIBRARIANS**: Full CRUD operations on book catalog
- **ADMINS**: Complete administrative access with audit capabilities

**Technical Highlights:**
- @PreAuthorize annotations for method-level security
- Custom repository queries with dynamic filtering
- Performance-optimized database indexes
- Business rule enforcement at multiple layers

---

### Milestone 3: Borrowing Transactions & Data Integrity
**Difficulty: High**

**Key Implementations:**
- Complex borrowing transaction system with state management
- Multi-layer validation (book availability, user limits, duplicate prevention)
- Automatic late fee calculation with configurable rates
- Overdue detection and reminder system
- Data integrity enforcement through database constraints

**Business Rules Enforced:**
- Maximum borrowing limits per user
- Prevention of duplicate borrowing
- Automatic book status updates
- Late fee calculation and tracking
- Reminder system with escalation

**Technical Highlights:**
- @Transactional operations ensuring ACID properties
- Complex repository queries for analytics
- Automatic timestamp management
- State transition logic with enumeration

---

### Milestone 4: Auditing & Notifications
**Difficulty: High**

**Key Implementations:**
- Comprehensive audit trail system with encryption
- Multi-channel notification system (Email, SMS)
- Scheduled background jobs for proactive notifications
- Advanced API querying with pagination and filtering
- Sensitive data detection and automatic encryption

**Audit System Features:**
- Automatic audit logging for all major operations
- Sensitive data encryption in audit logs
- User context tracking (IP address, user agent)
- Comprehensive search and filtering capabilities

**Notification System Features:**
- Scheduled overdue book notifications
- Due date reminders
- Inactive user suggestions
- Multi-channel delivery (email and SMS)
- Delivery status tracking and retry logic

---

### Milestone 5: Reporting & Security Hardening
**Difficulty: Medium/High**

**Key Implementations:**
- Production-grade structured logging with JSON format
- Spring Boot Actuator for health monitoring and metrics
- Advanced reporting system with analytics
- Response data masking for PII protection
- AES encryption for sensitive data at rest

**Security Hardening Features:**
- Data masking based on user roles and permissions
- AES-256 encryption for sensitive audit data
- Security headers (HSTS, X-Frame-Options, etc.)
- CORS configuration for cross-origin security
- Sensitive data filtering in logs

**Monitoring & Reporting:**
- JSON-structured logging for log management tools
- Custom health indicators and metrics
- System performance monitoring
- Most borrowed books analytics
- Overdue items reporting with data masking

## Database Schema Overview

### Core Tables

#### Users Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('MEMBER', 'LIBRARIAN', 'ADMIN') DEFAULT 'MEMBER',
    phone VARCHAR(20),
    address TEXT,
    max_books_allowed INT DEFAULT 5,
    total_books_borrowed INT DEFAULT 0,
    overdue_count INT DEFAULT 0,
    last_borrowing_date DATETIME,
    
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
);
```

#### Books Table
```sql
CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    barcode VARCHAR(50) UNIQUE NOT NULL,
    availability_status ENUM('AVAILABLE', 'BORROWED', 'RESERVED', 'MAINTENANCE', 'LOST') DEFAULT 'AVAILABLE',
    description TEXT,
    publication_year INT,
    publisher VARCHAR(255),
    genre VARCHAR(100),
    max_borrowing_days INT DEFAULT 14,
    is_borrowable BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    
    INDEX idx_book_barcode (barcode),
    INDEX idx_book_status (availability_status),
    INDEX idx_book_title (title),
    INDEX idx_book_author (author)
);
```

#### Borrowing Transactions Table
```sql
CREATE TABLE borrowing_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrowed_at DATETIME NOT NULL,
    due_date DATETIME NOT NULL,
    returned_at DATETIME,
    status ENUM('BORROWED', 'RETURNED', 'OVERDUE', 'LOST', 'RENEWED') DEFAULT 'BORROWED',
    late_fee DECIMAL(10,2) DEFAULT 0.00,
    is_overdue BOOLEAN DEFAULT FALSE,
    reminder_sent_count INT DEFAULT 0,
    last_reminder_sent DATETIME,
    notes TEXT,
    
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (book_id) REFERENCES books(id),
    INDEX idx_borrowing_user_status (user_id, status),
    INDEX idx_borrowing_due_date (due_date),
    INDEX idx_active_borrowings (user_id, book_id, status)
);
```

#### Audit Logs Table
```sql
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    user_email VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    description TEXT,
    details TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    timestamp DATETIME NOT NULL,
    is_encrypted BOOLEAN DEFAULT FALSE,
    
    INDEX idx_audit_user_id (user_id),
    INDEX idx_audit_timestamp (timestamp),
    INDEX idx_audit_action (action)
);
```

#### Notifications Table
```sql
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT,
    transaction_id BIGINT,
    type ENUM('OVERDUE_BOOK', 'DUE_DATE_REMINDER', 'BOOK_RETURNED', 'BOOK_BORROWED', 'SYSTEM_MAINTENANCE', 'BOOK_SUGGESTION'),
    message TEXT NOT NULL,
    sent_at DATETIME,
    delivery_status ENUM('PENDING', 'SENT', 'FAILED', 'DELIVERED') DEFAULT 'PENDING',
    delivery_method ENUM('EMAIL', 'SMS', 'BOTH') NOT NULL,
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(20),
    created_at DATETIME NOT NULL,
    
    INDEX idx_notification_user (user_id),
    INDEX idx_notification_status (delivery_status)
);
```

## API Documentation

### Authentication Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | User authentication | Public |

### User Management Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| GET | `/api/users` | List users (paginated) | LIBRARIAN+ |
| GET | `/api/users/{id}` | Get user details | MEMBER+ |
| PUT | `/api/users/{id}/role` | Update user role | ADMIN |
| GET | `/api/users/filter` | Advanced user filtering | LIBRARIAN+ |

### Book Management Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| GET | `/api/books` | List books (paginated) | MEMBER+ |
| GET | `/api/books/{id}` | Get book details | MEMBER+ |
| GET | `/api/books/search` | Search books | MEMBER+ |
| GET | `/api/books/barcode/{barcode}` | Find by barcode | MEMBER+ |
| POST | `/api/books` | Create book | LIBRARIAN+ |
| PUT | `/api/books/{id}` | Update book | LIBRARIAN+ |
| DELETE | `/api/books/{id}` | Delete book | LIBRARIAN+ |

### Borrowing Management Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| POST | `/api/borrowing/borrow` | Borrow book | MEMBER+ |
| POST | `/api/borrowing/return/{bookId}` | Return book | MEMBER+ |
| GET | `/api/borrowing/history` | User's borrowing history | MEMBER+ |
| GET | `/api/borrowing/current` | Current borrowings | MEMBER+ |
| GET | `/api/borrowing/overdue` | Overdue transactions | LIBRARIAN+ |
| POST | `/api/borrowing/reminders/{id}/send` | Send reminder | LIBRARIAN+ |

### Reporting Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| GET | `/api/reports/most-borrowed` | Most borrowed books | LIBRARIAN+ |
| GET | `/api/reports/overdue-items` | Overdue items report | LIBRARIAN+ |
| GET | `/api/reports/system-health` | System health status | ADMIN |
| GET | `/api/reports/borrowing-stats` | Borrowing statistics | LIBRARIAN+ |

### Audit Endpoints
| Method | Endpoint | Description | Access Level |
|--------|----------|-------------|--------------|
| GET | `/api/audit/logs` | Audit log search | ADMIN |
| GET | `/api/audit/users/{id}` | User activity logs | ADMIN |
| GET | `/api/audit/entities/{type}/{id}` | Entity audit trail | ADMIN |

## Security Implementation

### Authentication & Authorization
- JWT-based stateless authentication
- Role-based access control with hierarchical permissions
- Method-level security with @PreAuthorize annotations
- Session management and concurrent session control

### Data Protection
- BCrypt password hashing with configurable cost factor
- AES-256 encryption for sensitive audit data
- PII data masking in API responses based on user roles
- Sensitive data detection and automatic encryption

### Security Headers
- HTTP Strict Transport Security (HSTS)
- X-Frame-Options for clickjacking prevention
- Content-Type-Options for MIME sniffing prevention
- CORS configuration for cross-origin requests

### Input Validation & Sanitization
- JSR-303 bean validation for all input data
- SQL injection prevention through parameterized queries
- XSS prevention through proper encoding
- File upload restrictions and validation

## Monitoring & Observability

### Logging
- Structured JSON logging for log management tools
- Sensitive data filtering to prevent credential exposure
- Log rotation and retention policies
- Contextual logging with MDC (Mapped Diagnostic Context)

### Health Monitoring
- Spring Boot Actuator endpoints for health checks
- Custom health indicators for database connectivity
- JVM metrics collection (memory, CPU, threads)
- Application-specific metrics (borrowing rates, overdue counts)

### Performance Monitoring
- Database query performance tracking
- API response time monitoring
- Memory usage and garbage collection metrics
- Custom business metrics (user activity, book popularity)

## Deployment Considerations

### Environment Configuration
- Environment-specific property files
- Secret management for sensitive configuration
- Database connection pooling optimization
- SSL/TLS configuration for HTTPS

### Scalability
- Stateless application design for horizontal scaling
- Database connection pooling and optimization
- Caching strategies for frequently accessed data
- Load balancing considerations

### Backup & Recovery
- Database backup and restoration procedures
- Audit log retention and archival
- Disaster recovery planning
- Data migration strategies

## Business Rules Summary

### User Management
- Default role assignment (MEMBER)
- Unique email addresses required
- Maximum borrowing limits per user (configurable)
- User activity tracking and statistics

### Book Management
- Unique barcode requirement for physical tracking
- ISBN uniqueness for catalog integrity
- Availability status management
- Non-borrowable book designation for reference materials

### Borrowing System
- Maximum borrowing period (configurable per book)
- Late fee calculation ($1/day default)
- Overdue detection and notification
- Prevention of duplicate borrowing
- Automatic status updates

### Audit & Compliance
- Complete audit trail for all operations
- Sensitive data encryption in audit logs
- User action tracking with context
- Retention policies for audit data

## Future Enhancement Opportunities

### Technical Improvements
- Microservices architecture migration
- Event-driven architecture with message queues
- Advanced caching with Redis
- API rate limiting and throttling
- Real-time notifications with WebSockets

### Feature Enhancements
- Book reservation system
- Multi-branch library support
- Digital book management
- Integration with external book databases
- Mobile application development

### Analytics & Intelligence
- Machine learning for book recommendations
- Predictive analytics for demand forecasting
- Advanced reporting and dashboard
- Business intelligence integration
- User behavior analytics

This comprehensive library management system provides a solid foundation for modern library operations while maintaining high standards of security, performance, and maintainability.
