package com.example.cloud.dms.fnData.mapper;

import com.example.cloud.dms.fnData.entity.CmbGroupRelationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface CmbGroupRelationMapper {
    /**
     * 锁住真实组合主表中的 cmbno 这一行。
     * 目的：并发情况下，同一个 cmbno 的关系维护串行执行。
     */
    String lockCombinationByCmbno(@Param("cmbno") String cmbno);

    /**
     * 检查同一个真实组合，在其他组合群中的有效期是否和当前待新增区间交叉。
     */
    int countDateOverlap(
            @Param("cmbno") String cmbno,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 新增组合群和真实组合关系。
     */
    int insertRelation(CmbGroupRelationEntity entity);

    // 下面几个是单元测试辅助方法
    int deleteRelationsByCmbno(@Param("cmbno") String cmbno);

    int insertTestCombinationIgnore(
            @Param("cmbno") String cmbno,
            @Param("cmbName") String cmbName
    );

    int countRelationsByCmbno(@Param("cmbno") String cmbno);
}
