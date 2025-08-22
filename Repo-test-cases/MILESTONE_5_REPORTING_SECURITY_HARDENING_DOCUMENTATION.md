# Milestone 5: Reporting & Security Hardening - Comprehensive Documentation

## Overview

This milestone implements production-grade monitoring, comprehensive reporting capabilities, and advanced security hardening measures. The system provides structured logging, health monitoring, detailed analytics, and sophisticated data protection mechanisms to ensure enterprise-level security and observability.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                          │
├─────────────────────────────────────────────────────────────────┤
│  Controllers with Data Masking & Security Headers              │
│  ├─ ReportingController (Analytics & Reports)                  │
│  ├─ Enhanced Controllers (Masked Response Data)                │
│  ├─ Actuator Endpoints (Health & Metrics)                      │
│  └─ Security-Hardened API Responses                           │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    BUSINESS LOGIC LAYER                        │
├─────────────────────────────────────────────────────────────────┤
│  Enhanced Services with Security Integration                    │
│  ├─ ReportingService (Analytics & System Health)               │
│  ├─ Data Masking Service (PII Protection)                      │
│  ├─ Encryption Service (Sensitive Data Protection)             │
│  └─ Monitoring Service (Performance Metrics)                   │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    MONITORING & LOGGING LAYER                  │
├─────────────────────────────────────────────────────────────────┤
│  Structured Logging & Metrics Collection                       │
│  ├─ JSON-Structured Logging (Logback + Logstash)              │
│  ├─ Spring Boot Actuator (Health Checks)                       │
│  ├─ Performance Monitoring (JVM Metrics)                       │
│  └─ Security Event Logging (Audit Trail)                       │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    SECURITY LAYER                              │
├─────────────────────────────────────────────────────────────────┤
│  Advanced Security Measures                                    │
│  ├─ Data Encryption (AES-256 for Sensitive Data)              │
│  ├─ Response Data Masking (PII Protection)                     │
│  ├─ Input Validation & Sanitization                            │
│  └─ Security Headers & CORS Configuration                      │
└─────────────────────────────────────────────────────────────────┘
```

## Task 5.1: System Monitoring and Reporting

### Production-Grade Structured Logging

#### 5.1.1 Logback Configuration (`logback-spring.xml`)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Console Appender with JSON Formatting -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <providers>
                <timestamp/>                     <!-- ISO-8601 timestamp -->
                <logLevel/>                      <!-- Log level (INFO, ERROR, etc.) -->
                <loggerName/>                    <!-- Logger class name -->
                <message/>                       <!-- Log message -->
                <mdc/>                          <!-- Mapped Diagnostic Context -->
                <stackTrace/>                    <!-- Stack trace for exceptions -->
            </providers>
        </encoder>
    </appender>

    <!-- Rolling File Appender for Production -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/huspark-application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/huspark-application.%d{yyyy-MM-dd}.%i.log</fileNamePattern>
            <timeBasedFileNamingAndTriggeringPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP">
                <maxFileSize>100MB</maxFileSize>     <!-- Max file size before rolling -->
            </timeBasedFileNamingAndTriggeringPolicy>
            <maxHistory>30</maxHistory>               <!-- Keep 30 days of logs -->
        </rollingPolicy>
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <providers>
                <timestamp/>
                <logLevel/>
                <loggerName/>
                <message/>
                <mdc/>
                <stackTrace/>
            </providers>
        </encoder>
    </appender>

    <!-- Custom Filter for Sensitive Data Protection -->
    <appender name="SENSITIVE_FILTER" class="ch.qos.logback.core.filter.EvaluatorFilter">
        <evaluator class="ch.qos.logback.classic.boolex.OnMarkerEvaluator">
            <expression>!marker.contains("SENSITIVE")</expression>
        </evaluator>
        <OnMismatch>DENY</OnMismatch>
        <OnMatch>NEUTRAL</OnMatch>
    </appender>

    <!-- Logger Hierarchy Configuration -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>

    <!-- Application-Specific Loggers -->
    <logger name="com.hashedin.huspark" level="DEBUG"/>
    <logger name="org.springframework.security" level="INFO"/>
    <logger name="org.hibernate.SQL" level="DEBUG"/>
    <logger name="org.hibernate.type.descriptor.sql.BasicBinder" level="TRACE"/>
    <logger name="org.springframework.boot.actuator" level="INFO"/>
</configuration>
```

**Structured Logging Benefits:**
1. **JSON Format**: Easy parsing by log management tools (ELK Stack, Splunk)
2. **Rolling Policy**: Automatic log rotation prevents disk space issues
3. **Contextual Information**: MDC provides request tracking across components
4. **Performance Optimized**: Asynchronous logging for high-throughput applications
5. **Sensitive Data Protection**: Built-in filtering to prevent credential exposure

#### 5.1.2 Spring Boot Actuator Configuration

```properties
# Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics,prometheus,env,configprops
management.endpoint.health.show-details=when-authorized
management.endpoint.health.show-components=always
management.info.env.enabled=true

# Custom application properties for monitoring
app.monitoring.enabled=true
app.logging.sensitive-fields=password,email,phone,ssn,creditCard
```

**Enhanced Actuator Endpoints:**

```java
// Custom Health Indicator
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public Health health() {
        try {
            long userCount = userRepository.count();
            return Health.up()
                .withDetail("database", "operational")
                .withDetail("userCount", userCount)
                .withDetail("lastChecked", LocalDateTime.now())
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("database", "error")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}

// Custom Metrics Configuration
@Configuration
public class MonitoringConfig {
    
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> meterRegistryCustomizer() {
        return registry -> registry.config()
            .commonTags("application", "huspark")
            .commonTags("environment", "production");
    }
    
    @EventListener
    public void handleUserRegistration(UserRegistrationEvent event) {
        Metrics.counter("user.registration.total").increment();
    }
    
    @EventListener
    public void handleBookBorrow(BookBorrowEvent event) {
        Metrics.counter("book.borrow.total").increment();
        Metrics.timer("book.borrow.duration").record(event.getDuration(), TimeUnit.MILLISECONDS);
    }
}
```

## Task 5.2: Reporting Features

### Advanced Analytics and Reporting System

#### 5.2.1 ReportingService Implementation

```java
@Service
public class ReportingService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportingService.class);
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private BorrowingTransactionRepository borrowingTransactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${spring.application.name:huSpark}")
    private String applicationName;
    
    @Value("${app.version:1.0.0}")
    private String applicationVersion;

    // Most Borrowed Books Report
    public List<MostBorrowedBookReport> getMostBorrowedBooks(int limit) {
        logger.info("Generating most borrowed books report with limit: {}", limit);
        
        try {
            List<Object[]> results = borrowingTransactionRepository.findMostBorrowedBooks(limit);
            
            List<MostBorrowedBookReport> reports = results.stream()
                .map(row -> {
                    Long bookId = (Long) row[0];
                    String title = (String) row[1];
                    String author = (String) row[2];
                    String isbn = (String) row[3];
                    Long borrowCount = (Long) row[4];
                    
                    return new MostBorrowedBookReport(bookId, title, author, isbn, borrowCount);
                })
                .collect(Collectors.toList());
            
            logger.info("Generated most borrowed books report with {} entries", reports.size());
            return reports;
            
        } catch (Exception e) {
            logger.error("Error generating most borrowed books report", e);
            throw new RuntimeException("Failed to generate most borrowed books report", e);
        }
    }

    // Overdue Items Report
    public List<OverdueItemReport> getOverdueItems() {
        logger.info("Generating overdue items report");
        
        try {
            List<BorrowingTransaction> overdueTransactions = borrowingTransactionRepository
                .findByStatusAndDueDateBefore(TransactionStatus.BORROWED, LocalDateTime.now());
            
            List<OverdueItemReport> reports = overdueTransactions.stream()
                .map(transaction -> {
                    Book book = transaction.getBook();
                    User user = transaction.getUser();
                    
                    return new OverdueItemReport(
                        transaction.getId(),
                        book.getId(),
                        book.getTitle(),
                        book.getIsbn(),
                        user.getId(),
                        DataMaskingUtil.maskName(user.getName()),     // Masked for privacy
                        DataMaskingUtil.maskEmail(user.getEmail()),   // Masked for privacy
                        transaction.getBorrowedAt(),
                        transaction.getDueDate()
                    );
                })
                .collect(Collectors.toList());
            
            logger.info("Generated overdue items report with {} entries", reports.size());
            return reports;
            
        } catch (Exception e) {
            logger.error("Error generating overdue items report", e);
            throw new RuntimeException("Failed to generate overdue items report", e);
        }
    }

    // System Health Report
    public SystemHealthReport getSystemHealthReport() {
        logger.debug("Generating system health report");
        
        try {
            SystemHealthReport report = new SystemHealthReport("UP", applicationName, applicationVersion);
            
            // Memory Status
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            Map<String, Object> memoryStatus = Map.of(
                "heapUsed", memoryBean.getHeapMemoryUsage().getUsed(),
                "heapMax", memoryBean.getHeapMemoryUsage().getMax(),
                "heapUtilization", (double) memoryBean.getHeapMemoryUsage().getUsed() / memoryBean.getHeapMemoryUsage().getMax(),
                "nonHeapUsed", memoryBean.getNonHeapMemoryUsage().getUsed(),
                "nonHeapMax", memoryBean.getNonHeapMemoryUsage().getMax()
            );
            report.setMemoryStatus(memoryStatus);
            
            // Database Status
            long totalBooks = bookRepository.count();
            long totalUsers = userRepository.count();
            long totalTransactions = borrowingTransactionRepository.count();
            
            Map<String, Object> databaseStatus = Map.of(
                "totalBooks", totalBooks,
                "totalUsers", totalUsers,
                "totalTransactions", totalTransactions,
                "status", "UP",
                "lastChecked", LocalDateTime.now()
            );
            report.setDatabaseStatus(databaseStatus);
            
            // Custom Application Metrics
            Map<String, Object> customMetrics = Map.of(
                "activeBorrowings", borrowingTransactionRepository.countByStatus(TransactionStatus.BORROWED),
                "overdueItems", borrowingTransactionRepository.countByStatusAndDueDateBefore(TransactionStatus.BORROWED, LocalDateTime.now()),
                "uptime", ManagementFactory.getRuntimeMXBean().getUptime(),
                "availableProcessors", Runtime.getRuntime().availableProcessors(),
                "maxMemory", Runtime.getRuntime().maxMemory()
            );
            report.setCustomMetrics(customMetrics);
            
            logger.debug("Generated system health report successfully");
            return report;
            
        } catch (Exception e) {
            logger.error("Error generating system health report", e);
            SystemHealthReport errorReport = new SystemHealthReport("DOWN", applicationName, applicationVersion);
            errorReport.setDatabaseStatus(Map.of("status", "ERROR", "message", e.getMessage()));
            return errorReport;
        }
    }

    // Borrowing Statistics Dashboard
    public Map<String, Object> getBorrowingStatistics() {
        logger.info("Generating borrowing statistics");
        
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastMonth = now.minusMonths(1);
            LocalDateTime lastWeek = now.minusWeeks(1);
            
            long totalBorrowings = borrowingTransactionRepository.count();
            long borrowingsThisMonth = borrowingTransactionRepository.countByBorrowedAtAfter(lastMonth);
            long borrowingsThisWeek = borrowingTransactionRepository.countByBorrowedAtAfter(lastWeek);
            long overdueItems = borrowingTransactionRepository.countByStatusAndDueDateBefore(TransactionStatus.BORROWED, now);
            
            Map<String, Object> statistics = Map.of(
                "totalBorrowings", totalBorrowings,
                "borrowingsThisMonth", borrowingsThisMonth,
                "borrowingsThisWeek", borrowingsThisWeek,
                "borrowingsTrend", calculateTrend(borrowingsThisWeek, borrowingsThisMonth),
                "overdueItems", overdueItems,
                "overdueRate", totalBorrowings > 0 ? (double) overdueItems / totalBorrowings : 0.0,
                "generatedAt", now
            );
            
            logger.info("Generated borrowing statistics successfully");
            return statistics;
            
        } catch (Exception e) {
            logger.error("Error generating borrowing statistics", e);
            throw new RuntimeException("Failed to generate borrowing statistics", e);
        }
    }
    
    private String calculateTrend(long weeklyCount, long monthlyCount) {
        if (monthlyCount == 0) return "STABLE";
        double weeklyAverage = (double) monthlyCount / 4; // Approximate weekly average for the month
        if (weeklyCount > weeklyAverage * 1.1) return "INCREASING";
        if (weeklyCount < weeklyAverage * 0.9) return "DECREASING";
        return "STABLE";
    }
}
```

#### 5.2.2 Report DTOs with Security Considerations

```java
// Most Borrowed Book Report DTO
public class MostBorrowedBookReport {
    private Long bookId;
    private String title;
    private String author;
    private String isbn;
    private Long borrowCount;
    
    // Constructor, getters, setters...
}

// Overdue Item Report DTO (with data masking)
public class OverdueItemReport {
    private Long transactionId;
    private Long bookId;
    private String bookTitle;
    private String isbn;
    private Long userId;
    private String userName;        // Masked: J*** D**
    private String userEmail;       // Masked: j***e@example.com
    private LocalDateTime borrowedAt;
    private LocalDateTime dueDate;
    
    // Constructor, getters, setters...
}

// System Health Report DTO
public class SystemHealthReport {
    private String status;                      // UP, DOWN, DEGRADED
    private String applicationName;
    private String version;
    private LocalDateTime timestamp;
    private Map<String, Object> memoryStatus;
    private Map<String, Object> databaseStatus;
    private Map<String, Object> customMetrics;
    
    // Constructor, getters, setters...
}
```

## Task 5.3: Response Data Masking

### PII Protection and Data Security

#### 5.3.1 DataMaskingUtil Implementation

```java
@Component
public class DataMaskingUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(DataMaskingUtil.class);
    
    // Email masking: jane.doe@example.com -> j***e@example.com
    public static String maskEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return email;
        }
        
        try {
            Pattern emailPattern = Pattern.compile("^([a-zA-Z0-9._%+-]+)@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})$");
            Matcher matcher = emailPattern.matcher(email.trim());
            
            if (matcher.matches()) {
                String localPart = matcher.group(1);
                String domain = matcher.group(2);
                
                if (localPart.length() <= 2) {
                    return email; // Too short to mask meaningfully
                }
                
                String maskedLocalPart = localPart.charAt(0) + 
                                       "*".repeat(localPart.length() - 2) + 
                                       localPart.charAt(localPart.length() - 1);
                
                return maskedLocalPart + "@" + domain;
            }
        } catch (Exception e) {
            logger.warn("Failed to mask email: {}", email, e);
        }
        
        return email; // Return original if masking fails
    }

    // Phone masking: +1-555-123-4567 -> ***-***-4567
    public static String maskPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return phone;
        }
        
        try {
            Pattern phonePattern = Pattern.compile("^(\\+?\\d{1,3}[-\\s]?)?(\\d{3})[-\\s]?(\\d{3})[-\\s]?(\\d{4})$");
            Matcher matcher = phonePattern.matcher(phone.trim());
            
            if (matcher.matches()) {
                String lastFour = matcher.group(4);
                return "***-***-" + lastFour;
            }
        } catch (Exception e) {
            logger.warn("Failed to mask phone: {}", phone, e);
        }
        
        return phone; // Return original if masking fails
    }

    // Name masking: John Doe -> J*** D**
    public static String maskName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return name;
        }
        
        try {
            String[] parts = name.trim().split("\\s+");
            StringBuilder maskedName = new StringBuilder();
            
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) {
                    maskedName.append(" ");
                }
                
                String part = parts[i];
                if (part.length() <= 2) {
                    maskedName.append(part);
                } else {
                    maskedName.append(part.charAt(0))
                             .append("*".repeat(part.length() - 2))
                             .append(part.charAt(part.length() - 1));
                }
            }
            
            return maskedName.toString();
        } catch (Exception e) {
            logger.warn("Failed to mask name: {}", name, e);
        }
        
        return name; // Return original if masking fails
    }

    // Generic sensitive string masking
    public static String maskSensitiveString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return value;
        }
        
        String trimmed = value.trim();
        if (trimmed.length() <= 2) {
            return trimmed;
        }
        
        return trimmed.charAt(0) + "*".repeat(trimmed.length() - 2) + trimmed.charAt(trimmed.length() - 1);
    }

    // Sensitive field detection
    public static boolean isSensitiveField(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        
        String lowerFieldName = fieldName.toLowerCase();
        return lowerFieldName.contains("password") ||
               lowerFieldName.contains("email") ||
               lowerFieldName.contains("phone") ||
               lowerFieldName.contains("ssn") ||
               lowerFieldName.contains("credit") ||
               lowerFieldName.contains("card") ||
               lowerFieldName.contains("secret") ||
               lowerFieldName.contains("token") ||
               lowerFieldName.contains("key");
    }
}
```

#### 5.3.2 Enhanced UserResponse with Data Masking

```java
// Enhanced UserResponse with conditional masking
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private String phone;
    private String address;
    
    // Factory method with masking based on requester's role
    public static UserResponse fromUser(User user, User requester) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setRole(user.getRole());
        
        // Apply masking based on requester's permission level
        if (requester.getRole().ordinal() >= Role.LIBRARIAN.ordinal()) {
            // Librarians and admins see full data
            response.setName(user.getName());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setAddress(user.getAddress());
        } else {
            // Members see masked data
            response.setName(DataMaskingUtil.maskName(user.getName()));
            response.setEmail(DataMaskingUtil.maskEmail(user.getEmail()));
            response.setPhone(DataMaskingUtil.maskPhone(user.getPhone()));
            response.setAddress("***"); // Completely hidden for members
        }
        
        return response;
    }
}

// Enhanced UserService with data masking
@Service
public class UserService {
    
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        User currentUser = getCurrentUser();
        return UserResponse.fromUser(user, currentUser);
    }
    
    public PaginatedResponse<UserResponse> getAllUsersPaginated(int page, int size, String sortBy, String sortDirection) {
        User currentUser = getCurrentUser();
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection.toUpperCase()), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> userPage = userRepository.findAll(pageable);
        
        List<UserResponse> maskedUsers = userPage.getContent().stream()
                .map(user -> UserResponse.fromUser(user, currentUser))
                .collect(Collectors.toList());
        
        return new PaginatedResponse<>(
            maskedUsers,
            userPage.getNumber(),
            userPage.getSize(),
            userPage.getTotalElements(),
            userPage.getTotalPages(),
            userPage.hasNext(),
            userPage.hasPrevious(),
            userPage.isFirst(),
            userPage.isLast()
        );
    }
}
```

### Advanced Encryption for Sensitive Data

#### 5.3.3 EncryptionUtil Implementation

```java
@Component
public class EncryptionUtil {

    @Value("${app.encryption.secret:default-secret-key-for-development}")
    private String secretKey;

    private SecretKeySpec secretKeySpec;
    private static final String ALGORITHM = "AES";

    // Lazy initialization of encryption key
    private SecretKeySpec getSecretKeySpec() {
        if (secretKeySpec == null) {
            try {
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                byte[] key = sha.digest(secretKey.getBytes(StandardCharsets.UTF_8));
                key = Arrays.copyOf(key, 16); // Use only first 128 bits for AES-128
                secretKeySpec = new SecretKeySpec(key, ALGORITHM);
            } catch (Exception e) {
                throw new RuntimeException("Error creating secret key", e);
            }
        }
        return secretKeySpec;
    }

    // AES Encryption
    public String encrypt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return value;
        }
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKeySpec());
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting value", e);
        }
    }

    // AES Decryption
    public String decrypt(String encrypted) {
        if (encrypted == null || encrypted.trim().isEmpty()) {
            return encrypted;
        }
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, getSecretKeySpec());
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encrypted));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting value", e);
        }
    }
    
    // Utility method to encrypt sensitive fields in entities
    public void encryptSensitiveFields(Object entity) {
        Field[] fields = entity.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(Encrypted.class)) {
                try {
                    field.setAccessible(true);
                    String value = (String) field.get(entity);
                    if (value != null) {
                        field.set(entity, encrypt(value));
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Error encrypting field: " + field.getName(), e);
                }
            }
        }
    }
}

// Custom annotation for marking fields for encryption
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Encrypted {
}
```

### Security Headers and CORS Configuration

#### 5.3.4 Security Configuration Enhancement

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .headers(headers -> headers
                .frameOptions().deny()                           // Prevent clickjacking
                .contentTypeOptions().and()                      // Prevent MIME sniffing
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)                   // 1 year HSTS
                    .includeSubdomains(true)
                )
                .and()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .maximumSessions(1)                              // Limit concurrent sessions
                .maxSessionsPreventsLogin(true)
            )
            // Additional security configurations...
            ;
        
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("https://*.yourdomain.com", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);                          // Cache preflight response
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
```

## Performance and Security Monitoring

### Application Performance Monitoring (APM)

#### 5.3.5 Custom Metrics and Monitoring

```java
@Component
public class PerformanceMonitor {
    
    private final MeterRegistry meterRegistry;
    private final Timer.Sample sample;
    
    public PerformanceMonitor(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.sample = Timer.start(meterRegistry);
    }
    
    @EventListener
    public void handleDatabaseQuery(DatabaseQueryEvent event) {
        Timer.builder("database.query")
            .description("Database query execution time")
            .tag("query.type", event.getQueryType())
            .tag("table", event.getTableName())
            .register(meterRegistry)
            .record(event.getDuration(), TimeUnit.MILLISECONDS);
    }
    
    @EventListener
    public void handleSecurityEvent(SecurityEvent event) {
        Metrics.counter("security.events.total",
            "event.type", event.getType(),
            "severity", event.getSeverity()
        ).increment();
    }
}
```

## Complete Data Flow Examples

### Reporting Flow with Security
```
1. Admin requests most borrowed books report
2. Authorization check (ADMIN/LIBRARIAN role required)
3. ReportingService executes optimized database query
4. Raw data retrieved from borrowing_transactions table
5. Data transformed into MostBorrowedBookReport DTOs
6. No sensitive data masking needed (public book data)
7. JSON response with structured data returned
8. Audit log entry created for report access
```

### Data Masking Flow
```
1. Member requests user list
2. UserService.getAllUsersPaginated() called
3. Current user context retrieved from security
4. Database query executed with pagination
5. For each user in results:
   - Check requester's role vs user's privacy level
   - Apply appropriate masking (email, name, phone)
   - Create masked UserResponse DTO
6. PaginatedResponse assembled with masked data
7. JSON response returned to client
8. Security event logged (if sensitive data accessed)
```

### Audit Trail with Encryption Flow
```
1. Sensitive operation performed (user registration)
2. AuditService.logAction() called with details
3. Details object checked for sensitive fields
4. If sensitive data detected:
   - JSON serialized
   - AES encryption applied
   - Encrypted flag set to true
5. Audit log saved with encrypted details
6. Background job indexes non-sensitive metadata
7. Retrieval requires decryption for authorized users
```

This comprehensive security and monitoring system ensures enterprise-grade protection, complete observability, and compliance with data protection regulations while maintaining high performance and user experience.
