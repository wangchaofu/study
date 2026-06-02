package com.example.cloud.order.controller;
import com.example.cloud.common.mq.OrderCreatedMessage;
import com.example.cloud.order.config.OrderEventMqConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单异步化演示
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/order/event")
public class OrderEventController {
    private final RabbitTemplate rabbitTemplate;

    /**
     * 模拟创建订单
     *
     * order 服务只负责：
     * 1. 创建订单
     * 2. 发布“订单已创建”事件
     *
     * 它不直接调用短信、日志、积分服务。
     */
    @PostMapping("/create")
    public String createOrder() {
        OrderCreatedMessage message = new OrderCreatedMessage();
        message.setOrderId(ThreadLocalRandom.current().nextLong(100000, 999999));
        message.setUserId(1001L);
        message.setAmount(new BigDecimal("99.90"));
        message.setCreateTime(LocalDateTime.now());

        rabbitTemplate.convertAndSend(
                OrderEventMqConfig.ORDER_EVENT_EXCHANGE,
                OrderEventMqConfig.ORDER_CREATED_ROUTING_KEY,
                message
        );

        return "订单创建成功，订单事件已发布，orderId=" + message.getOrderId();
    }
}
