-- KEYS[1]：延迟队列 ZSet 的 key
-- ARGV[1]：当前时间戳，毫秒
-- ARGV[2]：本次最多取多少条

local queueKey = KEYS[1]
local now = tonumber(ARGV[1])
local limit = tonumber(ARGV[2])

-- 1. 查询已经到期的消息
local messages = redis.call(
        'ZRANGEBYSCORE',
        queueKey,
        0,
        now,
        'LIMIT',
        0,
        limit
)

-- 2. 没有消息，直接返回空数组
if messages == nil or #messages == 0 then
    return {}
end

-- 3. 删除这些消息
for i, message in ipairs(messages) do
    redis.call('ZREM', queueKey, message)
end

-- 4. 返回刚刚取出的消息
return messages