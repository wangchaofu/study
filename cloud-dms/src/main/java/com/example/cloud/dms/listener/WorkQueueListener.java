package com.example.cloud.dms.listener;

import com.example.cloud.dms.config.WorkQueueConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WorkQueueListener {
    /**
     * 消费者1：监听 work.queue
     */
    @RabbitListener(queues = WorkQueueConfig.WORK_QUEUE)
    public void consumer1(String message) throws InterruptedException {
        log.info("消费者1 收到消息：{}", message);

        // 模拟业务处理耗时
        Thread.sleep(1000);

        log.info("消费者1 处理完成：{}", message);
    }

    /**
     * 消费者2：也监听同一个 work.queue
     */
    @RabbitListener(queues = WorkQueueConfig.WORK_QUEUE)
    public void consumer2(String message) throws InterruptedException {
        log.info("消费者2 收到消息：{}", message);

        // 模拟业务处理耗时
        Thread.sleep(1000);

        log.info("消费者2 处理完成：{}", message);
    }
}
