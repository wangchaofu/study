package com.example.cloud.order.controller;

import com.example.cloud.order.config.DeadLetterQueueConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mq/dead")
public class DeadLetterProducerController {
    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送一条正常消息
     */
    @GetMapping("/send")
    public String send() {
        rabbitTemplate.convertAndSend(
                DeadLetterQueueConfig.NORMAL_EXCHANGE,
                DeadLetterQueueConfig.NORMAL_ROUTING_KEY,
                "这是一条会消费失败并进入死信队列的消息"
        );

        return "死信测试消息已发送";
    }
}
