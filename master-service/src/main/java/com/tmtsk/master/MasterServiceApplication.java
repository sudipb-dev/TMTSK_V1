package com.tmtsk.master;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * Master Service Application - Entry point
 * Handles master data management
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.tmtsk.master", "com.tmtsk.common"})
public class MasterServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MasterServiceApplication.class, args);
    }
}
