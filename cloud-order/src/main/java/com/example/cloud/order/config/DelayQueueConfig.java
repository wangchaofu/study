package com.example.cloud.order.config;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 延迟队列配置：TTL + 死信交换机
 */
@Configuration
public class DelayQueueConfig {
    /**
     * 延迟交换机：生产者先把消息发到这里
     */
    public static final String DELAY_EXCHANGE = "delay.exchange";

    /**
     * 延迟队列：消息先进入这里等待 TTL 过期
     */
    public static final String DELAY_QUEUE = "delay.queue";

    /**
     * 延迟队列 routingKey
     */
    public static final String DELAY_ROUTING_KEY = "delay.key";

    /**
     * 真正业务交换机：延迟队列中的消息过期后，会被转发到这里
     */
    public static final String REAL_EXCHANGE = "real.exchange";

    /**
     * 真正业务队列：消费者实际监听这个队列
     */
    public static final String REAL_QUEUE = "real.queue";

    /**
     * 真正业务 routingKey
     */
    public static final String REAL_ROUTING_KEY = "real.key";

    /**
     * 延迟交换机
     */
    @Bean
    public DirectExchange delayExchange() {
        return new DirectExchange(DELAY_EXCHANGE, true, false);
    }

    /**
     * 真正业务交换机
     */
    @Bean
    public DirectExchange realExchange() {
        return new DirectExchange(REAL_EXCHANGE, true, false);
    }

    /**
     * 延迟队列
     *
     * 核心配置：
     * ttl：消息在这个队列里最多存活 10 秒
     * deadLetterExchange：消息过期后转发到哪个交换机
     * deadLetterRoutingKey：转发时使用哪个 routingKey
     *
     * 注意：
     * 这个队列不要写消费者监听。
     */
    @Bean
    public Queue delayQueue() {
        return QueueBuilder.durable(DELAY_QUEUE)
                .ttl(10000)
                .deadLetterExchange(REAL_EXCHANGE)
                .deadLetterRoutingKey(REAL_ROUTING_KEY)
                .build();
    }

    /**
     * 真正业务队列
     */
    @Bean
    public Queue realQueue() {
        return QueueBuilder.durable(REAL_QUEUE).build();
    }

    /**
     * 绑定：延迟交换机 → 延迟队列
     */
    @Bean
    public Binding delayBinding() {
        return BindingBuilder
                .bind(delayQueue())
                .to(delayExchange())
                .with(DELAY_ROUTING_KEY);
    }

    /**
     * 绑定：真正业务交换机 → 真正业务队列
     */
    @Bean
    public Binding realBinding() {
        return BindingBuilder
                .bind(realQueue())
                .to(realExchange())
                .with(REAL_ROUTING_KEY);
    }
}
