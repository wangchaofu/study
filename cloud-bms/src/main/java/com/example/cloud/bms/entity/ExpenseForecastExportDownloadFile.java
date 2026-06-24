package com.example.cloud.bms.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.nio.file.Path;

/**
 * 导出文件下载信息。
 */
@Data
@AllArgsConstructor
public class ExpenseForecastExportDownloadFile {

    /**
     * 文件绝对路径。
     */
    private Path path;

    /**
     * 下载时展示的文件名。
     */
    private String fileName;
}
