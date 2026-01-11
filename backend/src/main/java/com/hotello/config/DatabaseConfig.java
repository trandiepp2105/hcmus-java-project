package com.hotello.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Database Configuration
 * Cấu hình JPA và entity scanning
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.hotello.modules.*.repository")
@EntityScan(basePackages = "com.hotello.modules.*.model")
@EnableJpaAuditing
@EnableTransactionManagement
public class DatabaseConfig {
    // JPA configuration
    // Spring Boot auto-configuration sẽ tự động cấu hình DataSource từ application.properties
}
