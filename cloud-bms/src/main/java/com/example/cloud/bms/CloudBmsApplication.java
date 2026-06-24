package com.example.cloud.bms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 财务预算服务启动类。
 */
@SpringBootApplication
@EnableDiscoveryClient
public class CloudBmsApplication {

    /**
     * 启动财务预算服务。
     */
    public static void main(String[] args) {
        SpringApplication.run(CloudBmsApplication.class, args);
    }

}
