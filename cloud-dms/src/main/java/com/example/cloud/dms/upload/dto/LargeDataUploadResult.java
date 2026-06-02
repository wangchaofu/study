package com.example.cloud.dms.upload.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LargeDataUploadResult {

    /**
     * 客户端上传时携带的原始文件名，仅用于页面展示和问题排查。
     */
    private String originalFilename;

    /**
     * 文件大小，单位为字节。
     */
    private Long fileSize;

    /**
     * 客户端上报的文件 MIME 类型，例如 text/csv 或 application/vnd.ms-excel。
     *
     * <p>该值由客户端提供，后续真正解析文件时不能只依赖它做安全判断。</p>
     */
    private String contentType;

    /**
     * 文件上传完成时间。
     */
    private LocalDateTime uploadTime;

    /**
     * 本次上传后同步写入数据库的行数。
     *
     * <p>当前版本会在上传接口内使用 EasyExcel 解析，并按批次 insert。
     * 后续做性能优化时，可以用这个值观察一次导入实际写入了多少行。</p>
     */
    private Integer insertedRows;

    /**
     * 上传接口整体耗时，单位毫秒。
     *
     * <p>统计范围从进入 upload 方法开始，到 Excel 读取和数据库插入全部完成为止。</p>
     */
    private Long uploadCostMillis;
}
