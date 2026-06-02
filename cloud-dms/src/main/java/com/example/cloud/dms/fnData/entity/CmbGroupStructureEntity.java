package com.example.cloud.dms.fnData.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 组合群与子组合群对应关系表(CmbGroupStructure)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:34:06
 */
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
     * 删除标志
     */
    private String deleteFlag;
/**
     * 创建人
     */
    private String createdBy;
/**
     * 创建时间
     */
    private Date createdDate;
/**
     * 更新人
     */
    private String updatedBy;
/**
     * 更新时间
     */
    private Date updatedDate;


    public Long getIdCmbGroupStructure() {
        return idCmbGroupStructure;
    }

    public void setIdCmbGroupStructure(Long idCmbGroupStructure) {
        this.idCmbGroupStructure = idCmbGroupStructure;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getSubNodeId() {
        return subNodeId;
    }

    public void setSubNodeId(String subNodeId) {
        this.subNodeId = subNodeId;
    }

    public String getDataState() {
        return dataState;
    }

    public void setDataState(String dataState) {
        this.dataState = dataState;
    }

    public String getDeleteFlag() {
        return deleteFlag;
    }

    public void setDeleteFlag(String deleteFlag) {
        this.deleteFlag = deleteFlag;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

}

