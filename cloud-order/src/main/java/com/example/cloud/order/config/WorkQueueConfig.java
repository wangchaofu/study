package com.example.cloud.order.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkQueueConfig {
    public static final String WORK_QUEUE = "work.queue";

    /**
     * Work Queue 只需要一个队列。
     * 多个消费者监听同一个队列即可。
     */
    @Bean
    public Queue workQueue() {
        return new Queue(WORK_QUEUE, true);
    }
}
