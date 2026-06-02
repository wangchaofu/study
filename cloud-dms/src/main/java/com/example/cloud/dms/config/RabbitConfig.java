package com.example.cloud.dms.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置类
 *
 * 消费者服务也要声明队列。
 * 否则服务启动时监听 sms.queue，
 * 但 RabbitMQ 中不存在该队列，就会启动失败。
 */
@Configuration
public class RabbitConfig {
    public static final String ORDER_EXCHANGE = "order.exchange";

    public static final String SMS_QUEUE = "sms.queue";

    public static final String ORDER_ROUTING_KEY = "order.sms";

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE);
    }

    @Bean
    public Queue smsQueue() {
        return new Queue(SMS_QUEUE);
    }

    @Bean
    public Binding binding() {
        return BindingBuilder
                .bind(smsQueue())
                .to(orderExchange())
                .with(ORDER_ROUTING_KEY);
    }
}
