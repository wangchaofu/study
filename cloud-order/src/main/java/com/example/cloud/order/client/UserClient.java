package com.example.cloud.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "cloud-user")
public interface UserClient {

    @GetMapping("/user/hello")
    String hello();
}
