package com.example.cloud.dms.upload.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.example.cloud.dms.upload.dto.LargeDataUploadResult;
import com.example.cloud.dms.upload.dto.PageResult;
import com.example.cloud.dms.upload.entity.UploadLargeDataEntity;
import com.example.cloud.dms.upload.entity.UploadLargeDataRowMapping;
import com.example.cloud.dms.upload.mapper.UploadLargeDataMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class LargeDataUploadServiceImpl implements LargeDataUploadService {

    /**
     * upload_large_data 表中 varchar 类型业务字段数量。
     */
    private static final int VARCHAR_COLUMN_COUNT = 80;

    /**
     * upload_large_data 表中 decimal 类型业务字段数量。
     */
    private static final int DECIMAL_COLUMN_COUNT = 40;

    /**
     * 每批插入数据库的数据量。
     *
     * <p>EasyExcel 每读取一行会回调一次 listener。这里累计 2000 行后调用一次
     * uploadLargeDataMapper.insert(batchList)，避免 10 万行全部堆在内存里。</p>
     */
    private static final int BATCH_INSERT_SIZE = 5000;

    /**
     * 导出接口每批查询并写出的数据量。
     *
     * <p>这个值控制分页导出时 JVM 内存里单次保留的数据量。
     * 数值越大，数据库往返次数越少，但单批对象更多；数值越小，内存更稳但查询次数更多。</p>
     */
    private static final int EXPORT_PAGE_SIZE = 10000;

    /**
     * upload_large_data 表的 Excel 行字段映射。
     *
     * <p>解析 Excel 时统一通过这个映射对象找到实体字段名和字段类型，
     * 避免在代码里分散拼接 varcharCol001、decimalCol001 这类字段名。</p>
     */
    private static final List<UploadLargeDataRowMapping> ROW_MAPPINGS = UploadLargeDataRowMapping.allMappings();

    /**
     * Excel 第一张 sheet 中的数据起始行。
     *
     * <p>最简单版本默认第 1 行是表头，所以从下标 1，也就是 Excel 里的第 2 行开始入库。</p>
     */
    private static final int FIRST_DATA_ROW_INDEX = 1;

    /**
     * Batch 专用 SqlSessionTemplate。
     *
     * <p>通过该模板获取的 Mapper 使用 ExecutorType.BATCH。
     * 服务层仍在同一个 Spring 事务中执行，flushStatements() 只负责批量发送 SQL，
     * 不会提交事务，因此可以保证 10 万行数据要么全部成功，要么全部回滚。</p>
     */
    private final SqlSessionTemplate batchSqlSessionTemplate;

    /**
     * 普通 Mapper。
     *
     * <p>查询和导出不需要 Batch Executor，使用默认 Mapper 即可。
     * 上传导入时才通过 batchSqlSessionTemplate 获取 Batch Mapper。</p>
     */
    private final UploadLargeDataMapper uploadLargeDataMapper;

    public LargeDataUploadServiceImpl(@Qualifier("batchSqlSessionTemplate") SqlSessionTemplate batchSqlSessionTemplate,
                                      UploadLargeDataMapper uploadLargeDataMapper) {
        this.batchSqlSessionTemplate = batchSqlSessionTemplate;
        this.uploadLargeDataMapper = uploadLargeDataMapper;
    }

    /**
     * 接收上传文件，并直接解析 Excel 写入数据库。
     *
     * <p>当前按用户要求实现最简单版本：不把文件保存到本地，直接读取 MultipartFile 的输入流，
     * 解析第一张 sheet 后逐行写入 MySQL。这里不考虑大数据性能、字段过长、异步任务等问题。</p>
     *
     * @param file 上传文件
     * @return 上传结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LargeDataUploadResult upload(MultipartFile file) {
        long startTimeMillis = System.currentTimeMillis();

        // 防御性校验：空文件没有导入价值，提前失败可以避免创建无意义的空文件记录。
        if (file == null || file.isEmpty()) {
            long costMillis = System.currentTimeMillis() - startTimeMillis;
            log.warn("[LargeDataUploadServiceImpl.upload] Excel 导入失败, 文件为空, costMillis={}", costMillis);
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 清理原始文件名中的路径片段，避免浏览器或客户端传入包含目录的文件名。
        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename()
        );

        String uploadBatchNo = UUID.randomUUID().toString();
        int insertedRows;
        try {
            insertedRows = importExcelToDb(file, uploadBatchNo);
        } catch (RuntimeException ex) {
            long costMillis = System.currentTimeMillis() - startTimeMillis;
            log.error("[LargeDataUploadServiceImpl.upload] Excel 导入失败, originalFilename={}, size={}, costMillis={}",
                    originalFilename, file.getSize(), costMillis, ex);
            throw ex;
        }

        long costMillis = System.currentTimeMillis() - startTimeMillis;
        log.info("[LargeDataUploadServiceImpl.upload] Excel 导入成功, originalFilename={}, size={}, insertedRows={}, costMillis={}",
                originalFilename, file.getSize(), insertedRows, costMillis);

        return new LargeDataUploadResult(
                originalFilename,
                file.getSize(),
                file.getContentType(),
                LocalDateTime.now(),
                insertedRows,
                costMillis
        );
    }

    /**
     * 根据上传批次号查询数据。
     *
     * @param uploadBatchNo 上传批次号
     * @return 查询结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<UploadLargeDataEntity> queryByUploadBatchNo(String uploadBatchNo, Integer pageNum, Integer pageSize) {
        if (!StringUtils.hasText(uploadBatchNo)) {
            throw new IllegalArgumentException("上传批次号不能为空");
        }

        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
        int offset = (safePageNum - 1) * safePageSize;

        Long total = uploadLargeDataMapper.countByUploadBatchNo(uploadBatchNo);
        List<UploadLargeDataEntity> records = total == 0
                ? List.of()
                : uploadLargeDataMapper.selectPageByUploadBatchNo(uploadBatchNo, offset, safePageSize);
        long totalPages = total == 0 ? 0 : (total + safePageSize - 1) / safePageSize;

        return new PageResult<>(safePageNum, safePageSize, total, totalPages, records);
    }

    /**
     * 根据上传批次号导出数据。
     *
     * <p>导出逻辑复用查询结果，并使用 EasyExcel 直接写入响应流。
     * 这里保持同步返回：查询完成、Excel 写出完成后，请求才结束。</p>
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应
     */
    @Override
    @Transactional(readOnly = true)
    public void exportByUploadBatchNo(String uploadBatchNo, HttpServletResponse response) {
        long exportStartMillis = System.currentTimeMillis();
        if (!StringUtils.hasText(uploadBatchNo)) {
            throw new IllegalArgumentException("上传批次号不能为空");
        }

        // 对照版本：一次性查询全量数据到 dataList。数据量很大时，这里可能带来较高内存压力。
        long queryStartMillis = System.currentTimeMillis();
        List<UploadLargeDataEntity> dataList = uploadLargeDataMapper.selectByUploadBatchNo(uploadBatchNo);
        long queryCostMillis = System.currentTimeMillis() - queryStartMillis;

        String filename = "upload_large_data_" + uploadBatchNo + ".xlsx";
        setExportResponseHeader(response, filename);

        try {
            long writeStartMillis = System.currentTimeMillis();
            EasyExcel.write(response.getOutputStream(), UploadLargeDataEntity.class)
                    .sheet("upload_large_data")
                    .doWrite(dataList);
            long writeCostMillis = System.currentTimeMillis() - writeStartMillis;
            long exportCostMillis = System.currentTimeMillis() - exportStartMillis;

            log.info("[LargeDataUploadServiceImpl.exportByUploadBatchNo] 全量查询导出完成, uploadBatchNo={}, rows={}, queryCostMillis={}, writeCostMillis={}, exportCostMillis={}",
                    uploadBatchNo, dataList.size(), queryCostMillis, writeCostMillis, exportCostMillis);
        } catch (IOException ex) {
            log.error("[LargeDataUploadServiceImpl.exportByUploadBatchNo] 导出 Excel 失败, uploadBatchNo={}",
                    uploadBatchNo, ex);
            throw new IllegalStateException("导出 Excel 失败", ex);
        }
    }

    /**
     * 根据上传批次号分批查询并导出数据。
     *
     * <p>优化版本：不再一次性把所有数据查入 dataList，而是使用 id 游标分页。
     * 每次查询 EXPORT_PAGE_SIZE 条，写入 EasyExcel 后立即释放当前批次引用，
     * JVM 内存占用会比全量查询版本稳定得多。</p>
     *
     * <p>该方法仍然是同步导出：请求会一直等待所有批次查询和 Excel 写出完成。</p>
     *
     * @param uploadBatchNo 上传批次号
     * @param response HTTP 响应
     */
    @Override
    @Transactional(readOnly = true)
    public void exportByUploadBatchNoPage(String uploadBatchNo, HttpServletResponse response) {
        long exportStartMillis = System.currentTimeMillis();
        if (!StringUtils.hasText(uploadBatchNo)) {
            throw new IllegalArgumentException("上传批次号不能为空");
        }

        String filename = "upload_large_data_page_" + uploadBatchNo + ".xlsx";
        setExportResponseHeader(response, filename);

        ExcelWriter excelWriter = null;
        long lastId = 0L;
        long queryCostMillis = 0L;
        long writeCostMillis = 0L;
        int batchCount = 0;
        int exportedRows = 0;

        try {
            excelWriter = EasyExcel.write(response.getOutputStream(), UploadLargeDataEntity.class).build();
            WriteSheet writeSheet = EasyExcel.writerSheet("upload_large_data").build();

            while (true) {
                long queryStartMillis = System.currentTimeMillis();
                List<UploadLargeDataEntity> pageList = uploadLargeDataMapper.selectExportPageByUploadBatchNo(
                        uploadBatchNo,
                        lastId,
                        EXPORT_PAGE_SIZE
                );
                long currentQueryCostMillis = System.currentTimeMillis() - queryStartMillis;
                queryCostMillis += currentQueryCostMillis;

                if (pageList.isEmpty()) {
                    break;
                }

                long writeStartMillis = System.currentTimeMillis();
                excelWriter.write(pageList, writeSheet);
                long currentWriteCostMillis = System.currentTimeMillis() - writeStartMillis;
                writeCostMillis += currentWriteCostMillis;

                batchCount++;
                exportedRows += pageList.size();
                lastId = pageList.get(pageList.size() - 1).getId();

                log.info("[LargeDataUploadServiceImpl.exportByUploadBatchNoPage] 分批导出批次完成, uploadBatchNo={}, batchNo={}, batchSize={}, lastId={}, queryCostMillis={}, writeCostMillis={}, exportedRows={}",
                        uploadBatchNo,
                        batchCount,
                        pageList.size(),
                        lastId,
                        currentQueryCostMillis,
                        currentWriteCostMillis,
                        exportedRows);
            }

            long exportCostMillis = System.currentTimeMillis() - exportStartMillis;
            log.info("[LargeDataUploadServiceImpl.exportByUploadBatchNoPage] 分批导出完成, uploadBatchNo={}, exportedRows={}, batchCount={}, queryCostMillis={}, writeCostMillis={}, exportCostMillis={}",
                    uploadBatchNo, exportedRows, batchCount, queryCostMillis, writeCostMillis, exportCostMillis);
        } catch (IOException ex) {
            log.error("[LargeDataUploadServiceImpl.exportByUploadBatchNoPage] 分批导出 Excel 失败, uploadBatchNo={}",
                    uploadBatchNo, ex);
            throw new IllegalStateException("分批导出 Excel 失败", ex);
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 设置 Excel 导出响应头。
     *
     * <p>文件名使用 UTF-8 编码，避免中文或特殊字符在浏览器下载时乱码。</p>
     *
     * @param response HTTP 响应
     * @param filename 下载文件名
     */
    private void setExportResponseHeader(HttpServletResponse response, String filename) {
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFilename);
    }

    /**
     * 解析 Excel 并把数据写入 upload_large_data 表。
     *
     * <p>使用 EasyExcel 流式读取第一个 sheet。读取过程中每累计 2000 行数据，
     * 就使用 MyBatis Batch Executor flush 一次批处理语句。
     * Excel 列顺序约定如下：
     * 第 1 列写入 upload_batch_no；
     * 第 2 ~ 81 列写入 varchar_col_001 ~ varchar_col_080；
     * 第 82 ~ 121 列写入 decimal_col_001 ~ decimal_col_040。</p>
     *
     * @param file 上传的 Excel 文件
     * @param uploadBatchNo 本次导入批次号
     * @return 成功写入数据库的行数
     */
    private int importExcelToDb(MultipartFile file, String uploadBatchNo) {
        long importStartMillis = System.currentTimeMillis();
        UploadLargeDataListener listener = new UploadLargeDataListener(uploadBatchNo);

        try (InputStream inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream, listener)
                    .sheet(0)
                    .headRowNumber(FIRST_DATA_ROW_INDEX)
                    .doRead();
        } catch (Exception ex) {
            log.error("[LargeDataUploadServiceImpl.importExcelToDb] Excel 导入失败, originalFilename={}",
                    file.getOriginalFilename(), ex);
            throw new IllegalStateException("Excel 导入数据库失败", ex);
        }

        long importCostMillis = System.currentTimeMillis() - importStartMillis;
        log.info("[LargeDataUploadServiceImpl.importExcelToDb] Excel 导入细分耗时, readRows={}, insertedRows={}, batchCount={}, convertCostMillis={}, insertCostMillis={}, importCostMillis={}",
                listener.getReadRows(),
                listener.getInsertedRows(),
                listener.getBatchCount(),
                listener.getConvertCostMillis(),
                listener.getInsertCostMillis(),
                importCostMillis);

        return listener.getInsertedRows();
    }

    /**
     * 将 Excel 的一行转换为 upload_large_data 表实体。
     *
     * <p>为了先实现最简单版本，这里不处理“字段过长”问题，也不做复杂校验。
     * 字符列不足 80 个时补 null；数字列为空时补 null，非空时按 BigDecimal 解析。</p>
     */
    private UploadLargeDataEntity buildEntity(Map<Integer, String> row, String uploadBatchNo) {
        UploadLargeDataEntity entity = new UploadLargeDataEntity();
        String excelBatchNo = getCellStringValue(row, 0);
        entity.setUploadBatchNo(excelBatchNo.isBlank() ? uploadBatchNo : excelBatchNo);

        for (UploadLargeDataRowMapping mapping : ROW_MAPPINGS) {
            String value = getCellStringValue(row, mapping.getExcelColumnIndex());
            mapping.setEntityValue(entity, value.isBlank() ? null : value);
        }

        return entity;
    }

    /**
     * 判断一行是否为空行。
     *
     * <p>只检查本表关心的前 121 列：1 个批次号 + 120 个业务字段。</p>
     */
    private boolean isBlankRow(Map<Integer, String> row) {
        for (int columnIndex = 0; columnIndex <= VARCHAR_COLUMN_COUNT + DECIMAL_COLUMN_COUNT; columnIndex++) {
            if (!getCellStringValue(row, columnIndex).isBlank()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取单元格字符串值。
     *
     * <p>EasyExcel 在未指定实体类时，会把一行数据读成 Map，key 为列下标，value 为单元格文本。</p>
     */
    private String getCellStringValue(Map<Integer, String> row, int columnIndex) {
        String value = row.get(columnIndex);
        return value == null ? "" : value.trim();
    }

    /**
     * EasyExcel 流式读取监听器。
     *
     * <p>invoke 方法每读取到一行就执行一次。这里使用 batchList 临时缓存 2000 行，
     * 满批次后循环调用单行 insert(entity)，再通过 batchSqlSessionTemplate.flushStatements()
     * 将这 2000 条批处理语句发送给数据库。</p>
     *
     * <p>flushStatements() 不会提交事务；外层 upload() 方法上的 @Transactional 才是事务边界。</p>
     */
    private class UploadLargeDataListener extends AnalysisEventListener<Map<Integer, String>> {

        private final UploadLargeDataMapper batchMapper;

        private final String uploadBatchNo;

        private final List<UploadLargeDataEntity> batchList = new ArrayList<>(BATCH_INSERT_SIZE);

        private int readRows;

        private int insertedRows;

        private int batchCount;

        private long convertCostMillis;

        private long insertCostMillis;

        private UploadLargeDataListener(String uploadBatchNo) {
            this.batchMapper = batchSqlSessionTemplate.getMapper(UploadLargeDataMapper.class);
            this.uploadBatchNo = uploadBatchNo;
        }

        @Override
        public void invoke(Map<Integer, String> row, AnalysisContext context) {
            if (row == null || isBlankRow(row)) {
                return;
            }

            long convertStartMillis = System.currentTimeMillis();
            batchList.add(buildEntity(row, uploadBatchNo));
            convertCostMillis += System.currentTimeMillis() - convertStartMillis;
            readRows++;

            if (batchList.size() >= BATCH_INSERT_SIZE) {
                flush();
            }
        }

        @Override
        public void doAfterAllAnalysed(AnalysisContext context) {
            flush();
        }

        private void flush() {
            if (batchList.isEmpty()) {
                return;
            }

            int currentBatchSize = batchList.size();
            long insertStartMillis = System.currentTimeMillis();

            // Batch Executor 的关键点：循环调用同一个单行 insert 模板。
            // MyBatis 会先缓存这些语句，flushStatements() 时再成批发送给数据库。
            for (UploadLargeDataEntity entity : batchList) {
                batchMapper.insert(entity);
            }
            batchSqlSessionTemplate.flushStatements();

            long currentInsertCostMillis = System.currentTimeMillis() - insertStartMillis;

            batchCount++;
            insertedRows += currentBatchSize;
            insertCostMillis += currentInsertCostMillis;

            log.info("[LargeDataUploadServiceImpl.UploadLargeDataListener.flush] Excel 批次入库完成, batchNo={}, batchSize={}, insertedRows={}, batchCostMillis={}, totalInsertedRows={}",
                    batchCount, currentBatchSize, currentBatchSize, currentInsertCostMillis, insertedRows);
            batchList.clear();
        }

        private int getReadRows() {
            return readRows;
        }

        private int getInsertedRows() {
            return insertedRows;
        }

        private int getBatchCount() {
            return batchCount;
        }

        private long getConvertCostMillis() {
            return convertCostMillis;
        }

        private long getInsertCostMillis() {
            return insertCostMillis;
        }
    }

}
