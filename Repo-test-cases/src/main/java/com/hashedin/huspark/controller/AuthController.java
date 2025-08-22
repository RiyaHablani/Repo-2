// Package declaration - defines the namespace for this REST controller class
package com.hashedin.huspark.controller;

// Import for AuthResponse DTO - represents the response structure for authentication operations
import com.hashedin.huspark.dto.AuthResponse;
// Import for UserLoginRequest DTO - represents the request structure for user login
import com.hashedin.huspark.dto.UserLoginRequest;
// Import for UserRegistrationRequest DTO - represents the request structure for user registration
import com.hashedin.huspark.dto.UserRegistrationRequest;
// Import for UserService - business logic layer service for user operations
import com.hashedin.huspark.service.UserService;
// Import for @Valid annotation - enables validation of request body parameters
import jakarta.validation.Valid;
// Import for Lombok @RequiredArgsConstructor - generates constructor for final fields
import lombok.RequiredArgsConstructor;
// Import for HttpStatus enum - provides standard HTTP status codes
import org.springframework.http.HttpStatus;
// Import for ResponseEntity class - represents the entire HTTP response including status code
import org.springframework.http.ResponseEntity;
// Import for Spring Web annotations - @RestController, @RequestMapping, @PostMapping, @RequestBody
import org.springframework.web.bind.annotation.*;

// @RestController annotation - combines @Controller and @ResponseBody
// Marks this class as a REST controller that handles HTTP requests and returns JSON responses
@RestController
// @RequestMapping annotation - defines the base URL path for all endpoints in this controller
// All endpoints in this controller will be prefixed with "/api/auth"
@RequestMapping("/api/auth")
// @RequiredArgsConstructor annotation - Lombok annotation that generates a constructor
// with required arguments (final fields and fields marked with @NonNull)
@RequiredArgsConstructor
// Class declaration for authentication controller - handles user registration and login operations
public class AuthController {

    // Dependency injection field - UserService instance for handling user business logic
    // Final keyword ensures this field is immutable and must be initialized in constructor
    private final UserService userService;

    // @PostMapping annotation - maps HTTP POST requests to "/api/auth/register" endpoint
    // This endpoint handles user registration requests
    @PostMapping("/register")
    // Method declaration for user registration endpoint
    // @Valid annotation - triggers validation of the request body using JSR-303 annotations
    // @RequestBody annotation - binds the HTTP request body to the UserRegistrationRequest parameter
    // ResponseEntity<AuthResponse> - wraps the response with HTTP status code and headers
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        // Call UserService to process the registration request and return authentication response
        // This includes creating the user, generating JWT token, and preparing response DTO
        AuthResponse response = userService.registerUser(request);
        // Return HTTP response with 201 CREATED status code and AuthResponse body
        // HttpStatus.CREATED (201) indicates successful resource creation
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // @PostMapping annotation - maps HTTP POST requests to "/api/auth/login" endpoint
    // This endpoint handles user authentication/login requests
    @PostMapping("/login")
    // Method declaration for user login endpoint
    // @Valid annotation - validates the login request structure and constraints
    // @RequestBody annotation - deserializes HTTP request body JSON into UserLoginRequest object
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody UserLoginRequest request) {
        // Call UserService to authenticate user credentials and generate JWT token
        // This validates email/password combination and returns authentication response
        AuthResponse response = userService.loginUser(request);
        // Return HTTP response with 200 OK status code and AuthResponse body
        // ResponseEntity.ok() is a convenience method for creating 200 OK responses
        return ResponseEntity.ok(response);
    }
}
