package com.example.cloud.dms.service;


import com.example.cloud.dms.dto.DictDTO;

import java.util.List;

public interface DictService {
    List<DictDTO> getDictByType(String dictType);

    void updateDict(DictDTO dto);

    void deleteDict(Long id);

    void addDict(DictDTO dto);
}
