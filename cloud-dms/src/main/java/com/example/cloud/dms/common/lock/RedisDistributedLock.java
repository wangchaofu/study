package com.example.cloud.dms.common.lock;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RedisDistributedLock {
    private final StringRedisTemplate redisTemplate;
    /**
     * 锁 value 前缀。
     *
     * 作用：
     * 每个线程加锁时生成唯一 value。
     * 解锁时必须判断 value 是否一致，避免误删别人的锁。
     */
    private static final String LOCK_VALUE_PREFIX = UUID.randomUUID() + "-";

    /**
     * Lua 解锁脚本。
     *
     * 为什么不用 redisTemplate.delete(key)?
     *
     * 因为可能出现：
     * 1. 线程A拿到锁
     * 2. 线程A业务执行太久，锁过期
     * 3. 线程B拿到锁
     * 4. 线程A执行完，直接 delete
     * 5. 线程A把线程B的锁删了
     *
     * 所以必须：
     * 先判断 value 是不是自己的
     * 再删除
     *
     * Lua 保证 GET + DEL 是原子操作。
     */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;

    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setResultType(Long.class);
        UNLOCK_SCRIPT.setScriptText(
                "if redis.call('GET', KEYS[1]) == ARGV[1] then " +
                        "return redis.call('DEL', KEYS[1]) " +
                        "else " +
                        "return 0 " +
                        "end"
        );
    }

    /**
     * 尝试获取锁
     *
     * @param lockKey 锁 key，例如 lock:order:1
     * @param lockValue 锁 value，必须唯一
     * @param expireTime 锁过期时间，防止服务宕机导致死锁
     * @return true 表示加锁成功，false 表示加锁失败
     */
    public boolean tryLock(String lockKey, String lockValue, Duration expireTime) {
        Boolean success = redisTemplate.opsForValue().setIfAbsent(
                lockKey,
                lockValue,
                expireTime
        );

        return Boolean.TRUE.equals(success);
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁 key
     * @param lockValue 锁 value
     * @return true 表示释放成功，false 表示锁不存在或不是自己的锁
     */
    public boolean unlock(String lockKey, String lockValue) {
        Long result = redisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(lockKey),
                lockValue
        );

        return Long.valueOf(1).equals(result);
    }

    /**
     * 生成当前线程唯一锁 value
     *
     * value 由：
     * JVM唯一ID + 线程ID
     *
     * 这样可以区分不同线程持有的锁。
     */
    public String buildLockValue() {
        return LOCK_VALUE_PREFIX + Thread.currentThread().getId();
    }

}
