# Milestone 1: Foundation, User Management, and Authentication - Comprehensive Documentation

## Overview

This milestone establishes the foundational architecture of the Library Management System, implementing secure user authentication with role-based access control (RBAC). The system uses Spring Boot with JWT-based authentication and follows modern security practices.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                          │
├─────────────────────────────────────────────────────────────────┤
│  AuthController  │  UserController  │  TestController  │ Swagger │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    SECURITY LAYER                               │
├─────────────────────────────────────────────────────────────────┤
│  SecurityConfig  │  JwtAuthFilter  │  PasswordEncoder  │ JWT Utils│
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER                                │
├─────────────────────────────────────────────────────────────────┤
│              UserService (implements UserDetailsService)        │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                            │
├─────────────────────────────────────────────────────────────────┤
│          UserRepository  │  User Entity  │  MySQL Database     │
└─────────────────────────────────────────────────────────────────┘
```

## Task 1.1: Project Setup & Swagger

### Code Architecture and Data Flow

#### 1.1.1 Maven Configuration (`pom.xml`)

The project foundation is established through Maven dependency management:

```xml
<!-- Core Spring Boot Dependencies -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>      <!-- Web MVC Framework -->
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>  <!-- ORM and Database Access -->
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>  <!-- Security Framework -->
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId> <!-- Bean Validation -->
</dependency>
```

**Why each dependency is essential:**
- **spring-boot-starter-web**: Provides embedded Tomcat server, Spring MVC, and RESTful API capabilities
- **spring-boot-starter-data-jpa**: Enables object-relational mapping with Hibernate, automatic repository implementation
- **spring-boot-starter-security**: Implements authentication, authorization, and protection against common vulnerabilities
- **spring-boot-starter-validation**: Provides JSR-303 bean validation for request/response validation

#### 1.1.2 Database Configuration (`application.properties`)

```properties
# Database Connection - Uses Environment Variables for Security
spring.datasource.url=jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update  # Automatically updates schema
```

**Data Flow Explanation:**
1. **Environment Variable Resolution**: Spring resolves `${DB_HOST}`, `${DB_PORT}`, etc., from system environment
2. **Connection Pool Creation**: HikariCP (default) creates optimized database connection pool
3. **Schema Management**: Hibernate reads entity annotations and updates database schema automatically
4. **Dialect Selection**: MySQL-specific SQL generation for optimal database operations

#### 1.1.3 Application Entry Point (`HusparkApplication.java`)

```java
@SpringBootApplication  // Combines @Configuration, @EnableAutoConfiguration, @ComponentScan
@EnableScheduling      // Enables background task scheduling
public class HusparkApplication {
    public static void main(String[] args) {
        SpringApplication.run(HusparkApplication.class, args);
    }
}
```

**Component Scanning and Bean Creation Flow:**
1. **@SpringBootApplication** triggers automatic configuration detection
2. **Component Scanning** discovers all `@Component`, `@Service`, `@Repository`, `@Controller` classes
3. **Auto-Configuration** automatically configures beans based on classpath dependencies
4. **@EnableScheduling** activates `@Scheduled` method execution for background tasks

#### 1.1.4 Swagger Configuration (`OpenApiConfig.java`)

```java
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Library Management System API",
        version = "1.0",
        description = "RESTful API for Library Management System"
    )
)
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", 
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
```

**API Documentation Generation Flow:**
1. **Annotation Processing**: Swagger scans controller methods and generates OpenAPI specification
2. **Security Schema Integration**: JWT authentication is documented for secure endpoints
3. **Interactive UI Generation**: Swagger UI provides testing interface at `/swagger-ui.html`
4. **Runtime Documentation**: API documentation updates automatically with code changes

## Task 1.2: User Data Modelling

### Entity Design and Database Schema

#### 1.2.1 User Entity (`User.java`)

```java
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                    // Primary Key - Auto-increment
    
    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;                // User's full name
    
    @NotBlank
    @Email
    @Column(name = "email", nullable = false, unique = true)
    private String email;               // Unique identifier for login
    
    @NotBlank
    @Column(name = "password", nullable = false)
    private String password;            // BCrypt hashed password
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role = Role.MEMBER;    // Default role assignment
}
```

**Why each field is designed this way:**

1. **`@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`**
   - Creates auto-incrementing primary key
   - Database handles ID generation for optimal performance
   - Ensures uniqueness across all user records

2. **`@Email` validation on email field**
   - Validates email format at application level
   - Combined with `unique = true` ensures no duplicate emails
   - Email serves as username for authentication

3. **`@Enumerated(EnumType.STRING)` for role**
   - Stores role as string in database (readable)
   - Type-safe enum prevents invalid role assignments
   - Easy to extend with new roles without database schema changes

#### 1.2.2 Role Enumeration (`Role.java`)

```java
public enum Role {
    MEMBER,     // Ordinal: 0 - Basic library member
    LIBRARIAN,  // Ordinal: 1 - Library staff with inventory management
    ADMIN       // Ordinal: 2 - System administrator with full access
}
```

**Hierarchical Access Control Design:**
- **Ordinal-based hierarchy**: Higher ordinal = more permissions
- **Role-based method**: `hasRole(Role.LIBRARIAN)` checks if user role ordinal >= LIBRARIAN ordinal
- **Extensible design**: New roles can be added without breaking existing code

#### 1.2.3 Database Schema Creation

When the application starts, Hibernate automatically creates this schema:

```sql
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    phone VARCHAR(20),
    address TEXT,
    max_books_allowed INT DEFAULT 5,
    total_books_borrowed INT DEFAULT 0,
    overdue_count INT DEFAULT 0,
    last_borrowing_date DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_email (email)
);
```

**Schema Design Rationale:**
- **Auto-increment ID**: Efficient primary key for relationships
- **Unique email constraint**: Prevents duplicate user registrations
- **VARCHAR sizing**: Optimized for typical use cases while allowing flexibility
- **Default values**: Ensures data consistency and reduces null values

## Task 1.3: Secure Registration and Login System

### Authentication Architecture and Data Flow

#### 1.3.1 Security Configuration (`SecurityConfig.java`)

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthFilter) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)           // Disable CSRF for stateless API
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // No HTTP sessions
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()  // Public endpoints
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()      // Documentation
                .anyRequest().authenticated()                                           // All other endpoints require auth
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

**Security Configuration Breakdown:**

1. **CSRF Disabled**: 
   - RESTful APIs are stateless and use JWT tokens
   - CSRF protection is designed for session-based authentication
   - JWT tokens are immune to CSRF attacks when properly implemented

2. **Stateless Session Management**:
   - No server-side session storage
   - Each request contains all necessary authentication information
   - Horizontally scalable architecture

3. **Request Authorization**:
   - Public endpoints: Registration and login don't require authentication
   - Protected endpoints: All other APIs require valid JWT token
   - Documentation endpoints: Publicly accessible for API exploration

#### 1.3.2 JWT Authentication Filter (`JwtAuthenticationFilter.java`)

```java
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;
        
        // Extract JWT from Authorization header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        jwt = authHeader.substring(7);  // Remove "Bearer " prefix
        userEmail = jwtUtil.extractUsername(jwt);
        
        // Validate token and set authentication context
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
            
            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

**Authentication Flow Explanation:**

1. **Request Interception**: Filter executes before controller methods
2. **Token Extraction**: Parses "Bearer {token}" from Authorization header
3. **Token Validation**: Verifies JWT signature, expiration, and user existence
4. **Security Context Setting**: Establishes authenticated user context for request
5. **Request Processing**: Continues to controller with authenticated context

#### 1.3.3 JWT Utility (`JwtUtil.java`)

```java
@Component
public class JwtUtil {
    
    private static final String SECRET_KEY = "mySecretKey";
    private static final long JWT_EXPIRATION = 86400000; // 24 hours
    
    public String generateToken(String username) {
        return createToken(Map.of(), username);
    }
    
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)                                    // User email
                .setIssuedAt(new Date(System.currentTimeMillis()))      // Current timestamp
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION))  // 24h expiry
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)     // HMAC SHA-256 signing
                .compact();
    }
    
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
}
```

**JWT Token Structure and Security:**

1. **Header**: Contains algorithm type (HS256) and token type (JWT)
2. **Payload**: Contains user email (subject), issued time, and expiration
3. **Signature**: HMAC SHA-256 signature using secret key prevents tampering
4. **Expiration**: 24-hour validity prevents long-term security risks
5. **Validation**: Checks signature integrity and expiration status

#### 1.3.4 User Registration Process (`UserService.registerUser()`)

```java
public AuthResponse registerUser(UserRegistrationRequest request) {
    logger.info("User registration request received for email: {}", DataMaskingUtil.maskEmail(request.getEmail()));
    
    // Step 1: Check for existing user
    if (userRepository.existsByEmail(request.getEmail())) {
        logger.warn("Registration failed - user already exists: {}", DataMaskingUtil.maskEmail(request.getEmail()));
        throw new UserAlreadyExistsException("User already exists with email: " + request.getEmail());
    }

    // Step 2: Create and populate user entity
    User user = new User();
    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setPassword(passwordEncoder.encode(request.getPassword()));  // BCrypt hashing
    user.setRole(Role.MEMBER); // Default role assignment

    // Step 3: Persist to database
    User savedUser = userRepository.save(user);
    logger.info("User registered successfully with ID: {}, email: {}", 
               savedUser.getId(), DataMaskingUtil.maskEmail(savedUser.getEmail()));

    // Step 4: Log audit trail
    auditService.logUserRegistration(savedUser);

    // Step 5: Generate JWT token
    String token = jwtUtil.generateToken(savedUser.getEmail());

    // Step 6: Return authentication response
    UserResponse userResponse = convertToUserResponse(savedUser);
    return new AuthResponse(token, userResponse);
}
```

**Registration Data Flow:**

1. **Request Validation**: `@Valid` annotation triggers JSR-303 validation
2. **Duplicate Check**: Database query ensures email uniqueness
3. **Password Hashing**: BCrypt with salt prevents rainbow table attacks
4. **Entity Persistence**: JPA automatically generates SQL INSERT
5. **Audit Logging**: Records user registration for security monitoring
6. **Token Generation**: Creates JWT for immediate authentication
7. **Response Assembly**: Returns user data and authentication token

#### 1.3.5 User Login Process (`UserService.loginUser()`)

```java
public AuthResponse loginUser(UserLoginRequest request) {
    logger.info("User login attempt for email: {}", DataMaskingUtil.maskEmail(request.getEmail()));
    
    // Step 1: Find user by email
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + request.getEmail()));

    // Step 2: Verify password
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        logger.warn("Login failed - invalid password for user: {}", DataMaskingUtil.maskEmail(request.getEmail()));
        throw new UserNotFoundException("Invalid email or password");
    }

    logger.info("User login successful for ID: {}, email: {}", 
               user.getId(), DataMaskingUtil.maskEmail(user.getEmail()));

    // Step 3: Generate JWT token
    String token = jwtUtil.generateToken(user.getEmail());

    // Step 4: Return authentication response
    UserResponse userResponse = convertToUserResponse(user);
    return new AuthResponse(token, userResponse);
}
```

**Login Data Flow:**

1. **User Lookup**: Repository queries database using email index
2. **Password Verification**: BCrypt compares plaintext with stored hash
3. **Authentication Success**: Generates new JWT token for session
4. **Security Logging**: Records successful login for audit purposes
5. **Response Generation**: Returns user information and access token

### Password Security Implementation

#### 1.3.6 Password Encoding Configuration (`PasswordConfig.java`)

```java
@Configuration
public class PasswordConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);  // Cost factor of 12
    }
}
```

**BCrypt Security Features:**

1. **Adaptive Hashing**: Cost factor 12 provides strong security against brute force
2. **Salt Generation**: Automatic salt generation prevents rainbow table attacks
3. **Time Complexity**: Configurable cost factor adapts to hardware improvements
4. **One-way Function**: Mathematically infeasible to reverse the hash

### API Endpoint Structure

#### 1.3.7 Authentication Controller (`AuthController.java`)

```java
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {
    
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with MEMBER role")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        AuthResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user and returns JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody UserLoginRequest request) {
        AuthResponse response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }
}
```

**RESTful API Design Principles:**

1. **Resource-based URLs**: `/api/auth` clearly indicates authentication resources
2. **HTTP Status Codes**: 201 for creation, 200 for successful operations
3. **Request Validation**: `@Valid` ensures data integrity before processing
4. **OpenAPI Documentation**: Automatic API documentation generation
5. **Response Consistency**: Standardized response format across endpoints

### Data Transfer Objects (DTOs)

#### 1.3.8 Request/Response DTOs

```java
// Registration Request DTO
public class UserRegistrationRequest {
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}

// Authentication Response DTO
public class AuthResponse {
    private String token;           // JWT access token
    private UserResponse user;      // User information without sensitive data
}

// User Response DTO (Data Masking Applied)
public class UserResponse {
    private Long id;
    private String name;
    private String email;           // Potentially masked based on requester role
    private Role role;
}
```

**DTO Design Benefits:**

1. **Data Validation**: JSR-303 annotations ensure input quality
2. **Security**: Prevents over-posting and sensitive data exposure
3. **API Evolution**: DTOs can evolve independently from entities
4. **Documentation**: Clear contract definition for API consumers

## Complete Data Flow Summary

### Registration Flow
```
1. Client sends POST /api/auth/register with user data
2. @Valid annotation triggers validation
3. UserService checks for duplicate email
4. Password is hashed using BCrypt
5. User entity is saved to database
6. Audit log entry is created
7. JWT token is generated
8. Response with token and user data is returned
```

### Login Flow
```
1. Client sends POST /api/auth/login with credentials
2. UserService finds user by email
3. Password is verified against stored hash
4. JWT token is generated upon successful authentication
5. Response with token and user data is returned
```

### Authenticated Request Flow
```
1. Client includes "Bearer {token}" in Authorization header
2. JwtAuthenticationFilter extracts and validates token
3. User context is established in SecurityContext
4. Controller method executes with authenticated user
5. Response is returned to client
```

## Security Features Summary

1. **Password Security**: BCrypt hashing with configurable cost factor
2. **JWT Implementation**: Stateless authentication with configurable expiration
3. **Role-based Access**: Hierarchical role system with method-level security
4. **Input Validation**: Comprehensive validation using JSR-303 annotations
5. **Audit Logging**: Security event tracking for compliance and monitoring
6. **Data Masking**: PII protection in logs and responses
7. **Error Handling**: Secure error messages that don't leak sensitive information

This foundation provides a robust, secure, and scalable authentication system that forms the basis for all subsequent milestones in the library management system.
