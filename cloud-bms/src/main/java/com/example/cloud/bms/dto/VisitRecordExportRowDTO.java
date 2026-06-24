package com.example.cloud.bms.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 回访清单 Excel 导出行。
 */
@Data
public class VisitRecordExportRowDTO {
    /** 客户姓名。 */
    @ExcelProperty("客户姓名")
    private String customerName;

    /** 客户手机号。 */
    @ExcelProperty("客户手机号")
    private String customerPhone;

    /** 负责人。 */
    @ExcelProperty("负责人")
    private String ownerName;

    /** 回访状态。 */
    @ExcelProperty("回访状态")
    private String visitStatus;

    /** 计划回访时间。 */
    @ExcelProperty("计划回访时间")
    private LocalDateTime planVisitTime;

    /** 实际回访时间。 */
    @ExcelProperty("实际回访时间")
    private LocalDateTime actualVisitTime;

    /** 备注。 */
    @ExcelProperty("备注")
    private String remark;

    /**
     * 从查询行转换为导出行。
     */
    public static VisitRecordExportRowDTO from(VisitRecordRowDTO row) {
        VisitRecordExportRowDTO exportRow = new VisitRecordExportRowDTO();
        exportRow.setCustomerName(row.getCustomerName());
        exportRow.setCustomerPhone(row.getCustomerPhone());
        exportRow.setOwnerName(row.getOwnerName());
        exportRow.setVisitStatus(row.getVisitStatus());
        exportRow.setPlanVisitTime(row.getPlanVisitTime());
        exportRow.setActualVisitTime(row.getActualVisitTime());
        exportRow.setRemark(row.getRemark());
        return exportRow;
    }
}
