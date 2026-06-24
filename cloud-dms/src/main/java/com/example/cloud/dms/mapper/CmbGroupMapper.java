package com.example.cloud.dms.mapper;

import com.example.cloud.dms.dto.CommonDto;
import com.example.cloud.dms.dto.CmbGroupCombinationDTO;
import com.example.cloud.dms.dto.CmbGroupInfoDTO;
import com.example.cloud.dms.dto.CmbGroupPageQueryDTO;
import com.example.cloud.dms.dto.CmbGroupSubGroupDTO;
import com.example.cloud.dms.dto.CmbGroupUpdateDTO;
import com.example.cloud.dms.dto.KVDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CmbGroupMapper {

    List<KVDto> getCmbList(CommonDto dto);

    /**
     * 管理页分页查询组合群主表。
     */
    List<CmbGroupInfoDTO> pageGroups(CmbGroupPageQueryDTO dto);

    /**
     * 查询单个有效组合群，用于更新前校验和弹窗回显兜底。
     */
    CmbGroupInfoDTO selectGroupByNodeId(@Param("nodeId") String nodeId);

    /**
     * 只更新允许维护的基础字段，nodeId 不参与修改。
     */
    int updateGroupBaseInfo(CmbGroupUpdateDTO dto);

    /**
     * 查询某个组合群下的有效子组合群关系。
     */
    List<CmbGroupSubGroupDTO> listSubGroups(@Param("nodeId") String nodeId);

    /**
     * 查询某个组合群下的有效组合关系。
     */
    List<CmbGroupCombinationDTO> listCombinations(@Param("nodeId") String nodeId);
}
