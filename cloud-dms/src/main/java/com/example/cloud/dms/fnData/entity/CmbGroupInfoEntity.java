package com.example.cloud.dms.fnData.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 组合群属性信息表(CmbGroupInfo)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:30:39
 */
public class CmbGroupInfoEntity implements Serializable {
    private static final long serialVersionUID = -55020599689513121L;
/**
     * 物理主键
     */
    private Long idCmbGroupInfo;
/**
     * 组合群代码
     */
    private String nodeId;
/**
     * 组合群名称
     */
    private String nodeName;
/**
     * 组合群英文名称
     */
    private String nodeNameEn;
/**
     * 系列
     */
    private String seriesType;
/**
     * 回报类型 1：相对回报，2：绝对回报
     */
    private String returnType;
/**
     * 构成类型 1：单纯构成，2：复合构成
     */
    private String structureType;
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
/**
     * 基础组合群标志（1：基础组合群）
     */
    private String baseNodeFlag;
/**
     * 数据来源
     */
    private String source;


    public Long getIdCmbGroupInfo() {
        return idCmbGroupInfo;
    }

    public void setIdCmbGroupInfo(Long idCmbGroupInfo) {
        this.idCmbGroupInfo = idCmbGroupInfo;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public String getNodeNameEn() {
        return nodeNameEn;
    }

    public void setNodeNameEn(String nodeNameEn) {
        this.nodeNameEn = nodeNameEn;
    }

    public String getSeriesType() {
        return seriesType;
    }

    public void setSeriesType(String seriesType) {
        this.seriesType = seriesType;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }

    public String getStructureType() {
        return structureType;
    }

    public void setStructureType(String structureType) {
        this.structureType = structureType;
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

    public String getBaseNodeFlag() {
        return baseNodeFlag;
    }

    public void setBaseNodeFlag(String baseNodeFlag) {
        this.baseNodeFlag = baseNodeFlag;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

}

