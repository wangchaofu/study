package com.example.cloud.bms.job;

import com.example.cloud.bms.dto.ExpenseForecastExportCompensateResultDTO;
import com.example.cloud.bms.service.ExpenseForecastExportService;
import com.example.cloud.bms.service.impl.VisitExportMqCompensateService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * BMS 导出任务补偿 XXL-JOB 处理器。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmsExportTaskCompensateJobHandler {

    private final ExpenseForecastExportService expenseForecastExportService;

    private final VisitExportMqCompensateService visitExportMqCompensateService;

    /**
     * 导出任务补偿定时任务入口。
     */
    @XxlJob("bmsExportTaskCompensateJobHandler")
    public void bmsExportTaskCompensateJobHandler() {
        // 调用 BMS 导出补偿服务，扫描 RUNNING/PENDING 超时任务。
        ExpenseForecastExportCompensateResultDTO result =
                expenseForecastExportService.compensateTimeoutTasks();

        int mqCompensated = visitExportMqCompensateService.compensateUnsentTasks();

        // 写入 XXL-JOB Admin 调度日志，方便在调度中心查看补偿结果。
        XxlJobHelper.log(result.getMessage());

        // 写入应用日志，方便本地 IDEA 控制台或服务器日志排查。
        log.info(result.getMessage());
        log.info("回访清单 MQ 投递补偿完成，成功重发 {} 个任务", mqCompensated);
    }
}
