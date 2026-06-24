package com.example.cloud.bms.dto;

import lombok.Data;

/**
 * 费用预测导出任务补偿结果。
 */
@Data
public class ExpenseForecastExportCompensateResultDTO {
    /**
     * 本次扫描到的超时 RUNNING 任务数量。
     */
    private int scannedRunning;

    /**
     * 成功标记失败的 RUNNING 任务数量。
     */
    private int failedRunning;

    /**
     * 本次扫描到的超时 PENDING 任务数量。
     */
    private int scannedPending;

    /**
     * 成功标记失败的 PENDING 任务数量。
     */
    private int failedPending;

    /**
     * 本次补偿任务的汇总文案。
     */
    private String message;
}
