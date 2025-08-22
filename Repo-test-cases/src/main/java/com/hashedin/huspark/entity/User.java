// Package declaration - defines the namespace for this entity class
package com.hashedin.huspark.entity;

// Import for JPA persistence annotations - @Entity, @Table, @Id, @GeneratedValue, @Column, @Enumerated
import jakarta.persistence.*;
// Import for email validation constraint - ensures proper email format
import jakarta.validation.constraints.Email;
// Import for not blank validation constraint - ensures required fields are not empty
import jakarta.validation.constraints.NotBlank;

// Import for Lombok @AllArgsConstructor annotation - generates constructor with all parameters
import lombok.AllArgsConstructor;
// Import for Lombok @Data annotation - generates getters, setters, toString, equals, and hashCode methods
import lombok.Data;
// Import for Lombok @NoArgsConstructor annotation - generates default constructor with no parameters
import lombok.NoArgsConstructor;
// Import for Spring Security GrantedAuthority interface - represents user authorities/permissions
import org.springframework.security.core.GrantedAuthority;
// Import for SimpleGrantedAuthority class - basic implementation of GrantedAuthority interface
import org.springframework.security.core.authority.SimpleGrantedAuthority;
// Import for UserDetails interface - core interface for Spring Security user information
import org.springframework.security.core.userdetails.UserDetails;

// Import for LocalDateTime class - used for storing date and time information
import java.time.LocalDateTime;
// Import for Collection interface - used for returning user authorities
import java.util.Collection;
// Import for Collections utility class - provides static methods for collection operations
import java.util.Collections;

// @Entity annotation - marks this class as a JPA entity that will be mapped to a database table
@Entity
// @Table annotation - specifies the database table name for this entity (maps to "users" table)
@Table(name = "users")
// @Data annotation - Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
@Data
// @NoArgsConstructor annotation - Lombok annotation that generates a default constructor with no parameters
@NoArgsConstructor
// @AllArgsConstructor annotation - Lombok annotation that generates constructor with all field parameters
@AllArgsConstructor
// Class declaration implementing UserDetails interface - enables Spring Security integration
// UserDetails interface provides core user information required by Spring Security framework
public class User implements UserDetails {

    // @Id annotation - marks this field as the primary key of the entity
    @Id
    // @GeneratedValue annotation - specifies that the value should be generated automatically
    // GenerationType.IDENTITY strategy uses auto-increment feature of the database
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Primary key field - unique identifier for each user record in the database
    private Long id;

    // @NotBlank annotation - validation constraint ensuring the field is not null, empty, or whitespace-only
    @NotBlank
    // @Column annotation - maps this field to the "name" column in the database table
    // nullable = false ensures the database column cannot contain null values
    @Column(name = "name", nullable = false)
    // User's full name - required field for user identification and display purposes
    private String name;

    // @NotBlank annotation - ensures email field is not empty (required for authentication)
    @NotBlank
    // @Email annotation - validates that the field contains a properly formatted email address
    @Email
    // @Column annotation - maps to "email" column with unique constraint and not-null requirement
    // unique = true ensures no two users can have the same email address
    @Column(name = "email", nullable = false, unique = true)
    // User's email address - serves as the unique username for authentication
    private String email;

    // @NotBlank annotation - ensures password field is not empty (required for authentication)
    @NotBlank
    // @Column annotation - maps to "password" column, marked as non-nullable for security
    @Column(name = "password", nullable = false)
    // User's password - stored as BCrypt hash for security (never stored as plaintext)
    private String password;

    // @Enumerated annotation - specifies how enum values should be stored in database
    // EnumType.STRING stores the enum name as string (more readable than ordinal numbers)
    @Enumerated(EnumType.STRING)
    // @Column annotation - maps to "role" column, cannot be null
    @Column(name = "role", nullable = false)
    // User's role - determines access permissions, defaults to MEMBER for new users
    private Role role = Role.MEMBER;

    // @Column annotation - maps to "phone" column, nullable (optional field)
    @Column(name = "phone")
    // User's phone number - optional field for contact information and SMS notifications
    private String phone;

    // @Column annotation - maps to "address" column, nullable (optional field)
    @Column(name = "address")
    // User's address - optional field for contact information and physical mail
    private String address;

    // @Column annotation - maps to "max_books_allowed" column for borrowing limit enforcement
    @Column(name = "max_books_allowed")
    // Maximum number of books this user can borrow simultaneously - defaults to 5
    // Can be customized per user (VIP users might have higher limits)
    private Integer maxBooksAllowed = 5; // Default limit

    // @Column annotation - maps to "total_books_borrowed" column for statistics tracking
    @Column(name = "total_books_borrowed")
    // Total count of books this user has borrowed throughout their history - for analytics
    private Integer totalBooksBorrowed = 0;

    // @Column annotation - maps to "overdue_count" column for tracking late returns
    @Column(name = "overdue_count")
    // Count of how many times this user has returned books late - for penalties and restrictions
    private Integer overdueCount = 0;

    // @Column annotation - maps to "last_borrowing_date" column for activity tracking
    @Column(name = "last_borrowing_date")
    // Timestamp of the user's most recent book borrowing - used for inactive user detection
    private LocalDateTime lastBorrowingDate;

    // UserDetails implementation methods - required by Spring Security framework
    // These methods provide user authentication and authorization information to Spring Security

    // Method to return user's authorities (roles/permissions) for Spring Security
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Returns a single authority based on the user's role with "ROLE_" prefix (Spring Security convention)
        // Example: MEMBER role becomes "ROLE_MEMBER" authority
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // Method to return the username for Spring Security authentication
    @Override
    public String getUsername() {
        // Uses email as username since it's unique and user-friendly
        return email;
    }

    // Method to check if the user account is not expired
    @Override
    public boolean isAccountNonExpired() {
        // Returns true - accounts don't expire in this system (could be enhanced for temporary accounts)
        return true;
    }

    // Method to check if the user account is not locked
    @Override
    public boolean isAccountNonLocked() {
        // Returns true - account locking not implemented (could be enhanced for security after failed attempts)
        return true;
    }

    // Method to check if the user credentials (password) are not expired
    @Override
    public boolean isCredentialsNonExpired() {
        // Returns true - passwords don't expire in this system (could be enhanced for password aging)
        return true;
    }

    // Method to check if the user account is enabled
    @Override
    public boolean isEnabled() {
        // Returns true - all user accounts are enabled (could be enhanced for account deactivation)
        return true;
    }
}
