package com.example.cloud.dms.listener;
import com.example.cloud.dms.config.DeadLetterQueueConfig;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NormalQueueListener {
    /**
     * 监听正常队列
     *
     * 这里故意抛异常，然后 basicNack requeue=false。
     * 消息不会回到 normal.queue，
     * 而是进入 dead.exchange，再路由到 dead.queue。
     */
    @RabbitListener(queues = DeadLetterQueueConfig.NORMAL_QUEUE)
    public void consumeNormalQueue(String msg, Channel channel, Message message) throws Exception {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            log.info("正常队列收到消息：{}", msg);

            // 模拟业务失败
            throw new RuntimeException("模拟业务处理失败");

        } catch (Exception e) {
            log.error("正常队列消费失败，准备进入死信队列：{}", msg);

            /*
             * basicNack 参数：
             * deliveryTag：消息标识
             * multiple=false：只拒绝当前消息
             * requeue=false：不重新入队
             *
             * 如果当前 normal.queue 配置了死信交换机，
             * 这条消息会被 RabbitMQ 转发到死信交换机。
             */
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
