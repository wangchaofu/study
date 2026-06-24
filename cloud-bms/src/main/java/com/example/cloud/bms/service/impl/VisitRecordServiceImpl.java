package com.example.cloud.bms.service.impl;

import com.example.cloud.bms.dto.VisitRecordQueryDTO;
import com.example.cloud.bms.dto.VisitRecordRowDTO;
import com.example.cloud.bms.mapper.VisitRecordMapper;
import com.example.cloud.bms.service.VisitRecordService;
import com.example.cloud.common.exception.BusinessException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import java.util.List;
import java.util.Set;

/**
 * 回访清单服务实现。
 */
@Service
@RequiredArgsConstructor
public class VisitRecordServiceImpl implements VisitRecordService {
    /**
     * 默认页码。
     */
    private static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 默认每页条数。
     */
    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大每页条数。
     */
    private static final int MAX_PAGE_SIZE = 100;

    /**
     * 允许查询的回访状态。
     */
    private static final Set<String> ALLOWED_STATUS = Set.of("PENDING", "DONE", "FAILED");

    private final VisitRecordMapper visitRecordMapper;

    /**
     * 分页查询回访清单。
     */
    @Override
    public PageInfo<VisitRecordRowDTO> page(VisitRecordQueryDTO query) {
        VisitRecordQueryDTO safeQuery = normalizeQuery(query);
        PageHelper.startPage(safeQuery.getPageNum(), safeQuery.getPageSize());
        try {
            List<VisitRecordRowDTO> rows = visitRecordMapper.pageVisitRecords(safeQuery);
            return new PageInfo<>(rows);
        } finally {
            // 清理分页上下文，避免影响同线程后续查询。
            PageHelper.clearPage();
        }
    }

    /**
     * 标准化查询条件。
     */
    private VisitRecordQueryDTO normalizeQuery(VisitRecordQueryDTO query) {
        if (query == null) {
            query = new VisitRecordQueryDTO();
        }
        if (query.getPageNum() <= 0) {
            query.setPageNum(DEFAULT_PAGE_NUM);
        }
        if (query.getPageSize() <= 0) {
            query.setPageSize(DEFAULT_PAGE_SIZE);
        }
        if (query.getPageSize() > MAX_PAGE_SIZE) {
            query.setPageSize(MAX_PAGE_SIZE);
        }
        if (StringUtils.hasText(query.getVisitStatus())
                && !ALLOWED_STATUS.contains(query.getVisitStatus())) {
            throw new BusinessException("回访状态不合法");
        }
        return query;
    }
}
