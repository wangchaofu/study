package com.example.cloud.dms.fnData.service.Impl;

import com.example.cloud.dms.fnData.entity.DelayMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 *Redis ZSet 队列服务
 */
@Service
@RequiredArgsConstructor
public class RedisZSetQueueService {
    private static final String DELAY_QUEUE_KEY = "mq:delay:queue";

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 发送延迟消息
     *
     * ZSet 结构：
     * key    = mq:delay:queue
     * member = 消息 JSON
     * score  = 消息执行时间戳
     */
    public String send(String topic, String body, Duration delay) {
        try {
            DelayMessage message = new DelayMessage();
            message.setId(UUID.randomUUID().toString());
            message.setTopic(topic);
            message.setBody(body);
            message.setExecuteTime(System.currentTimeMillis() + delay.toMillis());

            String json = objectMapper.writeValueAsString(message);

            stringRedisTemplate.opsForZSet().add(
                    DELAY_QUEUE_KEY,
                    json,
                    message.getExecuteTime()
            );

            return message.getId();
        } catch (Exception e) {
            throw new RuntimeException("发送延迟消息失败", e);
        }
    }

    /**
     * 原子拉取到期消息
     *
     * 重点：
     * 以前是 Java 里先查再删，两个动作不是原子的。
     * 现在用 Lua 在 Redis 内部完成：
     * 查询到期消息 + 删除消息 + 返回消息。
     *
     * 这样多个消费者同时执行时，同一条消息只会被一个消费者取走。
     */
    public List<String> pollReadyMessagesByLua(int limit) {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("lua/poll_delay_queue.lua"));
        script.setResultType(List.class);

        long now = System.currentTimeMillis();

        List<String> messages = stringRedisTemplate.execute(
                script,
                Collections.singletonList(DELAY_QUEUE_KEY),
                String.valueOf(now),
                String.valueOf(limit)
        );

        if (messages == null) {
            return Collections.emptyList();
        }

        return messages;
    }

    /**
     * 把 Redis 中的 JSON 字符串反序列化成 Java 对象
     */
    public DelayMessage parse(String messageJson) {
        try {
            return objectMapper.readValue(messageJson, DelayMessage.class);
        } catch (Exception e) {
            throw new RuntimeException("解析消息失败", e);
        }
    }
}
