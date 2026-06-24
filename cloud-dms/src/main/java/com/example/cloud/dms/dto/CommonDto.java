package com.example.cloud.dms.dto;

import lombok.Data;

@Data
public class CommonDto {
    /**
     * 匹配字符串
     */
    private String pattern;

    private String flag;

    private int pageSize;

    private int pageNum;

}
