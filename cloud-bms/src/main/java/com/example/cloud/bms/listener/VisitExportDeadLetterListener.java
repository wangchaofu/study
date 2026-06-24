package com.example.cloud.bms.listener;
import com.example.cloud.bms.config.VisitExportMqConfig;
import com.example.cloud.bms.dto.VisitExportTaskMessage;
import com.example.cloud.bms.mapper.ExpenseForecastExportTaskMapper;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 回访清单导出死信队列消费者。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VisitExportDeadLetterListener {
    private final ExpenseForecastExportTaskMapper taskMapper;

    /**
     * 消费最终失败的回访清单导出任务消息。
     */
    @RabbitListener(queues = VisitExportMqConfig.VISIT_EXPORT_DEAD_QUEUE)
    public void consumeDeadLetter(VisitExportTaskMessage taskMessage,
                                  Channel channel,
                                  Message rawMessage) throws Exception {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();

        try {
            // 死信队列兜底：如果任务还没有被标记为 FAILED，这里统一标记失败。
            taskMapper.markFailed(
                    taskMessage.getTaskId(),
                    "回访清单导出失败，消息已进入死信队列",
                    LocalDateTime.now()
            );

            log.error("回访清单导出任务进入死信队列，taskId={}, exportType={}",
                    taskMessage.getTaskId(), taskMessage.getExportType());

            channel.basicAck(deliveryTag, false);
        } catch (Exception ex) {
            // 死信消息处理失败时重新入队，避免死信记录也被直接丢掉。
            channel.basicNack(deliveryTag, false, true);
            log.error("处理回访清单导出死信消息失败，taskId={}", taskMessage.getTaskId(), ex);
        }
    }
}
