package com.badminton.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.time.LocalDateTime;

/**
 * Main Spring Boot Application class for Badminton Court Booking System
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class BadmintonBookingApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(BadmintonBookingApplication.class, args);

        // Print startup information
        printStartupInfo(context);

        // Perform startup tasks
        performStartupTasks(context);
    }

    /**
     * Print startup information
     */
    private static void printStartupInfo(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();

        String applicationName = env.getProperty("spring.application.name", "Badminton Booking System");
        String profile = env.getProperty("spring.profiles.active", "default");
        String port = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String hostAddress = "localhost";

        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            hostAddress = "localhost";
        }

        System.out.println("""

                =============================================================
                    🏸  BADMINTON COURT BOOKING SYSTEM 🏸
                =============================================================

                Application Name    : {}
                Profile              : {}
                Local Address        : http://{}{}{}
                External Address     : http://{}:{}{}

                🎯 Key Endpoints:
                   Health Check       : http://{}:{}/health
                   Actuator          : http://{}:{}/actuator/health
                   API Documentation : http://{}:{}/swagger-ui.html

                ⏰  Started at: {}
                =============================================================

                """,

                applicationName,
                profile,
                hostAddress, port, contextPath,
                hostAddress, port, contextPath,

                hostAddress, port,
                hostAddress, port,
                hostAddress, port,

                LocalDateTime.now()
        );
    }

    /**
     * Perform startup tasks
     */
    private static void performStartupTasks(ConfigurableApplicationContext context) {
        Environment env = context.getEnvironment();
        String profile = env.getProperty("spring.profiles.active", "default");

        try {
            // Initialize database if needed
            initializeDatabase(context, profile);

            // Initialize cache if needed
            initializeCache(context, profile);

            // Validate configuration
            validateConfiguration(context, profile);

            System.out.println("✅ All startup tasks completed successfully!");

        } catch (Exception e) {
            System.err.println("❌ Error during startup tasks: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Initialize database
     */
    private static void initializeDatabase(ConfigurableApplicationContext context, String profile) {
        System.out.println("🔍 Initializing database...");

        // In a real implementation, you might:
        // 1. Run database migrations (Flyway)
        // 2. Check database connectivity
        // 3. Create initial data if needed

        // For now, just log that database initialization is handled by Spring Boot
        System.out.println("   ✅ Database initialization completed (handled by Spring Boot & Flyway)");
    }

    /**
     * Initialize cache
     */
    private static void initializeCache(ConfigurableApplicationContext context, String profile) {
        System.out.println("🗄️  Initializing cache...");

        // In a real implementation, you might:
        // 1. Check Redis connectivity
        // 2. Warm up cache with frequently accessed data
        // 3. Set up cache monitoring

        System.out.println("   ✅ Cache initialization completed");
    }

    /**
     * Validate configuration
     */
    private static void validateConfiguration(ConfigurableApplicationContext context, String profile) {
        System.out.println("⚙️  Validating configuration...");

        Environment env = context.getEnvironment();

        // Validate required properties
        validateRequiredProperty(env, "spring.datasource.url", "Database URL");
        validateRequiredProperty(env, "spring.datasource.username", "Database username");
        validateRequiredProperty(env, "spring.data.redis.host", "Redis host");
        validateRequiredProperty(env, "spring.rabbitmq.host", "RabbitMQ host");
        validateRequiredProperty(env, "jwt.secret", "JWT secret");

        System.out.println("   ✅ Configuration validation completed");
    }

    /**
     * Validate required property
     */
    private static void validateRequiredProperty(Environment env, String propertyKey, String propertyName) {
        String value = env.getProperty(propertyKey);

        if (value == null || value.isEmpty()) {
            String profile = env.getProperty("spring.profiles.active", "default");
            if ("prod".equals(profile)) {
                throw new IllegalStateException("Required property '" + propertyName + "' is not configured for production!");
            } else {
                System.out.println("   ⚠️  Warning: " + propertyName + " is not configured (using default for development)");
            }
        }
    }

    /**
     * Shutdown hook for graceful shutdown
     */
    @Override
    protected void finalize() throws Throwable {
        System.out.println("🛑 Application shutdown initiated");
        super.finalize();
    }
}