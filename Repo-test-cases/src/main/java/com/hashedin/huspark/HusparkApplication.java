// Package declaration - defines the namespace for this class within the project structure
package com.hashedin.huspark;

// Import statement for SpringApplication class - provides static methods to bootstrap Spring Boot applications
import org.springframework.boot.SpringApplication;
// Import statement for @SpringBootApplication annotation - combines @Configuration, @EnableAutoConfiguration, and @ComponentScan
import org.springframework.boot.autoconfigure.SpringBootApplication;
// Import statement for @EnableScheduling annotation - enables Spring's scheduled task execution capability
import org.springframework.scheduling.annotation.EnableScheduling;

// @SpringBootApplication annotation - marks this as a Spring Boot application and enables auto-configuration
// This annotation combines three important annotations:
// 1. @Configuration - indicates this class can be used as a source of bean definitions
// 2. @EnableAutoConfiguration - enables Spring Boot's auto-configuration mechanism
// 3. @ComponentScan - enables component scanning to find and register Spring beans
@SpringBootApplication
// @EnableScheduling annotation - enables Spring's scheduled task execution capability
// This allows methods annotated with @Scheduled to run at fixed intervals or cron expressions
// Essential for the notification system that sends overdue reminders and due date notifications
@EnableScheduling
// Main application class declaration - serves as the entry point for the Spring Boot application
public class HusparkApplication {

    // Main method - standard Java application entry point
    // This method is called when the application starts and initializes the Spring Boot application
    public static void main(String[] args) {
        // SpringApplication.run() method call - bootstraps and starts the Spring Boot application
        // First parameter: HusparkApplication.class - tells Spring which class contains the configuration
        // Second parameter: args - command line arguments passed to the application
        // This method creates the Spring application context, starts the embedded web server,
        // and makes the application ready to handle HTTP requests
        SpringApplication.run(HusparkApplication.class, args);
    }

}

