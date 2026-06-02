package com.example.cloud.dms.controller;

import com.example.cloud.dms.common.config.ApiCode;
import com.example.cloud.common.web.ResponseInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/redisson")
public class RedissonLockController {
    private final RedissonClient redissonClient;

    @GetMapping("/lock/{productId}")
    public ResponseInfo lock(@PathVariable("productId") Long productId) {
        String lockKey = "lock:redisson:product:" + productId;
        ResponseInfo responseInfo = new ResponseInfo();
        responseInfo.setCode(ApiCode.SUCCESS);
        responseInfo.setMessage(ApiCode.MSG_SUCCESS);

        RLock lock = redissonClient.getLock(lockKey);

        boolean locked = false;
        Thread threadId = Thread.currentThread();

        try {
            /*
             * waitTime：最多等 1 秒获取锁
             * leaseTime：锁 10 秒后自动释放
             * TimeUnit.SECONDS：时间单位
             */
            //locked = lock.tryLock(1, 10, TimeUnit.SECONDS);

            /*
             * 启用 Redisson “看门狗自动续期”，不要传 leaseTime
             */
            locked = lock.tryLock(1, TimeUnit.SECONDS);

            if (!locked) {
                log.info("线程={},Redisson 获取锁失败，lockKey={}",threadId, lockKey);
                responseInfo.setCode(ApiCode.FAILED);
                responseInfo.setMessage(ApiCode.MSG_FAILED);
                responseInfo.setData("获取锁失败，请稍后再试");
                return responseInfo;
            }

            log.info("线程={},Redisson 获取锁成功，lockKey={}", threadId,lockKey);

            // 模拟业务处理
            TimeUnit.SECONDS.sleep(40);
            responseInfo.setData("Redisson 分布式锁处理成功，productId=" + productId);
            return responseInfo;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseInfo.setCode(ApiCode.FAILED);
            responseInfo.setMessage(ApiCode.MSG_FAILED);
            responseInfo.setData("线程被中断");
            return responseInfo;
        } finally {
            /*
             * 只释放当前线程持有的锁。
             * 避免没有拿到锁的线程执行 unlock 报错。
             */
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("线程={},Redisson 释放锁成功，lockKey={}",threadId, lockKey);
            }
        }
    }
}
