# Milestone 4: Auditing & Notifications - Comprehensive Documentation

## Overview

This milestone implements comprehensive auditing capabilities and intelligent notification systems that ensure accountability, traceability, and proactive communication. The system provides advanced API querying features, maintains detailed audit trails for security and compliance, and delivers timely notifications to users through multiple channels.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                          │
├─────────────────────────────────────────────────────────────────┤
│  Controllers with Advanced Pagination & Filtering              │
│  ├─ AuditController (Audit Log Access)                        │
│  ├─ BookController (Enhanced Pagination)                       │
│  ├─ UserController (Advanced Search)                           │
│  └─ BorrowingController (Complex Filtering)                    │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    BUSINESS LOGIC LAYER                        │
├─────────────────────────────────────────────────────────────────┤
│  Service Layer with Audit Integration                          │
│  ├─ AuditService (Comprehensive Logging)                       │
│  ├─ NotificationService (Multi-Channel Delivery)               │
│  ├─ Enhanced BookService (Audit-enabled Operations)            │
│  └─ User Services (Activity Monitoring)                        │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    SCHEDULED JOBS LAYER                        │
├─────────────────────────────────────────────────────────────────┤
│  Background Notification Processing                             │
│  ├─ Overdue Book Detection (@Scheduled)                        │
│  ├─ Due Date Reminder System                                   │
│  ├─ Inactive User Analysis                                      │
│  └─ System Health Monitoring                                   │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                           │
├─────────────────────────────────────────────────────────────────┤
│  Audit & Notification Entities                                 │
│  ├─ AuditLog (Encrypted Sensitive Data)                        │
│  ├─ Notification (Multi-Channel Tracking)                      │
│  ├─ Enhanced Repositories (Complex Queries)                    │
│  └─ Optimized Indexes (Performance Tuning)                     │
└─────────────────────────────────────────────────────────────────┘
```

## Task 4.1: Advanced API Querying

### Pagination, Searching, and Sorting Implementation

#### 4.1.1 Enhanced Pagination Framework

**PaginatedResponse Structure:**

```java
public class PaginatedResponse<T> {
    private List<T> content;           // Current page data
    private int page;                  // Current page number (0-based)
    private int size;                  // Page size
    private long totalElements;        // Total number of elements across all pages
    private int totalPages;            // Total number of pages
    private boolean hasNext;           // Navigation indicator
    private boolean hasPrevious;       // Navigation indicator
    private boolean first;             // First page indicator
    private boolean last;              // Last page indicator
    
    // Constructor and getters...
}
```

**Universal Pagination Controller Pattern:**

```java
// Book Controller with Advanced Pagination
@GetMapping
@PreAuthorize("hasRole('MEMBER') or hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<PaginatedResponse<BookResponse>> getAllBooks(
        @RequestParam(defaultValue = "0") int page,           // Page number (0-based)
        @RequestParam(defaultValue = "10") int size,          // Items per page
        @RequestParam(defaultValue = "title") String sortBy,  // Sort field
        @RequestParam(defaultValue = "asc") String sortDirection) { // Sort direction
    
    PaginatedResponse<BookResponse> books = bookService.getAllBooksPaginated(page, size, sortBy, sortDirection);
    return ResponseEntity.ok(books);
}

// User Controller with Enhanced Filtering
@GetMapping("/filter")
@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<PaginatedResponse<UserResponse>> filterUsers(
        @RequestParam(required = false) String name,         // Optional name filter
        @RequestParam(required = false) String email,        // Optional email filter
        @RequestParam(required = false) Role role,           // Optional role filter
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "name") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDirection) {
    
    PaginatedResponse<UserResponse> users = userService.getUsersWithFilters(
        name, email, role, page, size, sortBy, sortDirection);
    return ResponseEntity.ok(users);
}
```

#### 4.1.2 Dynamic Query Implementation

**Repository-Level Dynamic Filtering:**

```java
// UserRepository with Dynamic Filtering
@Query("SELECT u FROM User u WHERE " +
       "(:name IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
       "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
       "(:role IS NULL OR u.role = :role)")
Page<User> findUsersWithFilters(
        @Param("name") String name,
        @Param("email") String email,
        @Param("role") Role role,
        Pageable pageable);

// BookRepository with Multi-Field Search
@Query("SELECT b FROM Book b WHERE " +
       "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
       "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
       "(:genre IS NULL OR LOWER(b.genre) LIKE LOWER(CONCAT('%', :genre, '%'))) AND " +
       "(:status IS NULL OR b.availabilityStatus = :status) AND " +
       "(:publisher IS NULL OR LOWER(b.publisher) LIKE LOWER(CONCAT('%', :publisher, '%')))")
Page<Book> findBooksWithFilters(
        @Param("title") String title,
        @Param("author") String author,
        @Param("genre") String genre,
        @Param("status") BookStatus status,
        @Param("publisher") String publisher,
        Pageable pageable);
```

**Service-Level Pagination Conversion:**

```java
private PaginatedResponse<BookResponse> convertToPaginatedResponse(Page<Book> bookPage) {
    List<BookResponse> content = bookPage.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    
    return new PaginatedResponse<>(
        content,                        // Converted DTOs
        bookPage.getNumber(),           // Current page number
        bookPage.getSize(),             // Page size
        bookPage.getTotalElements(),    // Total elements across all pages
        bookPage.getTotalPages(),       // Total number of pages
        bookPage.hasNext(),             // Has next page
        bookPage.hasPrevious(),         // Has previous page
        bookPage.isFirst(),             // Is first page
        bookPage.isLast()               // Is last page
    );
}
```

#### 4.1.3 Advanced Sorting Implementation

**Multi-Field Sorting Support:**

```java
// Service Method with Advanced Sorting
public PaginatedResponse<BookResponse> getBooksWithAdvancedSorting(
        int page, int size, List<SortRequest> sortRequests) {
    
    // Build complex Sort object from multiple sort criteria
    Sort sort = Sort.unsorted();
    for (SortRequest sortRequest : sortRequests) {
        Sort.Direction direction = Sort.Direction.fromString(sortRequest.getDirection());
        sort = sort.and(Sort.by(direction, sortRequest.getField()));
    }
    
    Pageable pageable = PageRequest.of(page, size, sort);
    Page<Book> bookPage = bookRepository.findAll(pageable);
    
    return convertToPaginatedResponse(bookPage);
}

// SortRequest DTO for Complex Sorting
public class SortRequest {
    @NotBlank
    private String field;       // Field name to sort by
    
    @NotBlank
    private String direction;   // "asc" or "desc"
    
    // Constructors, getters, setters...
}
```

**Performance Optimization Strategies:**

1. **Index Strategy**: Database indexes on commonly sorted fields
2. **Query Optimization**: Use of database-specific optimizations
3. **Lazy Loading**: Efficient entity relationship loading
4. **Caching**: Repository-level caching for frequently accessed data

## Task 4.2: System Audit Trail

### Comprehensive Audit Logging Architecture

#### 4.2.1 AuditLog Entity Design

```java
@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                    // Primary key
    
    @Column(name = "user_id")
    private Long userId;                // User who performed the action
    
    @Column(name = "user_email")
    private String userEmail;           // User email for quick identification
    
    @Column(name = "action", nullable = false)
    private String action;              // Action type (e.g., "USER_REGISTRATION", "BOOK_CREATED")
    
    @Column(name = "entity_type")
    private String entityType;          // Entity affected (e.g., "USER", "BOOK", "BORROWING_TRANSACTION")
    
    @Column(name = "entity_id")
    private Long entityId;              // ID of the affected entity
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;         // Human-readable description
    
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;             // JSON string with detailed information (potentially encrypted)
    
    @Column(name = "ip_address")
    private String ipAddress;           // Client IP address
    
    @Column(name = "user_agent")
    private String userAgent;           // Client user agent
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;    // When the action occurred
    
    @Column(name = "is_encrypted")
    private boolean isEncrypted = false; // Whether the details field is encrypted
    
    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
```

**Database Schema with Performance Indexes:**

```sql
CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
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
    
    PRIMARY KEY (id),
    
    -- Performance Indexes
    INDEX idx_audit_user_id (user_id),
    INDEX idx_audit_user_email (user_email),
    INDEX idx_audit_action (action),
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_timestamp (timestamp),
    INDEX idx_audit_user_timestamp (user_id, timestamp DESC),
    
    -- Composite Indexes for Common Queries
    INDEX idx_audit_entity_timestamp (entity_type, entity_id, timestamp DESC),
    INDEX idx_audit_action_timestamp (action, timestamp DESC)
);
```

#### 4.2.2 AuditService Implementation

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final EncryptionUtil encryptionUtil;
    private final ObjectMapper objectMapper;

    // Core Audit Logging Method
    public void logAction(String action, String entityType, Long entityId, String description, Object details) {
        try {
            User currentUser = getCurrentUser();
            String detailsJson = objectMapper.writeValueAsString(details);
            
            // Automatic Sensitive Data Detection and Encryption
            boolean isEncrypted = containsSensitiveData(details);
            if (isEncrypted) {
                detailsJson = encryptionUtil.encrypt(detailsJson);
            }

            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(currentUser.getId());
            auditLog.setUserEmail(currentUser.getEmail());
            auditLog.setAction(action);
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setDescription(description);
            auditLog.setDetails(detailsJson);
            auditLog.setEncrypted(isEncrypted);
            auditLog.setIpAddress(getClientIpAddress());
            auditLog.setUserAgent(getUserAgent());

            auditLogRepository.save(auditLog);
            log.info("Audit log created: {} - {} - {}", action, entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
            // Never fail the main operation due to audit logging issues
        }
    }

    // Specialized Audit Methods for Different Operations
    public void logUserRegistration(User user) {
        Map<String, Object> details = Map.of(
            "userId", user.getId(),
            "email", user.getEmail(),  // Potentially sensitive
            "name", user.getName(),
            "role", user.getRole()
        );
        logAction("USER_REGISTRATION", "USER", user.getId(), 
                 "New user registered: " + user.getEmail(), details);
    }

    public void logBookCreation(Long bookId, String bookTitle) {
        Map<String, Object> details = Map.of(
            "bookId", bookId,
            "title", bookTitle
        );
        logAction("BOOK_CREATED", "BOOK", bookId, 
                 "Book created: " + bookTitle, details);
    }

    public void logBookUpdate(Long bookId, String bookTitle, Map<String, Object> changes) {
        Map<String, Object> details = Map.of(
            "bookId", bookId,
            "title", bookTitle,
            "changes", changes  // Detailed change tracking
        );
        logAction("BOOK_UPDATED", "BOOK", bookId, 
                 "Book updated: " + bookTitle, details);
    }

    public void logBookBorrow(Long bookId, Long userId, Long transactionId) {
        Map<String, Object> details = Map.of(
            "bookId", bookId,
            "userId", userId,
            "transactionId", transactionId
        );
        logAction("BOOK_BORROWED", "BORROWING_TRANSACTION", transactionId, 
                 "Book borrowed", details);
    }

    // Sensitive Data Detection Logic
    private boolean containsSensitiveData(Object details) {
        if (details instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) details;
            return map.keySet().stream().anyMatch(key -> 
                key.toString().toLowerCase().contains("password") ||
                key.toString().toLowerCase().contains("token") ||
                key.toString().toLowerCase().contains("secret") ||
                key.toString().toLowerCase().contains("email") ||
                key.toString().toLowerCase().contains("phone")
            );
        }
        return false;
    }
}
```

#### 4.2.3 Audit Query and Retrieval

**Advanced Audit Log Querying:**

```java
// Repository with Complex Audit Queries
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Find by user with pagination
    Page<AuditLog> findByUserIdOrderByTimestampDesc(Long userId, Pageable pageable);
    
    // Find by entity with pagination
    Page<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(
        String entityType, Long entityId, Pageable pageable);
    
    // Find by action type
    Page<AuditLog> findByActionOrderByTimestampDesc(String action, Pageable pageable);
    
    // Find by date range
    Page<AuditLog> findByTimestampBetweenOrderByTimestampDesc(
        LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // Find by user email (for cross-reference)
    Page<AuditLog> findByUserEmailOrderByTimestampDesc(String userEmail, Pageable pageable);
    
    // Advanced search across multiple fields
    @Query("SELECT al FROM AuditLog al WHERE " +
           "(:userId IS NULL OR al.userId = :userId) AND " +
           "(:action IS NULL OR al.action = :action) AND " +
           "(:entityType IS NULL OR al.entityType = :entityType) AND " +
           "(:startDate IS NULL OR al.timestamp >= :startDate) AND " +
           "(:endDate IS NULL OR al.timestamp <= :endDate)")
    Page<AuditLog> findAuditLogsWithFilters(
        @Param("userId") Long userId,
        @Param("action") String action,
        @Param("entityType") String entityType,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable);
}

// Service Methods for Audit Retrieval
public PaginatedResponse<AuditLog> getAuditLogs(Pageable pageable) {
    Page<AuditLog> auditLogPage = auditLogRepository.findAll(pageable);
    return convertToPaginatedResponse(auditLogPage);
}

public PaginatedResponse<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable) {
    Page<AuditLog> auditLogPage = auditLogRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
    return convertToPaginatedResponse(auditLogPage);
}

public PaginatedResponse<AuditLog> getAuditLogsByEntity(String entityType, Long entityId, Pageable pageable) {
    Page<AuditLog> auditLogPage = auditLogRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc(
        entityType, entityId, pageable);
    return convertToPaginatedResponse(auditLogPage);
}
```

## Task 4.3: Notification System

### Multi-Channel Notification Architecture

#### 4.3.1 Notification Entity Design

```java
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;                // Recipient user ID
    
    @Column(name = "book_id", nullable = false)
    private Long bookId;                // Related book ID
    
    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;         // Related transaction ID
    
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType type;       // Notification category
    
    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;             // Notification content
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;       // When notification was sent
    
    @Column(name = "delivery_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;
    
    @Column(name = "delivery_method", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryMethod deliveryMethod;  // How to deliver notification
    
    @Column(name = "recipient_email")
    private String recipientEmail;      // Cached recipient email
    
    @Column(name = "recipient_phone")
    private String recipientPhone;      // Cached recipient phone
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum NotificationType {
        OVERDUE_BOOK,           // Book is overdue
        DUE_DATE_REMINDER,      // Book due soon
        BOOK_RETURNED,          // Book return confirmation
        BOOK_BORROWED,          // Book borrowing confirmation
        SYSTEM_MAINTENANCE,     // System notifications
        BOOK_SUGGESTION         // Personalized book suggestions
    }

    public enum DeliveryStatus {
        PENDING,                // Not yet sent
        SENT,                   // Successfully sent
        FAILED,                 // Delivery failed
        DELIVERED               // Confirmed delivery (for SMS/advanced email)
    }

    public enum DeliveryMethod {
        EMAIL,                  // Email only
        SMS,                    // SMS only
        BOTH                    // Email and SMS
    }
}
```

#### 4.3.2 Scheduled Notification Processing

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final BorrowingTransactionRepository borrowingTransactionRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    // Daily Overdue Book Notification Job
    @Scheduled(cron = "0 0 9 * * ?") // Run daily at 9 AM
    public void sendOverdueNotifications() {
        log.info("Starting overdue book notification job");
        
        LocalDateTime now = LocalDateTime.now();
        List<BorrowingTransaction> overdueTransactions = borrowingTransactionRepository
                .findOverdueTransactions(now);

        for (BorrowingTransaction transaction : overdueTransactions) {
            try {
                sendOverdueNotification(transaction);
            } catch (Exception e) {
                log.error("Failed to send overdue notification for transaction: {}", 
                         transaction.getId(), e);
            }
        }
        
        log.info("Completed overdue book notification job. Sent {} notifications", 
                overdueTransactions.size());
    }

    // Daily Due Date Reminder Job
    @Scheduled(cron = "0 0 10 * * ?") // Run daily at 10 AM
    public void sendDueDateReminders() {
        log.info("Starting due date reminder job");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        
        List<BorrowingTransaction> dueTomorrowTransactions = borrowingTransactionRepository
                .findTransactionsDueOn(tomorrow);

        for (BorrowingTransaction transaction : dueTomorrowTransactions) {
            try {
                sendDueDateReminder(transaction);
            } catch (Exception e) {
                log.error("Failed to send due date reminder for transaction: {}", 
                         transaction.getId(), e);
            }
        }
        
        log.info("Completed due date reminder job. Sent {} reminders", 
                dueTomorrowTransactions.size());
    }

    // Weekly Inactive User Suggestions
    @Scheduled(cron = "0 0 11 * * SUN") // Run weekly on Sunday at 11 AM
    public void sendBookSuggestions() {
        log.info("Starting book suggestion job for inactive users");
        
        LocalDateTime thresholdDate = LocalDateTime.now().minusMonths(3); // 3 months inactive
        List<Long> inactiveUserIds = borrowingTransactionRepository.findInactiveUserIds(thresholdDate);
        
        for (Long userId : inactiveUserIds) {
            try {
                sendBookSuggestion(userId);
            } catch (Exception e) {
                log.error("Failed to send book suggestion to user: {}", userId, e);
            }
        }
        
        log.info("Completed book suggestion job. Sent {} suggestions", inactiveUserIds.size());
    }

    // Overdue Notification Implementation
    public void sendOverdueNotification(BorrowingTransaction transaction) {
        User user = transaction.getUser();
        String message = String.format(
            "Dear %s,\n\nYour book '%s' by %s is overdue. " +
            "It was due on %s. Please return it as soon as possible to avoid additional penalties.\n\n" +
            "Current late fee: $%.2f\n\n" +
            "Thank you,\nLibrary Management System",
            user.getName(),
            transaction.getBook().getTitle(),
            transaction.getBook().getAuthor(),
            transaction.getDueDate().toLocalDate(),
            transaction.getLateFee().doubleValue()
        );

        Notification notification = createNotification(
            user.getId(),
            transaction.getBook().getId(),
            transaction.getId(),
            Notification.NotificationType.OVERDUE_BOOK,
            message,
            Notification.DeliveryMethod.BOTH  // Email and SMS for urgent overdue
        );

        // Multi-channel delivery with error handling
        boolean emailSent = false;
        boolean smsSent = false;

        // Send email notification
        try {
            emailService.sendEmail(user.getEmail(), "URGENT: Book Overdue Notice", message);
            emailSent = true;
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to send email notification", e);
        }

        // Send SMS notification (if phone number is available)
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            try {
                String smsMessage = String.format(
                    "LIBRARY NOTICE: Your book '%s' is overdue (due %s). Late fee: $%.2f. Please return ASAP.",
                    transaction.getBook().getTitle(),
                    transaction.getDueDate().toLocalDate(),
                    transaction.getLateFee().doubleValue()
                );
                smsService.sendSms(user.getPhone(), smsMessage);
                smsSent = true;
            } catch (Exception e) {
                log.error("Failed to send SMS notification", e);
            }
        }

        // Update delivery status based on success
        if (emailSent || smsSent) {
            notification.setDeliveryStatus(Notification.DeliveryStatus.SENT);
        } else {
            notification.setDeliveryStatus(Notification.DeliveryStatus.FAILED);
        }

        notificationRepository.save(notification);
    }

    // Due Date Reminder Implementation
    public void sendDueDateReminder(BorrowingTransaction transaction) {
        User user = transaction.getUser();
        String message = String.format(
            "Dear %s,\n\nThis is a friendly reminder that your book '%s' by %s is due tomorrow (%s). " +
            "Please return it on time to avoid overdue charges.\n\n" +
            "You can return the book during library hours or use our 24/7 drop-off box.\n\n" +
            "Thank you,\nLibrary Management System",
            user.getName(),
            transaction.getBook().getTitle(),
            transaction.getBook().getAuthor(),
            transaction.getDueDate().toLocalDate()
        );

        Notification notification = createNotification(
            user.getId(),
            transaction.getBook().getId(),
            transaction.getId(),
            Notification.NotificationType.DUE_DATE_REMINDER,
            message,
            Notification.DeliveryMethod.EMAIL  // Email only for reminders
        );

        try {
            emailService.sendEmail(user.getEmail(), "Friendly Reminder: Book Due Tomorrow", message);
            notification.setDeliveryStatus(Notification.DeliveryStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to send due date reminder email", e);
            notification.setDeliveryStatus(Notification.DeliveryStatus.FAILED);
        }

        notificationRepository.save(notification);
    }

    // Book Suggestion Implementation for Inactive Users
    public void sendBookSuggestion(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        String message = String.format(
            "Dear %s,\n\nWe miss you at the library! It's been a while since your last visit. " +
            "Here are some popular books you might enjoy:\n\n" +
            "• \"The Silent Patient\" by Alex Michaelides - Psychological thriller\n" +
            "• \"Educated\" by Tara Westover - Compelling memoir\n" +
            "• \"Where the Crawdads Sing\" by Delia Owens - Mystery and nature\n\n" +
            "Visit us soon or browse our online catalog to reserve books!\n\n" +
            "Best regards,\nLibrary Management System",
            user.getName()
        );

        Notification notification = createNotification(
            user.getId(),
            null, // No specific book
            null, // No specific transaction
            Notification.NotificationType.BOOK_SUGGESTION,
            message,
            Notification.DeliveryMethod.EMAIL
        );

        try {
            emailService.sendEmail(user.getEmail(), "We Miss You! Book Suggestions Just for You", message);
            notification.setDeliveryStatus(Notification.DeliveryStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to send book suggestion email", e);
            notification.setDeliveryStatus(Notification.DeliveryStatus.FAILED);
        }

        notificationRepository.save(notification);
    }

    // Notification Factory Method
    private Notification createNotification(Long userId, Long bookId, Long transactionId,
                                          Notification.NotificationType type, String message,
                                          Notification.DeliveryMethod deliveryMethod) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setBookId(bookId);
        notification.setTransactionId(transactionId);
        notification.setType(type);
        notification.setMessage(message);
        notification.setDeliveryMethod(deliveryMethod);
        notification.setDeliveryStatus(Notification.DeliveryStatus.PENDING);
        
        // Cache recipient details for performance
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            notification.setRecipientEmail(user.getEmail());
            notification.setRecipientPhone(user.getPhone());
        }
        
        return notification;
    }
}
```

#### 4.3.3 Email and SMS Service Implementation

```java
// Mock Email Service Implementation
@Service
@Slf4j
public class EmailService {
    
    public void sendEmail(String to, String subject, String body) {
        // Mock implementation - in production, integrate with actual email service
        log.info("Sending email to: {}, Subject: {}", to, subject);
        log.debug("Email body: {}", body);
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // In production, integrate with:
        // - SendGrid
        // - Amazon SES
        // - JavaMail API
        // - Other email service providers
    }
}

// Mock SMS Service Implementation
@Service
@Slf4j
public class SmsService {
    
    public void sendSms(String phoneNumber, String message) {
        // Mock implementation - in production, integrate with actual SMS service
        log.info("Sending SMS to: {}, Message: {}", phoneNumber, message);
        
        // Simulate SMS sending delay
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // In production, integrate with:
        // - Twilio
        // - Amazon SNS
        // - Nexmo
        // - Other SMS service providers
    }
}
```

## Performance and Scalability Considerations

### Database Optimization

1. **Index Strategy**: Strategic indexes on audit logs and notifications
2. **Partitioning**: Time-based partitioning for large audit tables
3. **Archiving**: Automated archiving of old audit records
4. **Query Optimization**: Efficient queries for pagination and filtering

### Notification System Optimization

1. **Async Processing**: Background job processing for notifications
2. **Rate Limiting**: Prevents overwhelming users with notifications
3. **Retry Logic**: Automatic retry for failed notifications
4. **Batch Processing**: Efficient batch sending for large notification volumes

### Security and Compliance Features

1. **Data Encryption**: Automatic encryption of sensitive audit data
2. **Access Control**: Role-based access to audit logs
3. **Data Retention**: Configurable retention policies for audit logs
4. **Privacy Protection**: PII masking in logs and notifications

## Complete Data Flow Examples

### Audit Trail Flow
```
1. User performs action (e.g., borrows book)
2. Business service completes operation
3. AuditService.logAction() called automatically
4. Sensitive data detection and encryption
5. Audit log saved with full context
6. Background indexing for searchability
7. Compliance reporting available
```

### Notification Flow
```
1. Scheduled job detects overdue books
2. For each overdue transaction:
   - Creates notification record
   - Sends email via EmailService
   - Sends SMS via SmsService (if phone available)
   - Updates delivery status
   - Records completion metrics
3. Failed notifications marked for retry
4. Notification history maintained for audit
```

This comprehensive auditing and notification system ensures complete accountability, proactive user communication, and robust compliance with library management requirements while maintaining high performance and user experience standards.
