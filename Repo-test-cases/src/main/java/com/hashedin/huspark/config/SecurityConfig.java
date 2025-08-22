// Package declaration - defines the namespace for Spring Security configuration classes
package com.hashedin.huspark.config;

// Import for JWT utility class - handles JWT token generation and validation
import com.hashedin.huspark.util.JwtUtil;
// Import for Lombok @RequiredArgsConstructor - generates constructor for dependency injection
import lombok.RequiredArgsConstructor;
// Import for @Bean annotation - marks methods that produce Spring-managed beans
import org.springframework.context.annotation.Bean;
// Import for @Configuration annotation - marks this class as a source of bean definitions
import org.springframework.context.annotation.Configuration;
// Import for AuthenticationManager interface - manages authentication processes
import org.springframework.security.authentication.AuthenticationManager;
// Import for AuthenticationProvider interface - defines authentication strategy
import org.springframework.security.authentication.AuthenticationProvider;
// Import for DaoAuthenticationProvider - authenticates against UserDetailsService
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
// Import for AuthenticationConfiguration - provides access to authentication manager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
// Import for @EnableMethodSecurity - enables method-level security with @PreAuthorize
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// Import for HttpSecurity builder - fluent API for configuring web-based security
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// Import for @EnableWebSecurity - enables Spring Security web security support
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// Import for AbstractHttpConfigurer - base class for HTTP security configurers
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
// Import for SessionCreationPolicy enum - defines session creation strategy
import org.springframework.security.config.http.SessionCreationPolicy;
// Import for UserDetailsService interface - loads user-specific data during authentication
import org.springframework.security.core.userdetails.UserDetailsService;
// Import for PasswordEncoder interface - encodes passwords for secure storage
import org.springframework.security.crypto.password.PasswordEncoder;
// Import for SecurityFilterChain - defines the security filter chain for requests
import org.springframework.security.web.SecurityFilterChain;
// Import for UsernamePasswordAuthenticationFilter - standard authentication filter
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// @Configuration annotation - marks this class as a configuration class for Spring beans
@Configuration
// @EnableWebSecurity annotation - enables Spring Security web security features
@EnableWebSecurity
// @EnableMethodSecurity annotation - enables method-level security with annotations like @PreAuthorize
// This allows controllers to use @PreAuthorize for role-based access control
@EnableMethodSecurity
// @RequiredArgsConstructor annotation - generates constructor for final fields (dependency injection)
@RequiredArgsConstructor
// Class declaration - configures Spring Security for the library management system
// This class sets up JWT-based authentication, authorization rules, and security filters
public class SecurityConfig {

    // Dependency injection field - service for loading user details during authentication
    private final UserDetailsService userDetailsService;
    // Dependency injection field - encoder for password hashing and verification
    private final PasswordEncoder passwordEncoder;

    // @Bean annotation - creates a Spring-managed bean for JWT authentication filter
    @Bean
    // Method to create and configure JWT authentication filter bean
    // This filter processes JWT tokens in incoming requests for authentication
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        // Return new instance of JWT filter with required dependencies
        // JwtUtil handles token parsing and validation, UserDetailsService loads user data
        return new JwtAuthenticationFilter(jwtUtil, userDetailsService);
    }

    // @Bean annotation - creates the main security filter chain bean
    @Bean
    // Method to configure the security filter chain - defines how HTTP requests are secured
    // HttpSecurity parameter provides fluent API for security configuration
    // JwtAuthenticationFilter parameter is the custom JWT filter created above
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthFilter) throws Exception {
        // Configure HTTP security using fluent API pattern
        http
                // Disable CSRF protection - not needed for stateless JWT-based API
                // CSRF protection is designed for session-based authentication, not JWT
                .csrf(AbstractHttpConfigurer::disable)
                // Configure session management for stateless operation
                .sessionManagement(session -> session
                        // Set session creation policy to STATELESS
                        // This prevents Spring Security from creating or using HTTP sessions
                        // All authentication state is stored in JWT tokens instead
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // Configure authorization rules for HTTP requests
                .authorizeHttpRequests(auth -> auth
                        // Allow unrestricted access to test endpoints for development/testing
                        .requestMatchers("/test/**").permitAll()
                        // Allow unrestricted access to authentication endpoints (register/login)
                        // These endpoints need to be public so users can authenticate initially
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        // Allow unrestricted access to Swagger/OpenAPI documentation endpoints
                        // This enables developers and API consumers to view API documentation
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/api-docs/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**").permitAll()
                        // Allow unrestricted access to Spring Boot Actuator endpoints for monitoring
                        .requestMatchers("/actuator/**").permitAll()
                        // Require authentication for all other requests
                        // Any endpoint not explicitly permitted above requires valid authentication
                        .anyRequest().authenticated()
                )
                // Set the authentication provider for validating credentials
                .authenticationProvider(authenticationProvider())
                // Add JWT authentication filter before the standard username/password filter
                // This ensures JWT tokens are processed before traditional authentication methods
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Build and return the configured security filter chain
        return http.build();
    }

    // @Bean annotation - creates authentication provider bean for validating user credentials
    @Bean
    // Method to create and configure the authentication provider
    // This provider handles the actual authentication logic using UserDetailsService
    public AuthenticationProvider authenticationProvider() {
        // Create Data Access Object authentication provider
        // DaoAuthenticationProvider authenticates users against a UserDetailsService
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        // Set the user details service for loading user information during authentication
        authProvider.setUserDetailsService(userDetailsService);
        // Set the password encoder for verifying password hashes during authentication
        authProvider.setPasswordEncoder(passwordEncoder);
        // Return the configured authentication provider
        return authProvider;
    }

    // @Bean annotation - creates authentication manager bean for managing authentication process
    @Bean
    // Method to create authentication manager using Spring's authentication configuration
    // AuthenticationConfiguration provides access to the global authentication manager
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // Return the authentication manager from Spring's configuration
        // This manager coordinates the authentication process using configured providers
        return config.getAuthenticationManager();
    }
}
