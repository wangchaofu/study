package com.example.cloud.dms.fnData.service;

import com.example.cloud.dms.fnData.dto.CmbGroupDto;
import com.example.cloud.dms.fnData.dto.CommonDto;
import com.example.cloud.dms.fnData.dto.KVDto;

import java.util.List;

public interface CmbGroupService {
    /**
     * 获取组合
     * @param dto
     * @return
     */
    List<KVDto> getCmbList(CommonDto dto);

    List<CmbGroupDto> descList(CmbGroupDto cmbGroupDto);
}
