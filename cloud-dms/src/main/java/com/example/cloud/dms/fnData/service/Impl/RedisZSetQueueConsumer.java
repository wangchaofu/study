package com.example.cloud.dms.fnData.service.Impl;

import com.example.cloud.dms.fnData.entity.DelayMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Redis ZSet 队列消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisZSetQueueConsumer {

    private final RedisZSetQueueService queueService;


    /**
     * 每秒消费一次延迟队列
     */
    @Scheduled(fixedDelay = 1000)
    public void consume() {
        List<String> messages = queueService.pollReadyMessagesByLua(10);

        if (messages.isEmpty()) {
            return;
        }

        for (String messageJson : messages) {
            DelayMessage message = queueService.parse(messageJson);

            try {
                log.info("Lua 原子取出消息：topic={}, body={}", message.getTopic(), message.getBody());

                handleMessage(message);

            } catch (Exception e) {
                log.error("消息处理失败，message={}", messageJson, e);

                // 注意：
                // 这里消息已经被 Lua 删除了。
                // 如果要防止丢消息，需要加失败重试队列。
            }
        }
    }

    private void handleMessage(DelayMessage message) {
        if ("dict.refresh".equals(message.getTopic())) {
            log.info("执行字典刷新任务：{}", message.getBody());
        }
    }
}
