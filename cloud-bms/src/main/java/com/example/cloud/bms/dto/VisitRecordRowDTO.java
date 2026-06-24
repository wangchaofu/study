package com.example.cloud.bms.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 回访清单查询行。
 */
@Data
public class VisitRecordRowDTO {
    /** 主键 ID。 */
    private Long id;

    /** 客户姓名。 */
    private String customerName;

    /** 客户手机号。 */
    private String customerPhone;

    /** 负责人。 */
    private String ownerName;

    /** 回访状态。 */
    private String visitStatus;

    /** 计划回访时间。 */
    private LocalDateTime planVisitTime;

    /** 实际回访时间。 */
    private LocalDateTime actualVisitTime;

    /** 备注。 */
    private String remark;
}
