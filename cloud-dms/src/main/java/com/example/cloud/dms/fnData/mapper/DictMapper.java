package com.example.cloud.dms.fnData.mapper;

import com.example.cloud.dms.fnData.dto.DictDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DictMapper {
    List<DictDTO> selectByDictType(String dictType);

    void updateDict(DictDTO dto);

    void insertDict(DictDTO dto);

    DictDTO selectById(Long id);

    void deleteById(Long id);
}
