package com.example.cloud.dms.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * FanoutExchange 广播模式
 *
 * 特点：
 * 不看 routingKey。
 * 只要队列绑定了这个交换机，都会收到消息。
 */
@Configuration
public class FanoutRabbitConfig {
    public static final String FANOUT_EXCHANGE = "fanout.order.exchange";

    public static final String FANOUT_SMS_QUEUE = "fanout.sms.queue";
    public static final String FANOUT_EMAIL_QUEUE = "fanout.email.queue";

    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(FANOUT_EXCHANGE);
    }

    @Bean
    public Queue fanoutSmsQueue() {
        return new Queue(FANOUT_SMS_QUEUE);
    }

    @Bean
    public Queue fanoutEmailQueue() {
        return new Queue(FANOUT_EMAIL_QUEUE);
    }

    @Bean
    public Binding fanoutSmsBinding() {
        return BindingBuilder.bind(fanoutSmsQueue()).to(fanoutExchange());
    }

    @Bean
    public Binding fanoutEmailBinding() {
        return BindingBuilder.bind(fanoutEmailQueue()).to(fanoutExchange());
    }

}
