package com.example.cloud.dms.fnData.service.Impl;

import com.example.cloud.common.exception.BusinessException;
import com.example.cloud.dms.fnData.dto.CmbGroupRelationAddDTO;
import com.example.cloud.dms.fnData.entity.CmbGroupRelationEntity;
import com.example.cloud.dms.fnData.mapper.CmbGroupRelationMapper;
import com.example.cloud.dms.fnData.service.CmbGroupRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CmbGroupRelationServiceImpl implements CmbGroupRelationService {

    @Autowired
    private CmbGroupRelationMapper relationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCmbToGroup(CmbGroupRelationAddDTO dto) {
        // 1. 锁住真实组合主表中的 cmbno 行
        String lockedCmbno = relationMapper.lockCombinationByCmbno(dto.getCmbno());
        if (lockedCmbno == null) {
            throw new BusinessException("真实组合不存在，cmbno=" + dto.getCmbno());
        }

        // 2. 校验同一个真实组合的起止期是否交叉
        int overlapCount = relationMapper.countDateOverlap(
                dto.getCmbno(),
                dto.getStartDate(),
                dto.getEndDate()
        );

        if (overlapCount > 0) {
            throw new BusinessException("该组合在当前日期区间内已归属于其他组合群，不能重复添加");
        }

        // 3. 插入组合群-真实组合关系
        CmbGroupRelationEntity entity = new CmbGroupRelationEntity();
        entity.setNodeId(dto.getNodeId());
        entity.setCmbno(dto.getCmbno());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setDataState("1");
        entity.setSource("LOCAL_TEST");
        entity.setCreatedBy(dto.getOperator());
        entity.setCreatedDate(LocalDateTime.now());
        entity.setUpdatedBy(dto.getOperator());
        entity.setUpdatedDate(LocalDateTime.now());

        relationMapper.insertRelation(entity);
    }

    private void validate(CmbGroupRelationAddDTO dto) {
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (dto.getNodeId() == null || dto.getNodeId().isBlank()) {
            throw new BusinessException("组合群代码不能为空");
        }
        if (dto.getCmbno() == null || dto.getCmbno().isBlank()) {
            throw new BusinessException("真实组合代码不能为空");
        }
        if (dto.getStartDate() == null) {
            throw new BusinessException("生效日期不能为空");
        }
        if (dto.getEndDate() == null) {
            throw new BusinessException("失效日期不能为空");
        }
        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new BusinessException("生效日期不能晚于失效日期");
        }
    }
}
