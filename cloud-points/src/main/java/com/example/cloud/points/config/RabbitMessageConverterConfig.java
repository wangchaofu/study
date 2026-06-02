package com.example.cloud.points.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 消息 JSON 转换器
 *
 * 作用：
 * 让 RabbitTemplate 发送 Java 对象时，
 * 自动转换成 JSON。
 *
 * 消费者收到消息时，
 * 再自动把 JSON 转回 Java 对象。
 */
@Configuration
public class RabbitMessageConverterConfig {
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
