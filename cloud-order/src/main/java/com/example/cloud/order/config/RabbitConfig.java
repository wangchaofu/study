package com.example.cloud.order.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置类
 */
@Configuration
public class RabbitConfig {

    /**
     * 交换机名称
     */
    public static final String ORDER_EXCHANGE = "order.exchange";

    /**
     * 队列名称
     */
    public static final String SMS_QUEUE = "sms.queue";

    /**
     * routingKey
     */
    public static final String ORDER_ROUTING_KEY = "order.sms";

    /**
     * 创建 DirectExchange
     *
     * Direct：
     * routingKey 完全匹配才转发
     */
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }

    /**
     * 创建队列
     */
    @Bean
    public Queue smsQueue() {
        return new Queue(SMS_QUEUE);
    }

    /**
     * 绑定交换机和队列
     */
    @Bean
    public Binding binding() {
        return BindingBuilder
                .bind(smsQueue())
                .to(orderExchange())
                .with(ORDER_ROUTING_KEY);
    }
}

