package com.example.cloud.bms.controller;

import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.entity.ExpenseForecastExportDownloadFile;
import com.example.cloud.bms.service.ExpenseForecastExportService;
import com.example.cloud.bms.service.VisitRecordExportService;
import com.example.cloud.bms.service.VisitRecordService;
import com.example.cloud.common.web.ResponseInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * 回访清单接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/bms/visit-record")
public class VisitRecordController {

    private final VisitRecordService visitRecordService;

    private final VisitRecordExportService visitRecordExportService;

    private final ExpenseForecastExportService exportService;


    /**
     * 分页查询回访清单。
     */
    @GetMapping("/page")
    public ResponseInfo page(@ModelAttribute VisitRecordQueryDTO query) {
        return ResponseInfo.success(visitRecordService.page(query));
    }

    /**
     * 创建回访清单导出任务。
     */
    @PostMapping("/export/tasks")
    public ResponseInfo createExportTask(@RequestBody VisitRecordQueryDTO query) {
        return ResponseInfo.success(visitRecordExportService.createTask(query));
    }

    /**
     * 下载回访清单导出文件。
     */
    @GetMapping("/export/tasks/{taskId}/download")
    public void downloadExportTask(@PathVariable("taskId") String taskId,
                                   HttpServletResponse response) throws IOException {
        ExpenseForecastExportDownloadFile downloadFile = exportService.getDownloadFile(taskId);
        String encodedFilename = URLEncoder.encode(downloadFile.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        // 设置 Excel 下载响应头。
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFilename);
        response.setContentLengthLong(Files.size(downloadFile.getPath()));
        Files.copy(downloadFile.getPath(), response.getOutputStream());
    }
}
