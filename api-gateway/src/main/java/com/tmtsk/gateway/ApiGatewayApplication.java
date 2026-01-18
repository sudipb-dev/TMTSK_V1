package com.tmtsk.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway Application - Entry point
 * Handles routing, authentication, rate limiting, and cross-cutting concerns
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.tmtsk.gateway", "com.tmtsk.common"})
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
