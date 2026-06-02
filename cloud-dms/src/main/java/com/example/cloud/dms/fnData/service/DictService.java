package com.example.cloud.dms.fnData.service;

import com.example.cloud.dms.fnData.dto.DictDTO;

import java.util.List;

public interface DictService {
    List<DictDTO> getDictByType(String dictType);

    void updateDict(DictDTO dto);

    void deleteDict(Long id);

    void addDict(DictDTO dto);
}
