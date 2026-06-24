package com.example.cloud.order.controller;
import com.example.cloud.common.mq.OrderCreatedMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import static com.example.cloud.common.mq.OrderEventMqNames.ORDER_CREATED_ROUTING_KEY;
import static com.example.cloud.common.mq.OrderEventMqNames.ORDER_EVENT_EXCHANGE;

/**
 * 订单事件发布接口。
 *
 * <p>这个 Controller 用来演示“服务内完成订单创建后，通过 MQ 发布领域事件”的模式。
 * 在真实业务中，订单落库和消息发送通常还需要结合本地消息表、事务消息或可靠投递机制；
 * 当前示例重点放在服务解耦：订单服务只广播“订单已创建”，不直接关心短信、积分、日志等后续处理。</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/order/event")
public class OrderEventController {

    /**
     * Spring AMQP 提供的消息发送模板。
     *
     * <p>这里发送的是 Java 对象，具体 JSON 序列化由各服务中的
     * RabbitMessageConverterConfig 配置负责。</p>
     */
    private final RabbitTemplate rabbitTemplate;

    /**
     * 模拟创建订单并发布“订单已创建”事件。
     *
     * <p>order 服务只负责两件事：
     * 1. 创建订单；
     * 2. 发布“订单已创建”事件。</p>
     *
     * <p>它不直接调用短信、日志、积分服务。这样下游服务增加或减少时，
     * 订单服务不用修改同步调用链，只需要由新的消费者订阅同一个事件。</p>
     */
    @PostMapping("/create")
    public String createOrder() {
        OrderCreatedMessage message = new OrderCreatedMessage();

        // 为了让接口每次调用都有不同结果，这里随机生成订单号。
        // 真实项目中一般由数据库、雪花算法或号段服务生成业务 ID。
        message.setOrderId(ThreadLocalRandom.current().nextLong(100000, 999999));
        message.setUserId(1001L);
        message.setAmount(new BigDecimal("99.90"));
        message.setCreateTime(LocalDateTime.now());

        // convertAndSend(exchange, routingKey, message)：
        // 先把消息发到订单事件交换机，再由 RabbitMQ 根据 routingKey 投递到绑定的队列。
        rabbitTemplate.convertAndSend(
                ORDER_EVENT_EXCHANGE,
                ORDER_CREATED_ROUTING_KEY,
                message
        );

        return "订单创建成功，订单事件已发布，orderId=" + message.getOrderId();
    }
}
