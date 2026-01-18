package com.tmtsk.login;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * Login Service Application - Entry point
 * Handles user authentication and registration
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.tmtsk.login", "com.tmtsk.common"})
public class LoginServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoginServiceApplication.class, args);
    }
}
