package com.example.cloud.dms.listener;

import com.example.cloud.common.mq.OrderCreatedMessage;
import com.example.cloud.dms.config.OrderEventMqConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * DMS 服务消费订单事件
 */
@Slf4j
@Component
public class OrderEventDmsListener {
    /**
     * 短信消费者
     *
     * 监听 order.sms.queue。
     */
    @RabbitListener(queues = OrderEventMqConfig.ORDER_SMS_QUEUE)
    public void sendSms(OrderCreatedMessage message) {
        log.info("DMS短信消费者收到订单事件：{}", message);

        // 模拟发送短信
        log.info("发送短信：用户 {} 的订单 {} 创建成功，金额 {}",
                message.getUserId(),
                message.getOrderId(),
                message.getAmount());
    }

    /**
     * 日志消费者
     *
     * 监听 order.log.queue。
     */
    @RabbitListener(queues = OrderEventMqConfig.ORDER_LOG_QUEUE)
    public void recordLog(OrderCreatedMessage message) {
        log.info("DMS日志消费者收到订单事件：{}", message);

        // 模拟记录业务日志
        log.info("记录订单日志：orderId={}, userId={}, createTime={}",
                message.getOrderId(),
                message.getUserId(),
                message.getCreateTime());
    }
}
