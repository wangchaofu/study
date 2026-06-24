package com.example.cloud.bms.service;

import com.example.cloud.bms.dto.ExpenseForecastExportTaskCreateResultDTO;
import com.example.cloud.bms.dto.VisitRecordQueryDTO;

/**
 * 回访清单导出服务。
 */
public interface VisitRecordExportService {
    /**
     * 创建回访清单导出任务。
     */
    ExpenseForecastExportTaskCreateResultDTO createTask(VisitRecordQueryDTO query);
}
