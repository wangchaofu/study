package com.example.cloud.dms.upload.controller;

import com.example.cloud.dms.common.config.ApiCode;
import com.example.cloud.common.web.ResponseInfo;
import com.example.cloud.dms.upload.dto.LargeDataUploadResult;
import com.example.cloud.dms.upload.dto.PageResult;
import com.example.cloud.dms.upload.entity.UploadLargeDataEntity;
import com.example.cloud.dms.upload.service.LargeDataUploadService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/large-data")
public class LargeDataUploadController {

    /**
     * 大数据文件上传服务。
     *
     * <p>当前最简单版本会在上传接口内同步完成三件事：
     * 1. 接收 Excel 文件；
     * 2. 读取上传文件流；
     * 3. 解析第一张 sheet，并逐行写入 upload_large_data 表。</p>
     *
     * <p>这种实现适合作为“未优化基线版本”，后续可以和批量 insert、异步导入、
     * LOAD DATA 等优化方案做耗时对比。</p>
     */
    private final LargeDataUploadService largeDataUploadService;

    /**
     * 上传大数据文件。
     *
     * <p>调用方式示例：
     * curl -F "file=@/path/to/data.xlsx" http://localhost:8083/large-data/upload/file</p>
     *
     * @param file multipart/form-data 中名为 file 的文件
     * @return 上传结果，包含原文件名、大小、类型、上传时间和入库行数
     */
    @PostMapping("/upload/file")
    public ResponseInfo upload(@RequestPart("file") MultipartFile file) {
        LargeDataUploadResult result = largeDataUploadService.upload(file);
        return new ResponseInfo(ApiCode.SUCCESS, ApiCode.MSG_SUCCESS, result);
    }

    /**
     * 根据上传批次号查询数据。
     *
     * @param uploadBatchNo 上传批次号
     * @return 该批次下的 upload_large_data 数据
     */
    @GetMapping("/query")
    public ResponseInfo query(@RequestParam("uploadBatchNo") String uploadBatchNo,
                              @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                              @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        PageResult<UploadLargeDataEntity> pageResult =
                largeDataUploadService.queryByUploadBatchNo(uploadBatchNo, pageNum, pageSize);
        return new ResponseInfo(ApiCode.SUCCESS, ApiCode.MSG_SUCCESS, pageResult);
    }

    /**
     * 根据上传批次号导出查询结果。
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应，用于写出 xlsx 文件
     */
    @GetMapping("/export")
    public void export(@RequestParam("uploadBatchNo") String uploadBatchNo, HttpServletResponse response) {
        largeDataUploadService.exportByUploadBatchNo(uploadBatchNo, response);
    }

    /**
     * 根据上传批次号分批查询并导出查询结果。
     *
     * <p>该接口用于和 /large-data/export 对比导出性能与内存占用。
     * 前端当前不需要修改，可以通过浏览器或 curl 单独访问该接口压测。</p>
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应，用于写出 xlsx 文件
     */
    @GetMapping("/export/page")
    public void exportPage(@RequestParam("uploadBatchNo") String uploadBatchNo, HttpServletResponse response) {
        largeDataUploadService.exportByUploadBatchNoPage(uploadBatchNo, response);
    }
}
