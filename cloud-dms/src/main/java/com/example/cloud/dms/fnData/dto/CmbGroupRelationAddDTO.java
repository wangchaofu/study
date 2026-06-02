package com.example.cloud.dms.fnData.dto;

import java.time.LocalDate;

public class CmbGroupRelationAddDTO {

    /**
     * 组合群代码，例如 G001
     */
    private String nodeId;

    /**
     * 真实组合代码，例如 CMB001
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
     * 操作人
     */
    private String operator;

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getCmbno() {
        return cmbno;
    }

    public void setCmbno(String cmbno) {
        this.cmbno = cmbno;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}