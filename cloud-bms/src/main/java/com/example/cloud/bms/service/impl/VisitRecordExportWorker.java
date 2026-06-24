package com.example.cloud.bms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.example.cloud.bms.config.ExpenseForecastExportProperties;
import com.example.cloud.bms.dto.VisitRecordExportRowDTO;
import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.entity.ExpenseForecastExportTaskEntity;
import com.example.cloud.bms.mapper.ExpenseForecastExportTaskMapper;
import com.example.cloud.bms.mapper.VisitRecordMapper;
import com.example.cloud.common.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 回访清单导出执行器。
 */
@Service
@RequiredArgsConstructor
public class VisitRecordExportWorker {
    private final VisitRecordMapper visitRecordMapper;

    private final ExpenseForecastExportTaskMapper taskMapper;

    private final ExpenseForecastExportProperties properties;

    private final ObjectMapper objectMapper;

    /**
     * 执行回访清单导出。
     */
    public void export(String taskId) {
        ExpenseForecastExportTaskEntity task = taskMapper.selectByTaskId(taskId);
        if (task == null) {
            throw new BusinessException("导出任务不存在");
        }

        Path tempPath = null;
        try {
            LocalDateTime startedAt = LocalDateTime.now();
            taskMapper.markRunning(taskId, startedAt);

            Files.createDirectories(Path.of(properties.getNasRootPath()));
            String fileName = "visit_record_" + taskId + ".xlsx";
            Path finalPath = Path.of(properties.getNasRootPath()).resolve(fileName).normalize();
            tempPath = Path.of(properties.getNasRootPath()).resolve(fileName + ".tmp").normalize();

            VisitRecordQueryDTO query = objectMapper.readValue(task.getQueryParamJson(), VisitRecordQueryDTO.class);
            long exportedRows = writeExcel(query, tempPath);
            Files.move(tempPath, finalPath, StandardCopyOption.REPLACE_EXISTING);

            LocalDateTime finishedAt = LocalDateTime.now();
            LocalDateTime expireAt = finishedAt.plusHours(properties.getExpireHours());
            taskMapper.markSuccess(taskId, fileName, finalPath.toString(), exportedRows, finishedAt, expireAt);
        } catch (Exception ex) {
            cleanTempFile(tempPath);
            throw new BusinessException("回访清单导出失败：" + safeMessage(ex), ex);
        }
    }

    /**
     * 流式查询并分批写入 Excel。
     */
    private long writeExcel(VisitRecordQueryDTO query, Path tempPath) {
        ExcelWriter excelWriter = null;
        List<VisitRecordExportRowDTO> batchRows = new ArrayList<>(properties.getWriteBatchSize());
        AtomicLong exportedRows = new AtomicLong();

        try {
            // 写入临时文件，成功后再移动为正式文件，避免用户下载到半成品。
            excelWriter = EasyExcel.write(tempPath.toFile(), VisitRecordExportRowDTO.class).build();
            WriteSheet writeSheet = EasyExcel.writerSheet("回访清单").build();
            ExcelWriter writer = excelWriter;

            visitRecordMapper.streamVisitRecords(query, context -> {
                batchRows.add(VisitRecordExportRowDTO.from(context.getResultObject()));

                // 达到批次大小就刷入 Excel，控制内存占用。
                if (batchRows.size() >= properties.getWriteBatchSize()) {
                    writer.write(batchRows, writeSheet);
                    exportedRows.addAndGet(batchRows.size());
                    batchRows.clear();
                }
            });

            // 写入最后不足一批的数据。
            if (!batchRows.isEmpty()) {
                excelWriter.write(batchRows, writeSheet);
                exportedRows.addAndGet(batchRows.size());
                batchRows.clear();
            }
            return exportedRows.get();
        } finally {
            // EasyExcel 必须 finish，否则文件结构可能不完整。
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 删除失败时残留的临时文件。
     */
    private void cleanTempFile(Path tempPath) {
        if (tempPath == null) {
            return;
        }
        try {
            Files.deleteIfExists(tempPath);
        } catch (Exception ignored) {
            // 临时文件清理失败不覆盖原始导出异常。
        }
    }

    /**
     * 提取安全错误信息。
     */
    private String safeMessage(Exception ex) {
        return ex.getMessage() == null ? "未知错误" : ex.getMessage();
    }
}
