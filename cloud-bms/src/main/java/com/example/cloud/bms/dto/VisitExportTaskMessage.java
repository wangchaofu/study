package com.example.cloud.bms.dto;

import lombok.Data;

/**
 * 回访清单导出任务 MQ 消息。
 */
@Data
public class VisitExportTaskMessage {
    /** 任务 ID。 */
    private String taskId;

    /** 导出类型。 */
    private String exportType;

    /** 查询条件 JSON。 */
    private String queryParamJson;

    /** 用户 ID，演示阶段固定 system。 */
    private String userId;

    /** 用户名，演示阶段固定 demoUser。 */
    private String userName;
}
