package com.example.cloud.dms.fnData.dto;

import lombok.Data;

import java.util.Date;

@Data
public class CmbGroupDto {

    //
    private String idCmbGroupRelation;

    private String nodeId;

    private String nodeName;

    private String node;

    private String nodeNameEn;

    private Date startDate;

    private Date endDate;

    private String dataState;

    private String structureType;

    private String exclusionFla;

    private String exclusionDesc;

    private String ExpiredFlag;

    private String createdBy;

    private Date createdDate;

    private String updatedBy;

    private Date updatedDate;

}
