package com.example.cloud.dms.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 组合群与子组合群对应关系表(CmbGroupStructure)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:34:06
 */
@Data
public class CmbGroupStructureEntity implements Serializable {
    private static final long serialVersionUID = -24759298255953763L;

    /**
     * 物理主键
     */
    private Long idCmbGroupStructure;

    /**
     * 组合群代码
     */
    private String nodeId;

    /**
     * 下级组合群代码
     */
    private String subNodeId;

    /**
     * 数据状态
     */
    private String dataState;

    /**
     * 关系类型
     */
    private String topicType;

    /**
     * 创建人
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
