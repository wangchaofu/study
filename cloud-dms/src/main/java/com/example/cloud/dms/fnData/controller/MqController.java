package com.example.cloud.dms.fnData.controller;

import com.example.cloud.dms.fnData.service.Impl.RedisZSetQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mq")
public class MqController {
    private final RedisZSetQueueService queueService;

    @PostMapping("/delay")
    public String sendDelayMessage(@RequestParam("topic") String topic,
                                   @RequestParam("body") String body,
                                   @RequestParam(value = "seconds", defaultValue = "5") Integer seconds) {
        return queueService.send(topic, body, Duration.ofSeconds(seconds));
    }
}
