package com.example.cloud.bms.service.impl;

import com.example.cloud.bms.dto.ExpenseForecastExportTaskCreateResultDTO;
import com.example.cloud.bms.dto.VisitExportTaskMessage;
import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.entity.ExpenseForecastExportTaskEntity;
import com.example.cloud.bms.enums.ExportTaskStatus;
import com.example.cloud.bms.mapper.ExpenseForecastExportTaskMapper;
import com.example.cloud.bms.service.VisitRecordExportService;
import com.example.cloud.common.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 回访清单导出服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VisitRecordExportServiceImpl implements VisitRecordExportService {
    /** 回访清单导出类型。 */
    private static final String EXPORT_TYPE = "VISIT_RECORD";

    /** 演示用户 ID。 */
    private static final String DEMO_USER_ID = "system";

    /** 演示用户名。 */
    private static final String DEMO_USER_NAME = "demoUser";

    private final ExpenseForecastExportTaskMapper taskMapper;

    private final VisitExportTaskProducer producer;

    private final ObjectMapper objectMapper;

    /**
     * 创建任务并发送 MQ。
     */
    @Override
    public ExpenseForecastExportTaskCreateResultDTO createTask(VisitRecordQueryDTO query) {
        try {
            VisitRecordQueryDTO safeQuery = query == null ? new VisitRecordQueryDTO() : query;
            String taskId = UUID.randomUUID().toString().replace("-", "");
            String queryJson = objectMapper.writeValueAsString(safeQuery);
            LocalDateTime now = LocalDateTime.now();

            ExpenseForecastExportTaskEntity task = new ExpenseForecastExportTaskEntity();
            task.setTaskId(taskId);
            task.setReportType(EXPORT_TYPE);
            task.setStatus(ExportTaskStatus.PENDING.name());
            task.setExportedRows(0L);
            task.setQueryParamJson(queryJson);
            task.setUserId(DEMO_USER_ID);
            task.setUserName(DEMO_USER_NAME);
            task.setRetryCount(0);
            task.setCreatedAt(now);
            task.setUpdatedAt(now);
            taskMapper.insert(task);

            VisitExportTaskMessage message = new VisitExportTaskMessage();
            message.setTaskId(taskId);
            message.setExportType(EXPORT_TYPE);
            message.setQueryParamJson(queryJson);
            message.setUserId(DEMO_USER_ID);
            message.setUserName(DEMO_USER_NAME);

            try {
                producer.send(message);
            } catch (Exception ex) {
                // MQ 发送失败时不删除任务，保留 PENDING 状态，后续补偿任务可重发。
                taskMapper.markMqSendFailed(taskId, trimFailReason(ex.getMessage()));
            }

            return new ExpenseForecastExportTaskCreateResultDTO(taskId, ExportTaskStatus.PENDING.name());
        } catch (Exception ex) {
            log.error("创建回访清单导出任务失败，query={}", query, ex);
            throw new BusinessException("创建回访清单导出任务失败", ex);
        }
    }

    /**
     * 限制 MQ 失败原因长度。
     */
    private String trimFailReason(String reason) {
        if (reason == null) {
            return "MQ发送失败";
        }
        return reason.length() > 1000 ? reason.substring(0, 1000) : reason;
    }
}
