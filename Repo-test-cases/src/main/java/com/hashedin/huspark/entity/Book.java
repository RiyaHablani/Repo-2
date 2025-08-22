// Package declaration - defines the namespace for this book entity class
package com.hashedin.huspark.entity;

// Import for JPA persistence annotations - provides database mapping capabilities
import jakarta.persistence.*;
// Import for @NotBlank validation - ensures required string fields are not empty
import jakarta.validation.constraints.NotBlank;
// Import for @NotNull validation - ensures required object fields are not null
import jakarta.validation.constraints.NotNull;
// Import for Lombok @AllArgsConstructor - generates constructor with all parameters
import lombok.AllArgsConstructor;
// Import for Lombok @Data - generates getters, setters, toString, equals, and hashCode
import lombok.Data;
// Import for Lombok @NoArgsConstructor - generates default constructor with no parameters
import lombok.NoArgsConstructor;

// Import for LocalDateTime - used for tracking creation and modification timestamps
import java.time.LocalDateTime;

// @Entity annotation - marks this class as a JPA entity that maps to a database table
@Entity
// @Table annotation - specifies the database table name as "books"
@Table(name = "books")
// @Data annotation - Lombok annotation that generates boilerplate code (getters, setters, etc.)
@Data
// @NoArgsConstructor annotation - generates a default constructor for JPA and framework usage
@NoArgsConstructor
// @AllArgsConstructor annotation - generates constructor with all field parameters for testing
@AllArgsConstructor
// Class declaration - represents a book in the library catalog system
// This entity manages all book-related information including availability and borrowing rules
public class Book {

    // @Id annotation - marks this field as the primary key of the books table
    @Id
    // @GeneratedValue annotation - configures automatic ID generation using database auto-increment
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Primary key field - unique identifier for each book in the library catalog
    private Long id;

    // @NotBlank annotation - validation ensuring title is not null, empty, or whitespace-only
    @NotBlank
    // @Column annotation - maps to "title" column in database, marked as required
    @Column(name = "title", nullable = false)
    // Book title - the main name/title of the book for catalog display and search
    private String title;

    // @NotBlank annotation - ensures author field is not empty (required for cataloging)
    @NotBlank
    // @Column annotation - maps to "author" column, required field for book identification
    @Column(name = "author", nullable = false)
    // Book author - the writer/creator of the book for catalog organization and search
    private String author;

    // @Column annotation - maps to "isbn" column with unique constraint
    // unique = true prevents duplicate ISBN entries in the catalog
    @Column(name = "isbn", unique = true)
    // International Standard Book Number - global unique identifier for book editions
    // Optional field as some older books may not have ISBNs
    private String isbn;

    // @NotBlank annotation - ensures barcode is provided (required for physical book tracking)
    @NotBlank
    // @Column annotation - maps to "barcode" column with unique constraint and not-null requirement
    // unique = true ensures each physical book copy has a unique barcode for scanning
    @Column(name = "barcode", nullable = false, unique = true)
    // Library-specific barcode - unique identifier for quick book scanning during borrowing/returning
    // Essential for staff to quickly identify and process books at checkout/return counters
    private String barcode;

    // @NotNull annotation - ensures availability status is always set (required for business logic)
    @NotNull
    // @Enumerated annotation - stores enum as string in database for readability
    // EnumType.STRING stores the enum name rather than ordinal number
    @Enumerated(EnumType.STRING)
    // @Column annotation - maps to "availability_status" column, cannot be null
    @Column(name = "availability_status", nullable = false)
    // Current availability status - tracks whether book can be borrowed, is checked out, etc.
    // Defaults to AVAILABLE for new books added to the catalog
    private BookStatus availabilityStatus = BookStatus.AVAILABLE;

    // @Column annotation - maps to "description" column using TEXT type for longer content
    // columnDefinition = "TEXT" allows for book summaries and detailed descriptions
    @Column(name = "description", columnDefinition = "TEXT")
    // Book description - summary or synopsis of the book content for user browsing
    private String description;

    // @Column annotation - maps to "publication_year" column, optional field
    @Column(name = "publication_year")
    // Year the book was published - used for cataloging and search filtering
    private Integer publicationYear;

    // @Column annotation - maps to "publisher" column for publishing company information
    @Column(name = "publisher")
    // Publishing company - organization that published the book
    private String publisher;

    // @Column annotation - maps to "genre" column for book categorization
    @Column(name = "genre")
    // Book genre/category - used for organization and recommendation systems
    // Examples: Fiction, Non-Fiction, Science, History, etc.
    private String genre;

    // @Column annotation - maps to "max_borrowing_days" column for borrowing period configuration
    @Column(name = "max_borrowing_days")
    // Maximum borrowing period for this book - defaults to 14 days
    // Can be customized per book (e.g., reference books might have shorter periods)
    private Integer maxBorrowingDays = 14; // Default borrowing period

    // @Column annotation - maps to "is_borrowable" column for borrowing permission flag
    @Column(name = "is_borrowable")
    // Flag indicating whether this book can be borrowed - defaults to true
    // Set to false for reference books, damaged books, or rare collections
    private Boolean isBorrowable = true; // Default to borrowable

    // @Column annotation - maps to "created_at" column, required for audit tracking
    @Column(name = "created_at", nullable = false)
    // Timestamp when the book record was created in the system - for audit trails
    private LocalDateTime createdAt;

    // @Column annotation - maps to "updated_at" column for modification tracking
    @Column(name = "updated_at")
    // Timestamp when the book record was last modified - for change tracking
    private LocalDateTime updatedAt;

    // @PrePersist annotation - JPA lifecycle callback executed before entity is saved to database
    @PrePersist
    // Lifecycle method - automatically sets creation and update timestamps when book is first saved
    protected void onCreate() {
        // Set creation timestamp to current time when book is first added to catalog
        createdAt = LocalDateTime.now();
        // Set update timestamp to current time for initial creation
        updatedAt = LocalDateTime.now();
    }

    // @PreUpdate annotation - JPA lifecycle callback executed before entity updates are saved
    @PreUpdate
    // Lifecycle method - automatically updates the modification timestamp when book data changes
    protected void onUpdate() {
        // Update the modification timestamp whenever book information is changed
        // This provides an audit trail of when book details were last modified
        updatedAt = LocalDateTime.now();
    }
}
