package com.example.cloud.dms.controller;

import com.example.cloud.dms.common.lock.RedisDistributedLock;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/lock")
public class LockDemoController {

    private final RedisDistributedLock redisDistributedLock;

    /**
     * 模拟秒杀扣库存接口
     *
     * 测试方式：
     * 多开几个 Postman 请求，同时访问：
     * GET http://localhost:8083/lock/demo/1001
     *
     * 你会看到：
     * 同一时间只有一个请求能拿到锁。
     */
    @GetMapping("/demo/{productId}")
    public String lockDemo(@PathVariable("productId") Long productId) {
        String lockKey = "lock:product:" + productId;

        // 每个线程生成自己的锁 value
        String lockValue = redisDistributedLock.buildLockValue();
        long threadId = Thread.currentThread().getId();

        // 锁过期时间设置为 10 秒
        boolean locked = redisDistributedLock.tryLock(
                lockKey,
                lockValue,
                Duration.ofSeconds(30)
        );

        // 没拿到锁，直接返回
        if (!locked) {
            log.info("线程={},获取锁失败，lockKey={}", threadId, lockKey);
            return "当前商品正在被其他请求处理，请稍后再试";
        }

        try {
            log.info("线程={},获取锁成功，lockKey={}, lockValue={}",threadId, lockKey, lockValue);

            // 模拟业务处理，比如扣库存、创建订单
            TimeUnit.SECONDS.sleep(10);

            return "处理成功，productId=" + productId;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "线程被中断";

        } finally {
            // 业务执行完成后释放锁
            boolean unlock = redisDistributedLock.unlock(lockKey, lockValue);
            if (!unlock) {
                log.info("线程={},释放锁失败，lockKey={}, lockValue={}", threadId,lockKey, lockValue);
            }
            log.info("线程={},释放锁结果：{}, lockKey={}, lockValue={}", threadId,unlock, lockKey, lockValue);
        }
    }
}
