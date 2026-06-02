package com.example.cloud.order.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @Value("${study.user.name}")
    private String userName;

    @GetMapping("/user/config")
    public String config() {
        return userName;
    }

    @GetMapping("/user/hello")
    public String hello() {
        return "hello cloud-user";
    }
}
