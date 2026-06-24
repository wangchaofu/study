package com.example.cloud.bms.dto;

import lombok.Data;

/**
 * 回访清单查询条件。
 */
@Data
public class VisitRecordQueryDTO {
    /** 客户姓名，支持模糊查询。 */
    private String customerName;

    /** 回访状态。 */
    private String visitStatus;

    /** 当前页码。 */
    private int pageNum;

    /** 每页条数。 */
    private int pageSize;
}
