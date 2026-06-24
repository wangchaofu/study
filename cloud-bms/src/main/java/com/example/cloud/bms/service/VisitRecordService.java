package com.example.cloud.bms.service;

import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.dto.VisitRecordRowDTO;
import com.github.pagehelper.PageInfo;

/**
 * 回访清单服务。
 */
public interface VisitRecordService {
    /**
     * 分页查询回访清单。
     */
    PageInfo<VisitRecordRowDTO> page(VisitRecordQueryDTO query);
}
