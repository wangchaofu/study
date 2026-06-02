package com.example.cloud.dms.listener;
import com.example.cloud.dms.config.DelayQueueConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class DelayQueueListener {
    /**
     * 注意：
     * 监听的是 real.queue，不是 delay.queue。
     *
     * delay.queue 只是用来“等待过期”的。
     */
    @RabbitListener(queues = DelayQueueConfig.REAL_QUEUE)
    public void consumeDelayMessage(String message) {
        log.info("收到延迟消息：{}，消费时间：{}", message, LocalDateTime.now());
    }
}
