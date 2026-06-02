package com.example.cloud.dms.upload.service;

import com.example.cloud.dms.upload.dto.LargeDataUploadResult;
import com.example.cloud.dms.upload.dto.PageResult;
import com.example.cloud.dms.upload.entity.UploadLargeDataEntity;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LargeDataUploadService {

    /**
     * 解析上传的 Excel 并写入 upload_large_data 表。
     *
     * <p>当前是学习用的最简单同步版本：HTTP 请求会一直等待 Excel 解析和逐行 insert 完成。
     * 后续优化时，可以将这里拆成“上传接口 + 异步导入任务 + 进度查询”。</p>
     *
     * @param file 前端通过 multipart/form-data 上传的文件
     * @return 文件入库后的结果信息
     */
    LargeDataUploadResult upload(MultipartFile file);

    /**
     * 根据上传批次号查询 upload_large_data 表数据。
     *
     * @param uploadBatchNo 上传批次号
     * @return 查询结果
     */
    PageResult<UploadLargeDataEntity> queryByUploadBatchNo(String uploadBatchNo, Integer pageNum, Integer pageSize);

    /**
     * 根据上传批次号查询数据并导出 Excel。
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应
     */
    void exportByUploadBatchNo(String uploadBatchNo, HttpServletResponse response);

    /**
     * 根据上传批次号分批查询并导出 Excel。
     *
     * <p>该方法用于和一次性全量查询导出做对比：数据库按 id 游标分页查询，
     * EasyExcel 分批写出，避免全量数据一次性进入 JVM 内存。</p>
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应
     */
    void exportByUploadBatchNoPage(String uploadBatchNo, HttpServletResponse response);
}
