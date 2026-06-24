package com.example.cloud.bms.service.impl;

import com.example.cloud.bms.dto.VisitExportTaskMessage;
import com.example.cloud.bms.entity.ExpenseForecastExportTaskEntity;
import com.example.cloud.bms.mapper.ExpenseForecastExportTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 回访清单导出 MQ 投递补偿服务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VisitExportMqCompensateService {
    /** 回访清单导出类型。 */
    private static final String EXPORT_TYPE = "VISIT_RECORD";

    /** 单次最多补偿数量。 */
    private static final int LIMIT = 100;

    private final ExpenseForecastExportTaskMapper taskMapper;

    private final VisitExportTaskProducer producer;


    /**
     * 补偿未成功投递 MQ 的任务。
     */
    public int compensateUnsentTasks() {
        // 延迟 1 分钟再补偿，避免刚创建的任务和正常发送流程打架。
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(1);

        List<ExpenseForecastExportTaskEntity> tasks =
                taskMapper.selectUnsentPendingTasks(EXPORT_TYPE, deadline, LIMIT);

        int submittedCount = 0;
        for (ExpenseForecastExportTaskEntity task : tasks) {
            try {
                VisitExportTaskMessage message = new VisitExportTaskMessage();
                message.setTaskId(task.getTaskId());
                message.setExportType(task.getReportType());
                message.setQueryParamJson(task.getQueryParamJson());
                message.setUserId(task.getUserId());
                message.setUserName(task.getUserName());

                producer.send(message);
                // 这里只代表发送请求已提交，真正投递成功由 Confirm ack 回调写入 mq_sent_at。
                submittedCount++;
            } catch (Exception ex) {
                // 补偿失败继续保留 PENDING，下一轮还能再补。
                taskMapper.markMqSendFailed(task.getTaskId(), trimFailReason(ex.getMessage()));
                log.warn("回访清单导出 MQ 补偿发送失败，taskId={}", task.getTaskId(), ex);
            }
        }

        return submittedCount;
    }

    /**
     * 限制失败原因长度。
     */
    private String trimFailReason(String reason) {
        if (reason == null) {
            return "MQ补偿发送失败";
        }
        return reason.length() > 1000 ? reason.substring(0, 1000) : reason;
    }
}
