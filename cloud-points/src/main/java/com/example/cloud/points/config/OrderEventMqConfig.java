package com.example.cloud.points.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 订单事件 MQ 配置
 *
 * 一个订单事件，通过 TopicExchange 分发给多个业务队列。
 */
@Configuration
public class OrderEventMqConfig {
    /**
     * 订单事件交换机
     */
    public static final String ORDER_EVENT_EXCHANGE = "order.event.exchange";

    /**
     * 订单创建事件 routingKey
     */
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";

    /**
     * DMS 服务消费：短信通知队列
     */
    public static final String ORDER_SMS_QUEUE = "order.sms.queue";

    /**
     * DMS 服务消费：日志记录队列
     */
    public static final String ORDER_LOG_QUEUE = "order.log.queue";

    /**
     * points 服务消费：积分发放队列
     */
    public static final String ORDER_POINTS_QUEUE = "order.points.queue";

    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange(ORDER_EVENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderSmsQueue() {
        return QueueBuilder.durable(ORDER_SMS_QUEUE).build();
    }

    @Bean
    public Queue orderLogQueue() {
        return QueueBuilder.durable(ORDER_LOG_QUEUE).build();
    }

    @Bean
    public Queue orderPointsQueue() {
        return QueueBuilder.durable(ORDER_POINTS_QUEUE).build();
    }
    /**
     * 订单创建事件 → 短信队列
     */
    @Bean
    public Binding orderSmsBinding() {
        return BindingBuilder
                .bind(orderSmsQueue())
                .to(orderEventExchange())
                .with(ORDER_CREATED_ROUTING_KEY);
    }

    /**
     * 订单创建事件 → 日志队列
     */
    @Bean
    public Binding orderLogBinding() {
        return BindingBuilder
                .bind(orderLogQueue())
                .to(orderEventExchange())
                .with(ORDER_CREATED_ROUTING_KEY);
    }

    /**
     * 订单创建事件 → 积分队列
     */
    @Bean
    public Binding orderPointsBinding() {
        return BindingBuilder
                .bind(orderPointsQueue())
                .to(orderEventExchange())
                .with(ORDER_CREATED_ROUTING_KEY);
    }
}
