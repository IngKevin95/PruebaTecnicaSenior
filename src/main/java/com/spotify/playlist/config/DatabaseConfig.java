package com.spotify.playlist.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Database configuration for JPA and repositories.
 * Enables automatic auditing of entities (createdAt, updatedAt).
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.spotify.playlist.repository")
@EnableJpaAuditing
public class DatabaseConfig {

    /**
     * H2 In-Memory Database Configuration:
     * - Spring Boot auto-configures H2 datasource when spring-boot-starter-data-jpa is present
     * - Properties in application.yml:
     *   spring:
     *     datasource:
     *       url: jdbc:h2:mem:playlist_db
     *       driver-class-name: org.h2.Driver
     *       username: sa
     *       password: (empty)
     *     jpa:
     *       hibernate:
     *         ddl-auto: create-drop  // Creates schema on startup, drops on shutdown
     *       show-sql: false
     *       properties:
     *         hibernate.format_sql: true
     *     h2:
     *       console:
     *         enabled: true         // H2 console at /h2-console
     *
     * Benefits:
     * - No external database required for testing/demo
     * - In-memory performance (nanosecond latency)
     * - Auto-schema creation via JPA annotations
     * - Perfect for learning and proof-of-concept
     *
     * Production considerations:
     * - Replace with PostgreSQL/MySQL for persistence
     * - Use spring.jpa.hibernate.ddl-auto: validate for production
     * - Enable connection pooling with HikariCP (auto-configured)
     */
}
