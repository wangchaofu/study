package com.example.cloud.points.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.example.cloud.common.mq.OrderEventMqNames.*;

/**
 * 订单事件 MQ 配置
 *
 * 一个订单事件，通过 TopicExchange 分发给多个业务队列。
 */
@Configuration
public class OrderEventMqConfig {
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
