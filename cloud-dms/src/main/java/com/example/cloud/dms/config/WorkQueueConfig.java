package com.example.cloud.dms.config;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkQueueConfig {
    public static final String WORK_QUEUE = "work.queue";

    /**
     * 消费者服务也声明同一个队列。
     * 如果队列已存在，RabbitMQ 不会重复创建。
     */
    @Bean
    public Queue workQueue() {
        return new Queue(WORK_QUEUE, true);
    }
}
