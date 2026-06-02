package com.example.cloud.dms.fnData.service.Impl;

import com.example.cloud.dms.fnData.service.CmbGroupService;
import com.example.cloud.dms.fnData.dto.CmbGroupDto;
import com.example.cloud.dms.fnData.dto.CommonDto;
import com.example.cloud.dms.fnData.dto.KVDto;
import com.example.cloud.dms.fnData.mapper.CmbGroupMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CmbGroupServiceImpl implements CmbGroupService {

    @Autowired
    private CmbGroupMapper cmbGroupDao;
    @Override
    public List<KVDto> getCmbList(CommonDto dto) {
        return cmbGroupDao.getCmbList(dto);
    }

    @Override
    public List<CmbGroupDto> descList(CmbGroupDto cmbGroupDto) {
        return List.of();
    }
}
