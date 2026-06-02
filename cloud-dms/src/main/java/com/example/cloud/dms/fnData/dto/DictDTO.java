package com.example.cloud.dms.fnData.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictDTO {
    // 字典类型
    private String dictType;
    // 字典编码
    private String dictCode;
    // 字典名称
    private String dictName;
}
