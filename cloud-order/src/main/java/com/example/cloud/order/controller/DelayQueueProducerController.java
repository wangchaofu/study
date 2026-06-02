package com.example.cloud.order.controller;
import com.example.cloud.order.config.DelayQueueConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mq/delay")
public class DelayQueueProducerController {
    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送延迟消息
     *
     * 消息不会立刻被消费。
     * 它会先进入 delay.queue，
     * 等 10 秒 TTL 过期后，
     * 再进入 real.queue 被消费者消费。
     */
    @GetMapping("/send")
    public String sendDelayMessage() {
        String message = "这是一条延迟 10 秒消费的消息";

        rabbitTemplate.convertAndSend(
                DelayQueueConfig.DELAY_EXCHANGE,
                DelayQueueConfig.DELAY_ROUTING_KEY,
                message
        );

        return "延迟消息已发送，10 秒后消费";
    }
}
