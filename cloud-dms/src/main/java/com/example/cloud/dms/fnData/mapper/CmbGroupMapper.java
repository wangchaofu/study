package com.example.cloud.dms.fnData.mapper;

import com.example.cloud.dms.fnData.dto.CommonDto;
import com.example.cloud.dms.fnData.dto.KVDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CmbGroupMapper {

    List<KVDto> getCmbList(CommonDto dto);
}
