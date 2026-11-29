package com.example.server.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.server.service.AuthService;

@Configuration
public class DemoUserConfig {
    @Bean
    CommandLineRunner seedDemoUsers(AuthService authService) {
        return args -> {
            authService.createDemoUser("admin", "admin123", "System Admin", "ADMIN", "All branches");
            authService.createDemoUser("orders", "orders123", "Order Manager", "ORDER_MANAGER", "All branches");
            authService.createDemoUser("inspector", "inspect123", "Site Inspector", "SITE_INSPECTOR", "Homagama");
            authService.createDemoUser("production", "production123", "Production Staff", "PRODUCTION_STAFF", "Homagama");
            authService.createDemoUser("delivery", "delivery123", "Delivery Staff", "DELIVERY_INSTALLATION_STAFF", "Kotte");
        };
    }
}
