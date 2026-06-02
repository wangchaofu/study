package com.example.cloud.dms.listener;

import com.example.cloud.dms.config.WorkQueueConfig;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WorkQueueAckListener {
    /**
     * 手动 ACK 消费者1
     *
     * Channel：
     * RabbitMQ 连接通道，用来手动 ack / nack
     *
     * Message：
     * Spring AMQP 封装的消息对象，可以拿到 deliveryTag
     */
    @RabbitListener(queues = WorkQueueConfig.WORK_QUEUE)
    public void consumer1(String msg, Channel channel, Message message) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            log.info("消费者1 收到消息：{}", msg);

            // 模拟业务执行
            Thread.sleep(1000);

            // 模拟异常：消息里包含 fail 就抛异常
            if (msg.contains("fail")) {
                throw new RuntimeException("消费者1 模拟业务异常");
            }

            /*
             * 手动确认消息消费成功
             *
             * 参数1：deliveryTag，消息唯一标识
             * 参数2：multiple，是否批量确认
             * false 表示只确认当前这一条消息
             */
            channel.basicAck(deliveryTag, false);

            log.info("消费者1 ACK 成功：{}", msg);

        } catch (Exception e) {
            log.error("消费者1 消费失败：{}", msg, e);

            /*
             * 消费失败，拒绝消息
             *
             * 参数1：deliveryTag
             * 参数2：multiple，是否批量拒绝
             * 参数3：requeue，是否重新放回队列
             *
             * true：重新入队，后面会再次被消费
             * false：不重新入队，如果配置了死信队列，会进入死信队列
             */
            channel.basicNack(deliveryTag, false, true);
        }
    }

    /**
     * 手动 ACK 消费者2
     */
    @RabbitListener(queues = WorkQueueConfig.WORK_QUEUE)
    public void consumer2(String msg, Channel channel, Message message) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            log.info("消费者2 收到消息：{}", msg);

            Thread.sleep(1000);

            if (msg.contains("fail")) {
                throw new RuntimeException("消费者2 模拟业务异常");
            }

            channel.basicAck(deliveryTag, false);

            log.info("消费者2 ACK 成功：{}", msg);

        } catch (Exception e) {
            log.error("消费者2 消费失败：{}", msg, e);

            channel.basicNack(deliveryTag, false, true);
        }
    }
}
