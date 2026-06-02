package com.example.cloud.dms.fnData.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 组合系列类别表(DmsCmbSeriesTypeInfo)实体类
 *
 * @author makejava
 * @since 2025-09-19 20:34:37
 */
public class DmsCmbSeriesTypeInfoEntity implements Serializable {
    private static final long serialVersionUID = -92798227027120627L;
/**
     * 主键ID
     */
    private Long id;
/**
     * 组合系列类别
     */
    private String seriesType;
/**
     * 描述
     */
    private String description;
/**
     * 来源
     */
    private String source;
/**
     * 创建人
     */
    private String createdBy;
/**
     * 更新人
     */
    private String updatedBy;
/**
     * 创建时间
     */
    private Date dateCreated;
/**
     * 更新时间
     */
    private Date dateUpdated;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeriesType() {
        return seriesType;
    }

    public void setSeriesType(String seriesType) {
        this.seriesType = seriesType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(Date dateCreated) {
        this.dateCreated = dateCreated;
    }

    public Date getDateUpdated() {
        return dateUpdated;
    }

    public void setDateUpdated(Date dateUpdated) {
        this.dateUpdated = dateUpdated;
    }

}

