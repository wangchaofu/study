package com.example.cloud.dms.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * TopicExchange 主题模式
 *
 * * 匹配一个单词
 * # 匹配零个或多个单词
 *
 * 例如：
 * order.sms       匹配 order.*
 * order.sms.pay   匹配 order.#
 */
@Configuration
public class TopicRabbitConfig {
    public static final String TOPIC_EXCHANGE = "topic.order.exchange";

    public static final String TOPIC_SMS_QUEUE = "topic.sms.queue";
    public static final String TOPIC_LOG_QUEUE = "topic.log.queue";

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(TOPIC_EXCHANGE);
    }

    @Bean
    public Queue topicSmsQueue() {
        return new Queue(TOPIC_SMS_QUEUE);
    }

    @Bean
    public Queue topicLogQueue() {
        return new Queue(TOPIC_LOG_QUEUE);
    }

    /**
     * 只接收 order.sms 这一类消息
     */
    @Bean
    public Binding topicSmsBinding() {
        return BindingBuilder
                .bind(topicSmsQueue())
                .to(topicExchange())
                .with("order.sms");
    }

    /**
     * 接收所有 order 开头的消息
     */
    @Bean
    public Binding topicLogBinding() {
        return BindingBuilder
                .bind(topicLogQueue())
                .to(topicExchange())
                .with("order.pay.#");
    }
}
