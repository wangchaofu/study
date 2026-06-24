package com.example.cloud.dms.service;


import com.example.cloud.dms.dto.CmbGroupDto;
import com.example.cloud.dms.dto.CmbGroupCombinationDTO;
import com.example.cloud.dms.dto.CmbGroupInfoDTO;
import com.example.cloud.dms.dto.CmbGroupPageQueryDTO;
import com.example.cloud.dms.dto.CmbGroupSubGroupDTO;
import com.example.cloud.dms.dto.CmbGroupUpdateDTO;
import com.example.cloud.dms.dto.CommonDto;
import com.example.cloud.dms.dto.KVDto;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface CmbGroupService {
    /**
     * 获取组合
     * @param dto
     * @return
     */
    List<KVDto> getCmbList(CommonDto dto);

    List<CmbGroupDto> descList(CmbGroupDto cmbGroupDto);

    /**
     * 分页查询组合群主表，供前端组合群管理页使用。
     */
    PageInfo<CmbGroupInfoDTO> pageGroups(CmbGroupPageQueryDTO dto);

    /**
     * 更新组合群基础信息，只允许修改页面开放的字段。
     */
    void updateGroupBaseInfo(String nodeId, CmbGroupUpdateDTO dto);

    /**
     * 查询组合群下的子组合群关系。
     */
    List<CmbGroupSubGroupDTO> listSubGroups(String nodeId);

    /**
     * 查询组合群下的组合关系。
     */
    List<CmbGroupCombinationDTO> listCombinations(String nodeId);
}
