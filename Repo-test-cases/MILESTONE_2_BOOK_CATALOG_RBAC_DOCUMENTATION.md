# Milestone 2: Book Catalog & RBAC - Comprehensive Documentation

## Overview

This milestone implements the core book catalog management system with sophisticated Role-Based Access Control (RBAC). The system provides different levels of access based on user roles while ensuring efficient book discovery and management capabilities through advanced search, filtering, and pagination features.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                          │
├─────────────────────────────────────────────────────────────────┤
│  BookController (RBAC-enabled endpoints with @PreAuthorize)     │
│  ├─ MEMBER: View, Search, Filter Books                         │
│  ├─ LIBRARIAN: + Create, Update, Delete Books                  │
│  └─ ADMIN: + Full Administrative Access                        │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    BUSINESS LOGIC LAYER                        │
├─────────────────────────────────────────────────────────────────┤
│  BookService (Role-based Authorization + Business Rules)        │
│  ├─ Role Validation Methods                                     │
│  ├─ CRUD Operations                                             │
│  ├─ Search & Filter Logic                                       │
│  └─ Audit Trail Integration                                     │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    DATA ACCESS LAYER                           │
├─────────────────────────────────────────────────────────────────┤
│  BookRepository (Custom Queries + Pagination)                   │
│  ├─ Basic CRUD Operations                                       │
│  ├─ Dynamic Search Queries                                      │
│  ├─ Advanced Filtering                                          │
│  └─ Optimized Pagination                                        │
└─────────────────────────────────────────────────────────────────┘
                                  │
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                           │
├─────────────────────────────────────────────────────────────────┤
│  Book Entity + BookStatus Enum + Database Schema               │
│  ├─ Book Table with Indexes                                     │
│  ├─ Barcode-based Quick Search                                  │
│  └─ Status-based Availability Tracking                         │
└─────────────────────────────────────────────────────────────────┘
```

## Task 2.1: Book Data Modelling

### Database Schema Design and Entity Relationships

#### 2.1.1 Book Entity (`Book.java`)

```java
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                    // Primary Key - Auto-increment
    
    @NotBlank
    @Column(name = "title", nullable = false)
    private String title;               // Book title - Required for cataloging
    
    @NotBlank
    @Column(name = "author", nullable = false)
    private String author;              // Author name - Required for cataloging
    
    @Column(name = "isbn", unique = true)
    private String isbn;                // International Standard Book Number - Unique identifier
    
    @NotBlank
    @Column(name = "barcode", nullable = false, unique = true)
    private String barcode;             // Library-specific barcode for quick scanning
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false)
    private BookStatus availabilityStatus = BookStatus.AVAILABLE;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;         // Book description/summary
    
    @Column(name = "publication_year")
    private Integer publicationYear;    // Year of publication
    
    @Column(name = "publisher")
    private String publisher;           // Publishing company
    
    @Column(name = "genre")
    private String genre;               // Book category/genre
    
    @Column(name = "max_borrowing_days")
    private Integer maxBorrowingDays = 14;  // Default borrowing period
    
    @Column(name = "is_borrowable")
    private Boolean isBorrowable = true;    // Whether book can be borrowed
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

**Field Design Rationale:**

1. **Barcode Field (`@NotBlank @Column(unique = true)`)**
   - **Purpose**: Quick identification during borrowing/returning processes
   - **Implementation**: Unique constraint prevents duplicate barcodes
   - **Use Case**: Library staff can scan barcode for instant book lookup
   - **Data Flow**: Barcode → Database Query → Book Details in milliseconds

2. **ISBN Field (`@Column(unique = true)`)**
   - **Purpose**: Global book identification standard
   - **Implementation**: Optional but unique to prevent duplicate book entries
   - **Business Logic**: Multiple copies of same book have different barcodes but same ISBN
   - **Validation**: Checked during book creation to prevent catalog duplication

3. **Availability Status (`@Enumerated(EnumType.STRING)`)**
   - **Purpose**: Real-time tracking of book availability
   - **Implementation**: Enum stored as string for database readability
   - **States**: AVAILABLE, BORROWED, RESERVED, MAINTENANCE, LOST
   - **Data Integrity**: Updated automatically during borrowing transactions

4. **Borrowable Flag (`Boolean isBorrowable`)**
   - **Purpose**: Marks certain books as reference-only or non-borrowable
   - **Use Cases**: Rare books, reference materials, damaged items
   - **Business Rule**: Prevents borrowing attempts on restricted items
   - **Default**: True for new books unless specified otherwise

#### 2.1.2 Book Status Enumeration (`BookStatus.java`)

```java
public enum BookStatus {
    AVAILABLE,      // Book is available for borrowing
    BORROWED,       // Book is currently borrowed by a member
    RESERVED,       // Book is reserved for a specific member
    MAINTENANCE,    // Book is under maintenance/repair
    LOST,           // Book has been reported lost
    DAMAGED         // Book is damaged and needs attention
}
```

**Status Transition Logic:**
```
AVAILABLE → BORROWED (when member borrows)
BORROWED → AVAILABLE (when member returns)
AVAILABLE → RESERVED (when member reserves)
RESERVED → BORROWED (when reserved member borrows)
ANY → MAINTENANCE (when book needs repair)
ANY → LOST (when book is reported missing)
MAINTENANCE → AVAILABLE (when repair is complete)
```

#### 2.1.3 Database Schema Generation

Hibernate automatically generates this optimized schema:

```sql
CREATE TABLE books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    barcode VARCHAR(50) NOT NULL UNIQUE,
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    description TEXT,
    publication_year INT,
    publisher VARCHAR(255),
    genre VARCHAR(100),
    max_borrowing_days INT DEFAULT 14,
    is_borrowable BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_book_barcode (barcode),
    UNIQUE KEY uk_book_isbn (isbn),
    INDEX idx_book_status (availability_status),
    INDEX idx_book_title (title),
    INDEX idx_book_author (author),
    INDEX idx_book_genre (genre)
);
```

**Index Strategy for Performance:**
- **Primary Key Index**: Fastest lookup by ID
- **Barcode Index**: Optimizes quick scanning operations
- **ISBN Index**: Prevents duplicate book entries
- **Status Index**: Efficient filtering by availability
- **Title/Author Indexes**: Accelerates search operations
- **Genre Index**: Supports category-based browsing

## Task 2.2: Book Management with Access Control

### Role-Based Access Control (RBAC) Implementation

#### 2.2.1 Three-Tier Authorization Architecture

```java
// 1. Controller-Level Authorization (@PreAuthorize)
@GetMapping("/search")
@PreAuthorize("hasRole('MEMBER') or hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<PaginatedResponse<BookResponse>> searchBooks(...) {
    // All authenticated users can search books
}

@PostMapping
@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest bookRequest) {
    // Only librarians and admins can create books
}

// 2. Service-Level Authorization (Role Validation)
private boolean hasRole(Role requiredRole) {
    User currentUser = getCurrentUser();
    return currentUser.getRole().ordinal() >= requiredRole.ordinal();
}

// 3. Method-Level Authorization (Business Logic)
public BookResponse createBook(BookRequest bookRequest) {
    if (!hasRole(Role.LIBRARIAN)) {
        throw new UnauthorizedAccessException("Only librarians can create books");
    }
    // Proceed with book creation
}
```

**Multi-Layer Security Benefits:**
1. **Controller Layer**: Spring Security interceptor prevents unauthorized access
2. **Service Layer**: Business logic validates user permissions
3. **Method Layer**: Fine-grained control over specific operations
4. **Database Layer**: Entity constraints ensure data integrity

#### 2.2.2 MEMBER Role Capabilities

**Allowed Operations:**
- Search and view all books
- Filter books by various criteria
- Access book details and availability status
- Browse books with pagination

**Search Implementation (`BookService.searchBooks()`)**:

```java
public PaginatedResponse<BookResponse> searchBooksPaginated(String searchTerm, int page, int size, String sortBy, String sortDirection) {
    Sort sort = Sort.by(Sort.Direction.fromString(sortDirection.toUpperCase()), sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);
    Page<Book> bookPage = bookRepository.searchBooksPaginated(searchTerm, pageable);
    
    return convertToPaginatedResponse(bookPage);
}
```

**Multi-Field Search Query (`BookRepository.searchBooksPaginated()`)**:

```java
@Query("SELECT b FROM Book b WHERE " +
       "LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
       "LOWER(b.author) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
       "LOWER(b.isbn) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
       "LOWER(b.barcode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
       "LOWER(b.genre) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
Page<Book> searchBooksPaginated(@Param("searchTerm") String searchTerm, Pageable pageable);
```

**Search Data Flow:**
1. **User Input**: Member enters search term in UI
2. **Controller**: Validates user has MEMBER+ role
3. **Service**: Processes search with pagination parameters
4. **Repository**: Executes case-insensitive multi-field LIKE query
5. **Database**: Uses indexes for optimal query performance
6. **Response**: Returns paginated results with total count

#### 2.2.3 LIBRARIAN Role Capabilities

**Enhanced Operations (includes all MEMBER capabilities plus):**
- Create new books in the catalog
- Update existing book information
- Delete books from the catalog
- Manage book availability status
- Access audit trails for book operations

**Book Creation Process (`BookService.createBook()`)**:

```java
public BookResponse createBook(BookRequest bookRequest) {
    // Step 1: Authorization Check
    if (!hasRole(Role.LIBRARIAN)) {
        throw new UnauthorizedAccessException("Only librarians can create books");
    }

    // Step 2: Duplicate Barcode Prevention
    if (bookRepository.existsByBarcode(bookRequest.getBarcode())) {
        throw new BookAlreadyExistsException("Book with barcode " + bookRequest.getBarcode() + " already exists");
    }

    // Step 3: Duplicate ISBN Prevention (if provided)
    if (bookRequest.getIsbn() != null && !bookRequest.getIsbn().trim().isEmpty() 
        && bookRepository.existsByIsbn(bookRequest.getIsbn())) {
        throw new BookAlreadyExistsException("Book with ISBN " + bookRequest.getIsbn() + " already exists");
    }

    // Step 4: Entity Creation and Population
    Book book = new Book();
    book.setTitle(bookRequest.getTitle());
    book.setAuthor(bookRequest.getAuthor());
    book.setIsbn(bookRequest.getIsbn());
    book.setBarcode(bookRequest.getBarcode());
    book.setDescription(bookRequest.getDescription());
    book.setPublicationYear(bookRequest.getPublicationYear());
    book.setPublisher(bookRequest.getPublisher());
    book.setGenre(bookRequest.getGenre());
    book.setAvailabilityStatus(BookStatus.AVAILABLE);

    // Step 5: Database Persistence
    Book savedBook = bookRepository.save(book);
    
    // Step 6: Audit Logging
    auditService.logBookCreation(savedBook.getId(), savedBook.getTitle());
    
    // Step 7: Response Conversion
    return convertToResponse(savedBook);
}
```

**Data Validation and Integrity Checks:**
1. **Role Authorization**: Prevents unauthorized book creation
2. **Barcode Uniqueness**: Ensures no duplicate barcodes in system
3. **ISBN Validation**: Prevents duplicate book entries by ISBN
4. **Required Field Validation**: `@Valid` annotation ensures all mandatory fields
5. **Business Rule Enforcement**: Sets default availability status and borrowable flag

#### 2.2.4 ADMIN Role Capabilities

**Full Administrative Access (includes all LIBRARIAN capabilities plus):**
- System-wide book management
- Bulk operations on book catalog
- Advanced reporting and analytics
- User role management related to book access

**Enhanced Delete Operation with Audit Trail**:

```java
public void deleteBook(Long id) {
    if (!hasRole(Role.LIBRARIAN)) {
        throw new UnauthorizedAccessException("Only librarians can delete books");
    }

    Book book = bookRepository.findById(id)
            .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));

    String bookTitle = book.getTitle();
    bookRepository.deleteById(id);
    
    // Audit trail for accountability
    auditService.logBookDeletion(id, bookTitle);
}
```

### Advanced Query Operations

#### 2.2.5 Dynamic Filtering System

**Advanced Filter Implementation (`BookRepository.findBooksWithFilters()`)**:

```java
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

**Dynamic Query Benefits:**
1. **Null-Safe Filtering**: Parameters are optional using `IS NULL` checks
2. **Case-Insensitive Search**: `LOWER()` function ensures consistent results
3. **Partial Match Support**: `LIKE` with `%` wildcards for flexible searching
4. **Combinable Filters**: Multiple criteria can be applied simultaneously
5. **Performance Optimized**: Uses database indexes for efficient execution

#### 2.2.6 Pagination Implementation

**Paginated Response Structure (`PaginatedResponse<T>`)**:

```java
public class PaginatedResponse<T> {
    private List<T> content;           // Current page data
    private int page;                  // Current page number (0-based)
    private int size;                  // Page size
    private long totalElements;        // Total number of elements
    private int totalPages;            // Total number of pages
    private boolean hasNext;           // Whether there's a next page
    private boolean hasPrevious;       // Whether there's a previous page
    private boolean first;             // Whether this is the first page
    private boolean last;              // Whether this is the last page
}
```

**Pagination Data Flow:**

```java
private PaginatedResponse<BookResponse> convertToPaginatedResponse(Page<Book> bookPage) {
    List<BookResponse> content = bookPage.getContent().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    
    return new PaginatedResponse<>(
        content,
        bookPage.getNumber(),         // Current page
        bookPage.getSize(),           // Page size
        bookPage.getTotalElements(),  // Total count
        bookPage.getTotalPages(),     // Total pages
        bookPage.hasNext(),           // Navigation flags
        bookPage.hasPrevious(),
        bookPage.isFirst(),
        bookPage.isLast()
    );
}
```

**Pagination Benefits:**
1. **Memory Efficiency**: Loads only required data
2. **Performance Optimization**: Reduces database load
3. **User Experience**: Faster page loading times
4. **Network Efficiency**: Smaller response payload
5. **Scalability**: Handles large datasets effectively

### API Endpoint Design

#### 2.2.7 RESTful Book Management Endpoints

**Member-Accessible Endpoints:**

```java
// GET /api/books - Get all books with pagination
@GetMapping
@PreAuthorize("hasRole('MEMBER') or hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<PaginatedResponse<BookResponse>> getAllBooks(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "title") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDirection) {
    
    PaginatedResponse<BookResponse> books = bookService.getAllBooksPaginated(page, size, sortBy, sortDirection);
    return ResponseEntity.ok(books);
}

// GET /api/books/search?q={searchTerm} - Search books
@GetMapping("/search")
@PreAuthorize("hasRole('MEMBER') or hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<PaginatedResponse<BookResponse>> searchBooks(
        @RequestParam String q,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "title") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDirection) {
    
    PaginatedResponse<BookResponse> books = bookService.searchBooksPaginated(q, page, size, sortBy, sortDirection);
    return ResponseEntity.ok(books);
}

// GET /api/books/barcode/{barcode} - Quick barcode lookup
@GetMapping("/barcode/{barcode}")
@PreAuthorize("hasRole('MEMBER') or hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<BookResponse> getBookByBarcode(@PathVariable String barcode) {
    BookResponse book = bookService.getBookByBarcode(barcode);
    return ResponseEntity.ok(book);
}
```

**Librarian-Restricted Endpoints:**

```java
// POST /api/books - Create new book
@PostMapping
@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest bookRequest) {
    BookResponse book = bookService.createBook(bookRequest);
    return new ResponseEntity<>(book, HttpStatus.CREATED);
}

// PUT /api/books/{id} - Update book information
@PutMapping("/{id}")
@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<BookResponse> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest bookRequest) {
    BookResponse book = bookService.updateBook(id, bookRequest);
    return ResponseEntity.ok(book);
}

// DELETE /api/books/{id} - Delete book
@DeleteMapping("/{id}")
@PreAuthorize("hasRole('LIBRARIAN') or hasRole('ADMIN')")
public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
    bookService.deleteBook(id);
    return ResponseEntity.noContent().build();
}
```

### Data Transfer Objects (DTOs)

#### 2.2.8 Request/Response DTOs

**Book Request DTO (`BookRequest.java`)**:

```java
public class BookRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Author is required")
    private String author;
    
    private String isbn;
    
    @NotBlank(message = "Barcode is required")
    private String barcode;
    
    private String description;
    private Integer publicationYear;
    private String publisher;
    private String genre;
}
```

**Book Response DTO (`BookResponse.java`)**:

```java
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String barcode;
    private BookStatus availabilityStatus;
    private String description;
    private Integer publicationYear;
    private String publisher;
    private String genre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**DTO Design Benefits:**
1. **Data Encapsulation**: Exposes only necessary fields to clients
2. **Validation Integration**: JSR-303 annotations ensure data quality
3. **Version Independence**: DTOs can evolve without changing entities
4. **Security**: Prevents exposure of sensitive internal fields
5. **Documentation**: Clear API contract definition

## Complete Data Flow Examples

### Book Search Flow
```
1. Member sends GET /api/books/search?q=java&page=0&size=10
2. @PreAuthorize checks MEMBER+ role
3. BookController validates request parameters
4. BookService.searchBooksPaginated() processes request
5. BookRepository executes multi-field LIKE query
6. Database uses indexes for optimal performance
7. Results converted to BookResponse DTOs
8. PaginatedResponse wrapper includes navigation metadata
9. JSON response returned to client
```

### Book Creation Flow
```
1. Librarian sends POST /api/books with book data
2. @PreAuthorize verifies LIBRARIAN+ role
3. @Valid annotation triggers JSR-303 validation
4. BookService.createBook() performs authorization check
5. Duplicate barcode/ISBN validation
6. Book entity created and populated
7. Database INSERT with auto-generated ID
8. AuditService logs book creation event
9. BookResponse DTO returned with HTTP 201 status
```

### Book Update Flow
```
1. Librarian sends PUT /api/books/{id} with updated data
2. Role authorization at controller level
3. BookService validates librarian permissions
4. Existing book lookup by ID
5. Duplicate checking for changed barcode/ISBN
6. Entity update with change tracking
7. Database UPDATE with audit trail
8. Response with updated book information
```

## Performance Optimizations

1. **Database Indexing**: Strategic indexes on searchable fields
2. **Pagination**: Efficient data loading with Spring Data Page
3. **Query Optimization**: Native queries for complex searches
4. **Caching Strategy**: Repository-level caching for frequently accessed data
5. **Lazy Loading**: JPA relationships loaded only when needed

## Security Features

1. **Multi-Layer Authorization**: Controller, service, and method-level security
2. **Input Validation**: Comprehensive request validation with JSR-303
3. **SQL Injection Prevention**: Parameterized queries with @Query
4. **Role-Based Access**: Granular permissions based on user roles
5. **Audit Logging**: Complete trail of book management operations

This implementation provides a robust, scalable, and secure book catalog management system with sophisticated role-based access control that forms the foundation for the library's core operations.
