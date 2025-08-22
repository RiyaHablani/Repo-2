# Comprehensive Viva Questions - Library Management System

## Overview
This document contains detailed viva questions covering all aspects of the Library Management System project, organized by milestones and technical domains. These questions test both theoretical understanding and practical implementation knowledge.

---

## **MILESTONE 1: Foundation, User Management, and Authentication**

### **Spring Boot Fundamentals**

1. **Q:** Explain the purpose of the `@SpringBootApplication` annotation in your main class.
   **Expected Answer:** It's a composite annotation combining `@Configuration`, `@EnableAutoConfiguration`, and `@ComponentScan`. It marks the class as a configuration source, enables Spring Boot's auto-configuration mechanism, and enables component scanning to find and register Spring beans.

2. **Q:** Why did you use `@EnableScheduling` in your main application class?
   **Expected Answer:** To enable Spring's scheduled task execution capability, which is essential for the notification system that sends overdue reminders and due date notifications using `@Scheduled` methods.

3. **Q:** What is the difference between using Spring Boot profiles and why did you configure them?
   **Expected Answer:** Profiles allow different configurations for different environments (development, testing, production). We use `application-local.properties` for development with local database settings and environment variables for production security.

### **Database Design and JPA**

4. **Q:** Explain the relationship between your `User` entity and the `users` table in the database.
   **Expected Answer:** The `@Entity` annotation maps the class to the database table, `@Table(name = "users")` specifies the table name, and each field with `@Column` maps to database columns with specific constraints like `nullable = false` and `unique = true`.

5. **Q:** Why did you choose `GenerationType.IDENTITY` for ID generation?
   **Expected Answer:** It uses the database's auto-increment feature, which is efficient for single-database applications and ensures unique IDs are generated at the database level, preventing conflicts.

6. **Q:** What is the purpose of implementing `UserDetails` interface in your `User` entity?
   **Expected Answer:** It integrates the User entity with Spring Security, providing methods like `getAuthorities()`, `getUsername()`, and account status methods that Spring Security uses for authentication and authorization.

### **Security Implementation**

7. **Q:** Explain your JWT authentication flow from login to accessing protected resources.
   **Expected Answer:** 
   - User submits credentials to `/api/auth/login`
   - System validates credentials using `PasswordEncoder.matches()`
   - If valid, `JwtUtil` generates a signed JWT token
   - Client includes token in Authorization header as "Bearer {token}"
   - `JwtAuthenticationFilter` intercepts requests, validates token, and sets `SecurityContext`
   - Protected resources are accessed with authenticated context

8. **Q:** Why did you disable CSRF protection in your security configuration?
   **Expected Answer:** CSRF protection is designed for session-based authentication with cookies. Since we use stateless JWT authentication where tokens are sent in headers (not cookies), CSRF attacks are not possible, so we can safely disable it.

9. **Q:** Explain the role hierarchy in your `Role` enum and how it's used for authorization.
   **Expected Answer:** Roles are ordered by privilege level: MEMBER (0), LIBRARIAN (1), ADMIN (2). The `hasRole()` method uses ordinal comparison (`currentRole.ordinal() >= requiredRole.ordinal()`) to implement hierarchical access where higher roles inherit lower role permissions.

### **Password Security**

10. **Q:** Why did you use BCrypt for password hashing and what are its advantages?
    **Expected Answer:** BCrypt is a slow, adaptive hashing function that includes salt generation and configurable cost factor. It's resistant to rainbow table attacks, and the cost factor can be increased as hardware improves, making it future-proof against brute force attacks.

---

## **MILESTONE 2: Book Catalog & RBAC**

### **Entity Design and Business Logic**

11. **Q:** Explain the significance of the `barcode` field in your `Book` entity and how it's used in the system.
    **Expected Answer:** The barcode is a unique, library-specific identifier that enables quick book scanning during borrowing/returning. It's marked as `@NotBlank` and `unique = true` to ensure every physical book copy can be uniquely identified by staff at checkout counters.

12. **Q:** What is the difference between `isbn` and `barcode` in your book management system?
    **Expected Answer:** ISBN is a global standard identifier for book editions (optional for older books), while barcode is a library-specific unique identifier for physical book copies. Multiple copies of the same book share an ISBN but have different barcodes.

13. **Q:** How does the `isBorrowable` flag work and when would it be set to false?
    **Expected Answer:** It controls whether a book can be borrowed. Set to false for reference books that must stay in the library, damaged books under repair, rare collections, or books temporarily removed from circulation.

### **Role-Based Access Control (RBAC)**

14. **Q:** Explain how `@PreAuthorize` annotations work in your controllers and give examples.
    **Expected Answer:** `@PreAuthorize` is evaluated before method execution. For example, `@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")` on book creation ensures only librarians and admins can add books. Spring Security checks the current user's authorities against the expression.

15. **Q:** Describe the three-tier authorization approach in your book management system.
    **Expected Answer:**
    - **Controller Level:** `@PreAuthorize` annotations prevent unauthorized access
    - **Service Level:** `hasRole()` method validates user permissions in business logic
    - **Method Level:** Fine-grained control over specific operations with custom authorization checks

16. **Q:** What operations can each role perform in the book catalog system?
    **Expected Answer:**
    - **MEMBER:** Search, view, and filter books
    - **LIBRARIAN:** All MEMBER operations plus create, update, delete books, manage inventory
    - **ADMIN:** All LIBRARIAN operations plus system-wide management and advanced reporting

### **Advanced Querying and Pagination**

17. **Q:** Explain your pagination implementation and why it's necessary.
    **Expected Answer:** We use Spring Data's `Pageable` interface with `Page<T>` return types. Pagination is essential for performance - loading thousands of books at once would be slow and memory-intensive. Our `PaginatedResponse<T>` wrapper includes navigation metadata like total pages, current page, and has next/previous flags.

18. **Q:** How does your dynamic filtering system work in the book repository?
    **Expected Answer:** We use JPQL queries with conditional logic: `(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))`. This makes parameters optional - if a filter is null, that condition is ignored, allowing flexible multi-criteria searches.

19. **Q:** Explain the performance optimizations you implemented for book searches.
    **Expected Answer:**
    - Database indexes on `barcode`, `title`, `author`, `availability_status`
    - Lazy loading with `FetchType.LAZY` for relationships
    - Efficient JPQL queries using database-specific optimizations
    - Repository-level caching for frequently accessed data

---

## **MILESTONE 3: Borrowing Transactions & Data Integrity**

### **Transaction Management**

20. **Q:** Explain the `@Transactional` annotation in your borrowing service and why it's crucial.
    **Expected Answer:** It ensures all operations within a method execute as a single atomic transaction. In book borrowing, we update book status, create transaction record, and update user statistics - if any step fails, all changes are rolled back to maintain data consistency.

21. **Q:** Describe the multi-layer validation in your book borrowing process.
    **Expected Answer:**
    - **Book-Level:** Check if book is borrowable and available
    - **User-Level:** Prevent duplicate borrowing of same book, check borrowing limits
    - **System-Level:** Validate business rules and real-time constraints

22. **Q:** How do you prevent a user from borrowing the same book twice?
    **Expected Answer:** We query `BorrowingTransactionRepository.findByUserIdAndBookIdAndStatusIn()` with active statuses (BORROWED, OVERDUE). If a record exists, we throw `BookAlreadyBorrowedException` to prevent duplicate borrowing.

### **Business Rule Enforcement**

23. **Q:** Explain your late fee calculation system and when it's applied.
    **Expected Answer:** Late fees are calculated using `ChronoUnit.DAYS.between(dueDate, returnDate)` multiplied by `DAILY_LATE_FEE` ($1.00). Applied automatically during book return if `returnDate > dueDate`, and stored in the transaction record for audit purposes.

24. **Q:** How does your system handle borrowing limits per user?
    **Expected Answer:** Each user has a `maxBooksAllowed` field (default 5). During borrowing, we count active borrowings using `countActiveBorrowingsByUserId()` and throw `BorrowingLimitExceededException` if the limit would be exceeded.

25. **Q:** Describe the book status lifecycle in your system.
    **Expected Answer:**
    ```
    AVAILABLE → BORROWED (when borrowed)
    BORROWED → AVAILABLE (when returned)
    BORROWED → OVERDUE (automatic when past due)
    OVERDUE → AVAILABLE (when returned late)
    ANY → MAINTENANCE (when needs repair)
    ```

### **Data Integrity and Constraints**

26. **Q:** What database constraints ensure data integrity in your borrowing system?
    **Expected Answer:**
    - Foreign key constraints prevent orphaned records
    - Check constraints: `due_date > borrowed_at`, `late_fee >= 0`
    - Unique constraints on book barcodes and user emails
    - Not-null constraints on required fields

27. **Q:** How do you handle overdue detection and what automation is involved?
    **Expected Answer:** The `@PreUpdate` hook in `BorrowingTransaction` automatically sets `isOverdue = true` when due date passes. Scheduled jobs query overdue transactions daily and trigger notification systems.

---

## **MILESTONE 4: Auditing & Notifications**

### **Audit Trail System**

28. **Q:** Explain your comprehensive audit logging strategy and what events are captured.
    **Expected Answer:** We log all major operations: user registration, book CRUD operations, borrowing transactions, role changes. Each audit entry includes user context, action description, entity details, timestamp, IP address, and user agent for complete traceability.

29. **Q:** How do you handle sensitive data in audit logs?
    **Expected Answer:** The `containsSensitiveData()` method detects sensitive fields (password, email, phone). If found, the details JSON is encrypted using `EncryptionUtil` before storage, and the `isEncrypted` flag is set to true.

30. **Q:** Describe your audit log querying capabilities and why they're important.
    **Expected Answer:** We provide multiple query methods: by user, by entity type/ID, by action, by date range. This supports compliance requirements, security investigations, and operational troubleshooting by allowing admins to trace all activities.

### **Notification System**

31. **Q:** Explain your multi-channel notification system and its scheduling.
    **Expected Answer:** We use `@Scheduled` annotations for automated notifications:
    - Daily at 9 AM: Overdue book notifications (email + SMS)
    - Daily at 10 AM: Due date reminders (email only)
    - Weekly: Book suggestions for inactive users
    Each notification tracks delivery status and retry logic.

32. **Q:** How does your reminder system prevent spam and track communication?
    **Expected Answer:** We track `reminderSentCount` and `lastReminderSent` timestamp. Maximum 3 reminders per transaction, with minimum 24-hour intervals between reminders. Failed notifications are marked for retry with exponential backoff.

33. **Q:** Describe the notification delivery flow and error handling.
    **Expected Answer:**
    1. Scheduled job identifies eligible transactions
    2. Create notification record with PENDING status
    3. Attempt email delivery, update status to SENT/FAILED
    4. If SMS enabled and phone available, attempt SMS delivery
    5. Log delivery attempts and outcomes for audit trail

### **Advanced API Features**

34. **Q:** How does your advanced pagination system work across different endpoints?
    **Expected Answer:** All list endpoints support:
    - `page` (0-based page number)
    - `size` (items per page)
    - `sortBy` (field name for sorting)
    - `sortDirection` (asc/desc)
    Results include navigation metadata: total elements, total pages, has next/previous flags.

35. **Q:** Explain your dynamic filtering implementation and null-safe querying.
    **Expected Answer:** JPQL queries use conditional logic like `(:param IS NULL OR field LIKE '%:param%')`. This makes all filter parameters optional - null parameters are ignored, enabling flexible searches without multiple query methods.

---

## **MILESTONE 5: Reporting & Security Hardening**

### **Structured Logging and Monitoring**

36. **Q:** Explain your structured logging implementation and its benefits.
    **Expected Answer:** We use Logback with `LoggingEventCompositeJsonEncoder` to produce JSON-formatted logs including timestamp, log level, logger name, message, MDC, and stack traces. This format is easily parsed by log management tools like ELK Stack or Splunk.

37. **Q:** How does your system health monitoring work and what metrics are collected?
    **Expected Answer:** Spring Boot Actuator provides health endpoints exposing:
    - Memory usage (heap/non-heap)
    - Database connection status and record counts
    - Custom metrics (active borrowings, overdue items, uptime)
    - Application status and version information

38. **Q:** Describe your log rotation and retention strategy.
    **Expected Answer:** Logback configuration includes time-based rolling policy:
    - Daily rotation with pattern `huspark-application.%d{yyyy-MM-dd}.%i.log`
    - Maximum 100MB per file before size-based rolling
    - 30-day retention period for compliance
    - Automatic compression of old log files

### **Data Masking and PII Protection**

39. **Q:** Explain your data masking strategy and when it's applied.
    **Expected Answer:** `DataMaskingUtil` provides role-based masking:
    - Email: `jane.doe@example.com` → `j***e@example.com`
    - Phone: `+1-555-123-4567` → `***-***-4567`
    - Names: `John Doe` → `J*** D**`
    Applied in logs, API responses based on requester's role, and overdue reports.

40. **Q:** How do you protect PII in different contexts (logs, API responses, reports)?
    **Expected Answer:**
    - **Logs:** Automatic masking using `DataMaskingUtil.maskEmail()` for all user identifiers
    - **API Responses:** Role-based masking where members see masked data, librarians see full data
    - **Reports:** Overdue reports mask user information for privacy compliance

### **Encryption and Security**

41. **Q:** Describe your encryption implementation for sensitive audit data.
    **Expected Answer:** We use AES encryption with SHA-256 key derivation. Sensitive audit details are automatically detected and encrypted before storage. The `isEncrypted` flag indicates which records need decryption for authorized access.

42. **Q:** What security headers and configurations have you implemented?
    **Expected Answer:**
    - HSTS (HTTP Strict Transport Security) with 1-year max age
    - X-Frame-Options: DENY (prevents clickjacking)
    - Content-Type-Options: nosniff (prevents MIME sniffing)
    - CORS configuration for controlled cross-origin access

### **Reporting and Analytics**

43. **Q:** Explain your most borrowed books report and its implementation.
    **Expected Answer:** Uses a complex JPQL query joining `BorrowingTransaction` and `Book` entities, grouping by book details and counting transactions. Results are sorted by borrow count descending and returned as `MostBorrowedBookReport` DTOs.

44. **Q:** How does your overdue items reporting work while protecting user privacy?
    **Expected Answer:** Queries transactions with `status = BORROWED` and `due_date < now()`. User information is automatically masked in the response DTOs using `DataMaskingUtil` to protect PII while providing necessary operational information.

---

## **TECHNICAL ARCHITECTURE QUESTIONS**

### **Design Patterns and Architecture**

45. **Q:** Explain the layered architecture of your application and the responsibility of each layer.
    **Expected Answer:**
    - **Presentation Layer:** Controllers handle HTTP requests/responses, validation, and security
    - **Business Layer:** Services contain business logic, transaction management, and rule enforcement
    - **Data Access Layer:** Repositories handle database operations and custom queries
    - **Persistence Layer:** Entities map to database tables with constraints and relationships

46. **Q:** How does dependency injection work in your application and what are its benefits?
    **Expected Answer:** Spring's IoC container manages bean lifecycle. We use `@RequiredArgsConstructor` with final fields for constructor injection. Benefits: loose coupling, easier testing, improved modularity, and automatic dependency resolution.

47. **Q:** Describe the DTO pattern usage in your application and why it's important.
    **Expected Answer:** DTOs separate internal entity structure from API contracts, provide validation boundaries, enable data masking, prevent over-posting attacks, and allow API evolution without changing internal models.

### **Performance and Scalability**

48. **Q:** What performance optimizations have you implemented?
    **Expected Answer:**
    - Database indexing on frequently queried fields
    - Lazy loading for entity relationships
    - Efficient pagination to handle large datasets
    - Query optimization using custom JPQL
    - Repository-level caching for static data

49. **Q:** How would you scale this application for high user load?
    **Expected Answer:**
    - Stateless design enables horizontal scaling
    - Database connection pooling optimization
    - Implement caching layer (Redis)
    - Load balancing across multiple instances
    - Microservices architecture for component isolation

### **Testing and Quality Assurance**

50. **Q:** Describe your testing strategy across different layers.
    **Expected Answer:**
    - **Unit Tests:** Service layer business logic with mocked dependencies
    - **Integration Tests:** Repository layer with test database
    - **Controller Tests:** REST endpoints with MockMvc
    - **End-to-End Tests:** Full application context testing

### **Security Best Practices**

51. **Q:** What security vulnerabilities does your application address and how?
    **Expected Answer:**
    - **SQL Injection:** Parameterized queries with JPA
    - **XSS:** Input validation and output encoding
    - **CSRF:** Disabled for stateless JWT API
    - **Session Fixation:** Stateless architecture
    - **Brute Force:** Account lockout (could be enhanced)
    - **Data Exposure:** Role-based data masking

### **Database Design and Optimization**

52. **Q:** Explain your database indexing strategy and its impact on performance.
    **Expected Answer:**
    - Primary key indexes for fast lookups
    - Unique indexes on email and barcode for constraint enforcement
    - Composite indexes on frequently queried combinations (user_id, status)
    - Query optimization using EXPLAIN plans

53. **Q:** How do you ensure data consistency across multiple table updates?
    **Expected Answer:** 
    - `@Transactional` annotations ensure atomicity
    - Foreign key constraints prevent orphaned records
    - Database-level check constraints enforce business rules
    - Optimistic locking prevents concurrent modification issues

---

## **PROBLEM-SOLVING AND EDGE CASES**

### **Scenario-Based Questions**

54. **Q:** A user reports they can't borrow a book that shows as available in the catalog. How would you debug this?
    **Expected Answer:**
    1. Check if book is marked as `isBorrowable = false`
    2. Verify user hasn't exceeded `maxBooksAllowed` limit
    3. Check for existing active borrowing of the same book
    4. Verify user has MEMBER+ role permissions
    5. Check audit logs for recent book status changes

55. **Q:** The system shows incorrect overdue counts. How would you investigate and fix this?
    **Expected Answer:**
    1. Query database directly to count actual overdue transactions
    2. Check `@PreUpdate` hooks are firing correctly
    3. Verify scheduled jobs are running and updating counts
    4. Check for timezone issues in date comparisons
    5. Review audit logs for manual status changes

56. **Q:** How would you handle a situation where sensitive data appears in log files?
    **Expected Answer:**
    1. Immediately stop logging sensitive data
    2. Implement emergency log rotation to create new files
    3. Secure existing log files and limit access
    4. Enhance `DataMaskingUtil` to catch missed sensitive fields
    5. Conduct security review and update logging practices

### **Future Enhancements**

57. **Q:** How would you implement a book reservation system?
    **Expected Answer:**
    - Add `RESERVED` status to `BookStatus` enum
    - Create `BookReservation` entity with user and expiration date
    - Implement reservation queue with priority logic
    - Add notification system for reservation availability
    - Update borrowing logic to check reservations

58. **Q:** How would you add multi-branch library support?
    **Expected Answer:**
    - Add `Branch` entity with location details
    - Modify `Book` entity to include branch reference
    - Update search/filtering to include branch criteria
    - Implement inter-branch transfer functionality
    - Modify reporting to support branch-specific analytics

---

## **VIVA PREPARATION TIPS**

### **Key Areas to Review**
1. **Spring Boot Configuration** - Annotations, auto-configuration, profiles
2. **Spring Security** - JWT implementation, authorization, filters
3. **JPA/Hibernate** - Entity mapping, relationships, lifecycle callbacks
4. **Database Design** - Constraints, indexes, transaction management
5. **Business Logic** - Borrowing rules, validation, error handling
6. **Architecture Patterns** - Layered architecture, dependency injection, DTOs

### **Demo Scenarios to Prepare**
1. **User Registration and Login Flow**
2. **Book Search and Filtering**
3. **Complete Borrowing Transaction**
4. **Overdue Detection and Notifications**
5. **Audit Trail Demonstration**
6. **System Health Monitoring**

### **Code Walkthrough Preparation**
- Be ready to explain any code section in detail
- Understand the business reasoning behind technical decisions
- Know the data flow through all layers
- Understand error handling and edge cases
- Be familiar with security implementation details

This comprehensive set of viva questions covers all aspects of your Library Management System project and will help you demonstrate both technical competence and business understanding during your evaluation.
