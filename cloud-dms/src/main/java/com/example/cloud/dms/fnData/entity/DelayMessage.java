package com.example.cloud.dms.fnData.entity;

import lombok.Data;

@Data
public class DelayMessage {
    private String id; // 消息唯一ID
    private String topic; // 消息主题 比如：dict.refresh
    private String body; // 消息内容
    private Long executeTime; //什么时候执行
}
