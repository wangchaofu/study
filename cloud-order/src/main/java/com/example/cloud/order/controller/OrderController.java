package com.example.cloud.order.controller;

import com.example.cloud.order.client.UserClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final UserClient userClient;

    @GetMapping("/order/hello")
    public String hello() {
        String userResult = userClient.hello();
        return "hello cloud-order, call result: " + userResult;
    }
}
