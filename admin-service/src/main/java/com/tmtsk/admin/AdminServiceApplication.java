package com.tmtsk.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * Admin Service Application - Entry point
 * Handles user, group, role and permission management
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.tmtsk.admin", "com.tmtsk.common"})
public class AdminServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}
