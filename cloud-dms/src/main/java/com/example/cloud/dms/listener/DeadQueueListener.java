package com.example.cloud.dms.listener;
import com.example.cloud.dms.config.DeadLetterQueueConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DeadQueueListener {
    /**
     * 监听死信队列
     *
     * 这里通常做：
     * 1. 记录异常日志
     * 2. 告警
     * 3. 人工处理
     * 4. 后台补偿
     */
    @RabbitListener(queues = DeadLetterQueueConfig.DEAD_QUEUE)
    public void consumeDeadQueue(String msg) {
        log.error("死信队列收到消息：{}", msg);
    }
}
