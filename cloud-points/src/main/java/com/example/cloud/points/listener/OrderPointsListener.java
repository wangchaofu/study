package com.example.cloud.points.listener;
import com.example.cloud.common.mq.OrderCreatedMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.example.cloud.common.mq.OrderEventMqNames.ORDER_POINTS_QUEUE;

/**
 * 积分服务的订单事件消费者。
 *
 * <p>它订阅订单服务发布的“订单已创建”事件，并在本服务内完成积分发放。
 * 这体现了 MQ 异步解耦的价值：订单创建接口不用等待积分计算完成，也不用依赖积分服务在线。</p>
 */
@Slf4j
@Component
public class OrderPointsListener {

    /**
     * 监听积分队列并处理订单创建消息。
     *
     * <p>{@link RabbitListener} 会把队列中的 JSON 消息反序列化为 {@link OrderCreatedMessage}。
     * 只要订单事件交换机把消息路由到了积分队列，本方法就会被自动触发。</p>
     */
    @RabbitListener(queues = ORDER_POINTS_QUEUE)
    public void addPoints(OrderCreatedMessage message) {
        log.info("积分服务收到订单事件：{}", message);

        // 示例规则：订单金额每 1 元加 1 积分。
        // BigDecimal#intValue 会直接截断小数部分，因此 99.90 元得到 99 积分。
        // 如果真实业务需要四舍五入或按分计算，需要在这里替换成更严格的积分规则。
        int points = message.getAmount().intValue();

        log.info("给用户 {} 增加 {} 积分，来源订单 {}",
                message.getUserId(),
                points,
                message.getOrderId());
    }
}
