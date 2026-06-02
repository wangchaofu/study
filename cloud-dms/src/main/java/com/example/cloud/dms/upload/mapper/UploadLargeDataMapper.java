package com.example.cloud.dms.upload.mapper;

import com.example.cloud.dms.upload.entity.UploadLargeDataEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * upload_large_data 表的数据访问层。
 *
 * <p>当前为了配合 MyBatis Batch Executor，Mapper 只保留单行 insert。
 * 服务层会循环调用该方法，真正的批量发送由 Batch Executor 和 JDBC 驱动完成。</p>
 */
@Mapper
public interface UploadLargeDataMapper {

    /**
     * 插入 Excel 中的一行数据。
     *
     * @param entity Excel 单行数据实体
     * @return 影响行数
     */
    int insert(UploadLargeDataEntity entity);

    /**
     * 根据上传批次号查询数据。
     *
     * @param uploadBatchNo 上传批次号
     * @return 该批次下的所有上传明细
     */
    List<UploadLargeDataEntity> selectByUploadBatchNo(@Param("uploadBatchNo") String uploadBatchNo);

    /**
     * 统计指定上传批次号下的数据总数。
     *
     * @param uploadBatchNo 上传批次号
     * @return 总记录数
     */
    Long countByUploadBatchNo(@Param("uploadBatchNo") String uploadBatchNo);

    /**
     * 根据上传批次号分页查询数据。
     *
     * @param uploadBatchNo 上传批次号
     * @param offset 偏移量
     * @param pageSize 每页条数
     * @return 当前页数据
     */
    List<UploadLargeDataEntity> selectPageByUploadBatchNo(@Param("uploadBatchNo") String uploadBatchNo,
                                                          @Param("offset") Integer offset,
                                                          @Param("pageSize") Integer pageSize);

    /**
     * 根据上传批次号做导出专用的游标分页查询。
     *
     * <p>导出场景只需要顺序扫描全量数据，不需要跳页，因此使用 id > lastId 的方式。
     * 这种方式比 limit offset 深分页更稳定，数据量越大优势越明显。</p>
     *
     * @param uploadBatchNo 上传批次号
     * @param lastId 上一批最后一条数据的主键 ID，第一次传 0
     * @param pageSize 每批查询条数
     * @return 当前批次数据
     */
    List<UploadLargeDataEntity> selectExportPageByUploadBatchNo(@Param("uploadBatchNo") String uploadBatchNo,
                                                                @Param("lastId") Long lastId,
                                                                @Param("pageSize") Integer pageSize);
}
