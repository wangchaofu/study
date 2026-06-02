package com.example.cloud.dms.fnData.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 组合群与组合对应关系表(CmbGroupRelation)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:33:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CmbGroupRelationEntity implements Serializable {
    private static final long serialVersionUID = -55896077781603666L;
    /**
     * 物理主键
     */
    private Long idCmbGroupRelation;

    /**
     * 组合群代码
     */
    private String nodeId;

    /**
     * 组合代码
     */
    private String cmbno;

    /**
     * 生效日期
     */
    private LocalDate startDate;

    /**
     * 失效日期
     */
    private LocalDate endDate;

    /**
     * 数据状态
     */
    private String dataState;

    /**
     * 数据来源
     */
    private String source;

    /**
     *  创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdDate;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private LocalDateTime updatedDate;
}

