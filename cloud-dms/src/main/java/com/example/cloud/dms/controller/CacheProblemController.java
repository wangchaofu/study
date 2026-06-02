package com.example.cloud.dms.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 缓存穿透、击穿、雪崩
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/cache")
public class CacheProblemController {

    private final StringRedisTemplate redisTemplate;

    private static final String CACHE_NULL_VALUE = "__NULL__";

    /**
     * 模拟数据库查询
     */
    private String mockQueryDb(Long id) {
        log.info("查询数据库，id={}", id);

        // 模拟数据库耗时
        try {
            TimeUnit.MILLISECONDS.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 假设 id=1 的数据存在，其他都不存在
        if (id == 1L) {
            return "user:" + id + ":张三";
        }

        return null;
    }

    // =====================================================
    // 1. 缓存穿透
    // =====================================================

    /**
     * 缓存穿透问题演示
     * <p>
     * 场景：
     * 请求一个数据库中根本不存在的数据，比如 id=999。
     * <p>
     * 问题：
     * Redis 查不到，数据库也查不到。
     * 但因为数据库结果是 null，没有写入缓存，
     * 所以下一次请求还是会打到数据库。
     */
    @GetMapping("/penetration/problem/{id}")
    public String cachePenetrationProblem(@PathVariable("id") Long id) {
        String key = "cache:user:" + id;

        // 1. 查缓存
        String cacheValue = redisTemplate.opsForValue().get(key);
        if (cacheValue != null) {
            return cacheValue;
        }

        // 2. 缓存没有，查数据库
        String dbValue = mockQueryDb(id);

        // 3. 数据库没有，不写缓存
        // 问题就在这里：不存在的数据永远不会进入缓存
        if (dbValue == null) {
            return "数据不存在";
        }

        // 4. 数据库有，写入缓存
        redisTemplate.opsForValue().set(key, dbValue, Duration.ofMinutes(10));

        return dbValue;
    }

    /**
     * 缓存穿透解决方案：缓存空值
     * <p>
     * 核心：
     * 数据库查不到时，也往 Redis 写一个特殊空值。
     * <p>
     * 优点：
     * 后续相同非法请求不会继续打数据库。
     * <p>
     * 注意：
     * 空值缓存时间不要太长。
     */
    @GetMapping("/penetration/solve/{id}")
    public String cachePenetrationSolve(@PathVariable("id") Long id) {
        String key = "cache:user:" + id;

        // 1. 查缓存
        String cacheValue = redisTemplate.opsForValue().get(key);

        if (cacheValue != null) {
            // 如果命中的是空值标记，直接返回不存在
            if (CACHE_NULL_VALUE.equals(cacheValue)) {
                return "数据不存在，命中空值缓存";
            }

            return cacheValue;
        }

        // 2. 查数据库
        String dbValue = mockQueryDb(id);

        // 3. 数据库不存在，缓存空值
        if (dbValue == null) {
            redisTemplate.opsForValue().set(
                    key,
                    CACHE_NULL_VALUE,
                    Duration.ofSeconds(60)
            );
            return "数据不存在，已写入空值缓存";
        }
        // 4. 数据库存在，正常缓存
        redisTemplate.opsForValue().set(key, dbValue, Duration.ofMinutes(10));

        return dbValue;
    }

    // =====================================================
    // 2. 缓存击穿
    // =====================================================

    /**
     * 缓存击穿问题演示
     * <p>
     * 场景：
     * 某个热点 key 过期瞬间，大量请求同时进来。
     * <p>
     * 问题：
     * 所有请求都发现缓存没有，
     * 然后同时访问数据库，数据库压力瞬间升高。
     */
    @GetMapping("/breakdown/problem/{id}")
    public String cacheBreakdownProblem(@PathVariable("id") Long id) {
        String key = "cache:hot:user:" + id;

        // 1. 查缓存
        String cacheValue = redisTemplate.opsForValue().get(key);
        if (cacheValue != null) {
            return cacheValue;
        }

        // 2. 缓存过期后，所有请求都会走到这里
        String dbValue = mockQueryDb(id);

        if (dbValue == null) {
            return "数据不存在";
        }

        // 3. 写回缓存
        redisTemplate.opsForValue().set(key, dbValue, Duration.ofSeconds(30));

        return dbValue;
    }

    /**
     * 缓存击穿解决方案：互斥锁
     * <p>
     * 核心：
     * 只有一个线程能拿到锁并查询数据库。
     * 其他线程短暂等待，然后重新查缓存。
     */
    @GetMapping("/breakdown/solve/{id}")
    public String cacheBreakdownSolve(@PathVariable("id") Long id) {
        String key = "cache:hot:user:" + id;
        String lockKey = "lock:cache:hot:user:" + id;

        // 1. 先查缓存
        String cacheValue = redisTemplate.opsForValue().get(key);
        if (cacheValue != null) {
            return cacheValue;
        }

        try {
            // 2. 尝试加锁
            Boolean lockSuccess = redisTemplate.opsForValue().setIfAbsent(
                    lockKey,
                    UUID.randomUUID().toString(),
                    Duration.ofSeconds(10)
            );
            // 3. 没抢到锁，等待一会儿后重试读缓存
            if (!Boolean.TRUE.equals(lockSuccess)) {
                TimeUnit.MILLISECONDS.sleep(100);

                String retryCacheValue = redisTemplate.opsForValue().get(key);
                if (retryCacheValue != null) {
                    return retryCacheValue + "，等待后命中缓存";
                }

                return "系统繁忙，请稍后重试";
            }

            // 4. 抢到锁后，再查一次缓存
            // 防止在等待锁期间，其他线程已经把缓存写好了
            cacheValue = redisTemplate.opsForValue().get(key);
            if (cacheValue != null) {
                return cacheValue;
            }

            // 5. 查询数据库
            String dbValue = mockQueryDb(id);
            if (dbValue == null) {
                return "数据不存在";
            }
            // 6. 写入缓存
            redisTemplate.opsForValue().set(key, dbValue, Duration.ofSeconds(30));

            return dbValue + "，数据库查询后写入缓存";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "线程被中断";
        } finally {
            // 7. 删除锁
            // 学习版写法。
            // 生产环境建议用 Lua 保证“判断锁值 + 删除锁”原子执行。
            redisTemplate.delete(lockKey);
        }
    }

    // =====================================================
    // 3. 缓存雪崩
    // =====================================================

    /**
     * 缓存雪崩问题演示
     *
     * 场景：
     * 大量 key 在同一时间过期。
     *
     * 问题：
     * 过期瞬间，请求全部打到数据库。
     */
    @PostMapping("/avalanche/problem")
    public String cacheAvalancheProblem() {
        for (int i = 1; i <= 10; i++) {
            String key = "cache:product:" + i;

            // 所有 key 都设置相同过期时间
            // 30 秒后会同时失效
            redisTemplate.opsForValue().set(
                    key,
                    "product:" + i,
                    Duration.ofSeconds(30)
            );
        }

        return "已写入 10 个相同过期时间的缓存，30 秒后可能同时失效";
    }

    /**
     * 缓存雪崩解决方案：过期时间随机化
     *
     * 核心：
     * 不让大量 key 在同一时间过期。
     *
     * 例如：
     * 基础过期时间 30 秒
     * 随机增加 0~30 秒
     */
    @PostMapping("/avalanche/solve")
    public String cacheAvalancheSolve() {
        Random random = new Random();

        for (int i = 1; i <= 10; i++) {
            String key = "cache:product:" + i;

            // 基础时间 30 秒 + 随机时间 0~30 秒
            int ttlSeconds = 30 + random.nextInt(31);

            redisTemplate.opsForValue().set(
                    key,
                    "product:" + i,
                    Duration.ofSeconds(ttlSeconds)
            );
        }

        return "已写入 10 个随机过期时间的缓存，避免同一时间大量失效";
    }
}