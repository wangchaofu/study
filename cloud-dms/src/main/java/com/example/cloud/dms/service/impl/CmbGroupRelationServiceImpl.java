package com.example.cloud.dms.service.impl;

import com.example.cloud.common.exception.BusinessException;
import com.example.cloud.dms.dto.CmbGroupRelationAddDTO;
import com.example.cloud.dms.entity.CmbGroupRelationEntity;
import com.example.cloud.dms.mapper.CmbGroupRelationMapper;
import com.example.cloud.dms.service.CmbGroupRelationService;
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
        validate(dto);

        // 锁住组合主表中的 cmbno 行，让同一个组合的关系维护串行化，避免并发插入绕过日期交叉校验。
        String lockedCmbno = relationMapper.lockCombinationByCmbno(dto.getCmbno());
        if (lockedCmbno == null) {
            throw new BusinessException("真实组合不存在，cmbno=" + dto.getCmbno());
        }

        // 日期交叉校验不限定 node_id：只要同一个 cmbno 在任意组合群内已有交叉有效期，都不能再次添加。
        int overlapCount = relationMapper.countDateOverlap(
                dto.getCmbno(),
                dto.getStartDate(),
                dto.getEndDate()
        );

        if (overlapCount > 0) {
            throw new BusinessException("该组合在当前日期区间内已归属于其他组合群，不能重复添加");
        }

        // 写入组合群-组合关系；组合本身的名称等属性仍然只从 dms_combination_info 读取。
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

    /**
     * 组合关系必须有明确有效期，因为重复组合是否允许完全由起止日期是否交叉决定。
     */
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
