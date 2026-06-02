package com.example.cloud.order.controller;
import com.example.cloud.order.config.WorkQueueConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mq/work")
public class WorkQueueController {
    private final RabbitTemplate rabbitTemplate;

    /**
     * 一次发送 10 条消息到 work.queue。
     *
     * convertAndSend(queueName, message)
     * 这种写法使用 RabbitMQ 默认交换机。
     * 默认交换机会根据 queueName 直接把消息路由到同名队列。
     */
    @GetMapping("/send")
    public String sendWorkMessages() {
        for (int i = 1; i <= 10; i++) {
            String message = "任务消息-" + i;
            rabbitTemplate.convertAndSend(WorkQueueConfig.WORK_QUEUE, message);
        }

        return "已发送 10 条 Work Queue 消息";
    }

    /**
     * 一次发送 10 条消息到 work.queue。
     *
     * convertAndSend(queueName, message)
     * 这种写法使用 RabbitMQ 默认交换机。
     * 默认交换机会根据 queueName 直接把消息路由到同名队列。
     */
    @GetMapping("/send/fail")
    public String sendFailWorkMessages() {
        rabbitTemplate.convertAndSend(WorkQueueConfig.WORK_QUEUE, "任务消息-fail");
        return "已发送 任务消息-fail";
    }
}
