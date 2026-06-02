package com.example.cloud.points.listener;
import com.example.cloud.common.mq.OrderCreatedMessage;
import com.example.cloud.points.config.OrderEventMqConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 积分服务消费者
 */
@Slf4j
@Component
public class OrderPointsListener {
    /**
     * 监听积分队列
     *
     * 订单创建后，积分服务异步给用户加积分。
     */
    @RabbitListener(queues = OrderEventMqConfig.ORDER_POINTS_QUEUE)
    public void addPoints(OrderCreatedMessage message) {
        log.info("积分服务收到订单事件：{}", message);

        // 示例规则：订单金额每 1 元加 1 积分
        int points = message.getAmount().intValue();

        log.info("给用户 {} 增加 {} 积分，来源订单 {}",
                message.getUserId(),
                points,
                message.getOrderId());
    }
}
