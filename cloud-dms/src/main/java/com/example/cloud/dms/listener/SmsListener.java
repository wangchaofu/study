package com.example.cloud.dms.listener;

import com.example.cloud.dms.config.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 消费者
 */
@Slf4j
@Component
public class SmsListener {

    /**
     * 监听队列
     *
     * 当队列有消息时，
     * 自动触发这个方法。
     */
    @RabbitListener(queues = RabbitConfig.SMS_QUEUE)
    public void receiveMessage(String message) {

        log.info("收到MQ消息：{}", message);

        // 模拟短信发送耗时
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("短信发送成功：{}", message);
    }

    @RabbitListener(queues = "fanout.sms.queue")
    public void receiveFanoutSms(String message) {
        log.info("短信服务收到广播消息：{}", message);
    }

    @RabbitListener(queues = "fanout.email.queue")
    public void receiveFanoutEmail(String message) {
        log.info("邮件服务收到广播消息：{}", message);
    }

    @RabbitListener(queues = "topic.sms.queue")
    public void receiveTopicSms(String message) {
        log.info("短信队列收到 Topic 消息：{}", message);
    }

    @RabbitListener(queues = "topic.log.queue")
    public void receiveTopicLog(String message) {
        log.info("日志队列收到 Topic 消息：{}", message);
    }
}
