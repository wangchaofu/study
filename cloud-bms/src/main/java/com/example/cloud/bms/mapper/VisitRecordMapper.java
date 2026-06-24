package com.example.cloud.bms.mapper;

import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.dto.VisitRecordRowDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

import java.util.List;

/**
 * 回访清单 Mapper。
 */
@Mapper
public interface VisitRecordMapper {
    /**
     * 分页查询回访清单。
     */
    List<VisitRecordRowDTO> pageVisitRecords(VisitRecordQueryDTO query);

    /**
     * 流式查询回访清单，用于大数据量导出。
     */
    void streamVisitRecords(@Param("query") VisitRecordQueryDTO query,
                            ResultHandler<VisitRecordRowDTO> resultHandler);
}
