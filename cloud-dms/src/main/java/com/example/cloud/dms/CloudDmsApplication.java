package com.example.cloud.dms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CloudDmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CloudDmsApplication.class, args);
    }
}
