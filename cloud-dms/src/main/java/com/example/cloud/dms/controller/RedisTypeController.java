package com.example.cloud.dms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Redis 五种常用数据类型演示
 */
@RestController
@RequestMapping("/redis")
@RequiredArgsConstructor

public class RedisTypeController {
    private final StringRedisTemplate redisTemplate;

    /**
     * 1. String 类型
     *
     * Redis 最基础类型
     * 本质：
     * key -> value
     *
     * 适合：
     * 缓存
     * token
     * 验证码
     * JSON字符串
     */
    @GetMapping("/string")
    public String stringDemo() {

        // set key value
        redisTemplate.opsForValue().set(
                "redis:string:name",
                "zhangsan"
        );

        // get value
        return redisTemplate.opsForValue().get("redis:string:name");
    }

    /**
     * 2. Hash 类型
     *
     * 类似 Java Map
     *
     * Redis结构：
     * key -> field -> value
     *
     * 适合：
     * 用户信息
     * 对象存储
     */
    @GetMapping("/hash")
    public Object hashDemo() {

        String key = "redis:hash:user:1";

        // put field value
        redisTemplate.opsForHash().put(key, "name", "张三");
        redisTemplate.opsForHash().put(key, "age", "18");
        redisTemplate.opsForHash().put(key, "city", "北京");

        // 获取整个 hash
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 3. List 类型
     *
     * 双向链表
     *
     * Redis结构：
     * key -> [a,b,c]
     *
     * 适合：
     * 消息队列
     * 评论列表
     * 最新动态
     */
    @GetMapping("/list")
    public Object listDemo() {

        String key = "redis:list:news";

        // 左插
        redisTemplate.opsForList().leftPush(key, "新闻1");

        // 右插
        redisTemplate.opsForList().rightPush(key, "新闻2");
        redisTemplate.opsForList().rightPush(key, "新闻3");

        // 获取全部
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    /**
     * 4. Set 类型
     *
     * 无序去重集合
     *
     * Redis结构：
     * key -> {a,b,c}
     *
     * 适合：
     * 标签
     * 点赞用户
     * 去重
     */
    @GetMapping("/set")
    public Object setDemo() {

        String key = "redis:set:tags";

        redisTemplate.opsForSet().add(key, "Java");
        redisTemplate.opsForSet().add(key, "Redis");
        redisTemplate.opsForSet().add(key, "SpringBoot");

        // 重复元素不会插入
        redisTemplate.opsForSet().add(key, "Redis");

        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 5. ZSet 类型
     *
     * 有序集合
     *
     * Redis结构：
     * key -> score -> value
     *
     * 适合：
     * 排行榜
     * 延迟队列
     * 热度排序
     */
    @GetMapping("/zset")
    public Object zsetDemo() {

        String key = "redis:zset:rank";

        // value + score
        redisTemplate.opsForZSet().add(key, "张三", 100);
        redisTemplate.opsForZSet().add(key, "李四", 80);
        redisTemplate.opsForZSet().add(key, "王五", 95);

        // 按 score 排序
        return redisTemplate.opsForZSet().range(key, 0, -1);
    }
}
