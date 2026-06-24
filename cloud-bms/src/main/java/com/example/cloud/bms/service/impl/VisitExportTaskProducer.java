package com.example.cloud.bms.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.cloud.bms.config.VisitExportMqConfig;
import com.example.cloud.bms.dto.VisitExportTaskMessage;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * 回访清单导出任务 MQ 生产者。
 */
@Service
@RequiredArgsConstructor
public class VisitExportTaskProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送回访清单导出任务消息。
     */
    public void send(VisitExportTaskMessage message) {
        rabbitTemplate.convertAndSend(
                VisitExportMqConfig.VISIT_EXPORT_EXCHANGE,
                VisitExportMqConfig.VISIT_EXPORT_ROUTING_KEY,
                message,
                rabbitMessage -> {
                    // 消息持久化，避免 RabbitMQ 重启时丢失导出任务消息。
                    rabbitMessage.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    // Return 回调拿不到 CorrelationData，因此也要把 taskId 写入消息属性。
                    rabbitMessage.getMessageProperties().setCorrelationId(message.getTaskId());
                    return rabbitMessage;
                },
                // Confirm 回调通过 CorrelationData 找回本次投递对应的导出任务。
                new CorrelationData(message.getTaskId())
        );
    }

    /**
     * 发送回访清单导出重试消息。
     */
    public void sendRetry(VisitExportTaskMessage message) {
        rabbitTemplate.convertAndSend(
                VisitExportMqConfig.VISIT_EXPORT_RETRY_EXCHANGE,
                VisitExportMqConfig.VISIT_EXPORT_RETRY_ROUTING_KEY,
                message,
                rabbitMessage -> {
                    // 重试消息也必须持久化，避免重试链路中断。
                    rabbitMessage.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    // Return 回调需要通过 correlationId 记录重试消息的路由失败原因。
                    rabbitMessage.getMessageProperties().setCorrelationId(message.getTaskId());
                    return rabbitMessage;
                },
                // 重试投递也要带 taskId，便于 Confirm 回调记录投递结果。
                new CorrelationData(message.getTaskId())
        );
    }
}
