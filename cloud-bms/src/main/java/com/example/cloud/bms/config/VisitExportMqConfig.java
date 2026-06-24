package com.example.cloud.bms.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 回访清单导出 RabbitMQ 配置。
 */
@Configuration
public class VisitExportMqConfig {
    /** 正常交换机。 */
    public static final String VISIT_EXPORT_EXCHANGE = "bms.visit.export.exchange";

    /** 正常队列。 */
    public static final String VISIT_EXPORT_QUEUE = "bms.visit.export.queue";

    /** 正常路由键。 */
    public static final String VISIT_EXPORT_ROUTING_KEY = "bms.visit.export";

    /** 重试交换机。 */
    public static final String VISIT_EXPORT_RETRY_EXCHANGE = "bms.visit.export.retry.exchange";

    /** 重试队列。 */
    public static final String VISIT_EXPORT_RETRY_QUEUE = "bms.visit.export.retry.queue";

    /** 重试路由键。 */
    public static final String VISIT_EXPORT_RETRY_ROUTING_KEY = "bms.visit.export.retry";

    /** 死信交换机。 */
    public static final String VISIT_EXPORT_DEAD_EXCHANGE = "bms.visit.export.dead.exchange";

    /** 死信队列。 */
    public static final String VISIT_EXPORT_DEAD_QUEUE = "bms.visit.export.dead.queue";

    /** 死信路由键。 */
    public static final String VISIT_EXPORT_DEAD_ROUTING_KEY = "bms.visit.export.dead";

    /**
     * 正常交换机。
     */
    @Bean
    public DirectExchange visitExportExchange() {
        return new DirectExchange(VISIT_EXPORT_EXCHANGE, true, false);
    }

    /**
     * 重试交换机。
     */
    @Bean
    public DirectExchange visitExportRetryExchange() {
        return new DirectExchange(VISIT_EXPORT_RETRY_EXCHANGE, true, false);
    }

    /**
     * 死信交换机。
     */
    @Bean
    public DirectExchange visitExportDeadExchange() {
        return new DirectExchange(VISIT_EXPORT_DEAD_EXCHANGE, true, false);
    }

    /**
     * 正常队列，消费端拒绝且不重新入队时进入死信队列。
     */
    @Bean
    public Queue visitExportQueue() {
        return QueueBuilder.durable(VISIT_EXPORT_QUEUE)
                .deadLetterExchange(VISIT_EXPORT_DEAD_EXCHANGE)
                .deadLetterRoutingKey(VISIT_EXPORT_DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 重试队列，消息停留 10 秒后重新投递回正常队列。
     */
    @Bean
    public Queue visitExportRetryQueue() {
        return QueueBuilder.durable(VISIT_EXPORT_RETRY_QUEUE)
                .ttl(10000)
                .deadLetterExchange(VISIT_EXPORT_EXCHANGE)
                .deadLetterRoutingKey(VISIT_EXPORT_ROUTING_KEY)
                .build();
    }

    /**
     * 死信队列，保存最终失败的导出任务消息。
     */
    @Bean
    public Queue visitExportDeadQueue() {
        return QueueBuilder.durable(VISIT_EXPORT_DEAD_QUEUE).build();
    }

    /**
     * 正常队列绑定。
     */
    @Bean
    public Binding visitExportBinding() {
        return BindingBuilder.bind(visitExportQueue())
                .to(visitExportExchange())
                .with(VISIT_EXPORT_ROUTING_KEY);
    }

    /**
     * 重试队列绑定。
     */
    @Bean
    public Binding visitExportRetryBinding() {
        return BindingBuilder.bind(visitExportRetryQueue())
                .to(visitExportRetryExchange())
                .with(VISIT_EXPORT_RETRY_ROUTING_KEY);
    }

    /**
     * 死信队列绑定。
     */
    @Bean
    public Binding visitExportDeadBinding() {
        return BindingBuilder.bind(visitExportDeadQueue())
                .to(visitExportDeadExchange())
                .with(VISIT_EXPORT_DEAD_ROUTING_KEY);
    }

    /**
     * RabbitMQ JSON 消息转换器。
     */
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
