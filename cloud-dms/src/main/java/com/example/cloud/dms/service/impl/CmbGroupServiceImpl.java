package com.example.cloud.dms.service.impl;

import com.example.cloud.common.exception.BusinessException;
import com.example.cloud.dms.dto.CmbGroupDto;
import com.example.cloud.dms.dto.CmbGroupCombinationDTO;
import com.example.cloud.dms.dto.CmbGroupInfoDTO;
import com.example.cloud.dms.dto.CmbGroupPageQueryDTO;
import com.example.cloud.dms.dto.CmbGroupSubGroupDTO;
import com.example.cloud.dms.dto.CmbGroupUpdateDTO;
import com.example.cloud.dms.dto.CommonDto;
import com.example.cloud.dms.dto.KVDto;
import com.example.cloud.dms.mapper.CmbGroupMapper;
import com.example.cloud.dms.service.CmbGroupService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CmbGroupServiceImpl implements CmbGroupService {

    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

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

    @Override
    public PageInfo<CmbGroupInfoDTO> pageGroups(CmbGroupPageQueryDTO dto) {
        if (dto == null) {
            dto = new CmbGroupPageQueryDTO();
        }
        int pageNum = dto.getPageNum() > 0 ? dto.getPageNum() : DEFAULT_PAGE_NUM;
        int pageSize = dto.getPageSize() > 0 ? dto.getPageSize() : DEFAULT_PAGE_SIZE;

        // PageHelper 必须紧贴 mapper 查询调用，确保只对本次主表查询生效。
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<>(cmbGroupDao.pageGroups(dto));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroupBaseInfo(String nodeId, CmbGroupUpdateDTO dto) {
        validateUpdate(nodeId, dto);

        dto.setNodeId(nodeId);
        if (dto.getOperator() == null || dto.getOperator().isBlank()) {
            dto.setOperator("LOCAL_TEST");
        }

        CmbGroupInfoDTO old = cmbGroupDao.selectGroupByNodeId(nodeId);
        if (old == null) {
            throw new BusinessException("组合群不存在，nodeId=" + nodeId);
        }

        int updated = cmbGroupDao.updateGroupBaseInfo(dto);
        if (updated == 0) {
            throw new BusinessException("组合群更新失败，nodeId=" + nodeId);
        }
    }

    @Override
    public List<CmbGroupSubGroupDTO> listSubGroups(String nodeId) {
        validateNodeId(nodeId);
        return cmbGroupDao.listSubGroups(nodeId);
    }

    @Override
    public List<CmbGroupCombinationDTO> listCombinations(String nodeId) {
        validateNodeId(nodeId);
        return cmbGroupDao.listCombinations(nodeId);
    }

    private void validateUpdate(String nodeId, CmbGroupUpdateDTO dto) {
        validateNodeId(nodeId);
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (dto.getNodeName() == null || dto.getNodeName().isBlank()) {
            throw new BusinessException("组合群名称不能为空");
        }
    }

    private void validateNodeId(String nodeId) {
        if (nodeId == null || nodeId.isBlank()) {
            throw new BusinessException("组合群代码不能为空");
        }
    }
}
