package com.example.cloud.order.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 死信队列配置
 */
@Configuration
public class DeadLetterQueueConfig {
    /**
     * 正常交换机、队列、routingKey
     */
    public static final String NORMAL_EXCHANGE = "normal.exchange";
    public static final String NORMAL_QUEUE = "normal.queue";
    public static final String NORMAL_ROUTING_KEY = "normal.key";

    /**
     * 死信交换机、队列、routingKey
     */
    public static final String DEAD_EXCHANGE = "dead.exchange";
    public static final String DEAD_QUEUE = "dead.queue";
    public static final String DEAD_ROUTING_KEY = "dead.key";

    /**
     * 正常交换机
     */
    @Bean
    public DirectExchange normalExchange() {
        return new DirectExchange(NORMAL_EXCHANGE, true, false);
    }

    /**
     * 死信交换机
     */
    @Bean
    public DirectExchange deadExchange() {
        return new DirectExchange(DEAD_EXCHANGE, true, false);
    }
    /**
     * 正常队列
     *
     * 关键：
     * x-dead-letter-exchange：当前队列的消息变成死信后，转发到哪个交换机
     * x-dead-letter-routing-key：死信消息转发时使用哪个 routingKey
     */
    @Bean
    public Queue normalQueue() {
        return QueueBuilder.durable(NORMAL_QUEUE)
                .deadLetterExchange(DEAD_EXCHANGE)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }
    /**
     * 死信队列
     */
    @Bean
    public Queue deadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE).build();
    }

    /**
     * 正常队列绑定正常交换机
     */
    @Bean
    public Binding normalBinding() {
        return BindingBuilder
                .bind(normalQueue())
                .to(normalExchange())
                .with(NORMAL_ROUTING_KEY);
    }
    /**
     * 死信队列绑定死信交换机
     */
    @Bean
    public Binding deadBinding() {
        return BindingBuilder
                .bind(deadQueue())
                .to(deadExchange())
                .with(DEAD_ROUTING_KEY);
    }
}
