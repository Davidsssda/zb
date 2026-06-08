package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.CedeoutProgrammeEntity;
import com.reinsurance.query.CedeoutProgrammeQuery;

/**
 * 再保分出方案Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeMapper {
    /**
     * 查询再保分出方案
     * 
     * @param id 再保分出方案主键
     * @return 再保分出方案
     */
    CedeoutProgrammeEntity selectCedeoutProgrammeById(Long id);
    /**
     * 查询再保分出方案
     *
     * @param programmeCode 再保分出方案主键
     * @return 再保分出方案
     */
    CedeoutProgrammeEntity selectCedeoutProgrammeByCode(String programmeCode);
    /**
     * 查询再保分出方案列表
     * 
     * @param cedeoutProgrammeQuery 再保分出方案
     * @return 再保分出方案集合
     */
    public List<CedeoutProgrammeEntity> selectCedeoutProgrammeList(CedeoutProgrammeQuery cedeoutProgrammeQuery);

    /**
     * 新增再保分出方案
     * 
     * @param cedeoutProgramme 再保分出方案
     * @return 结果
     */
    public int insertCedeoutProgramme(CedeoutProgrammeEntity cedeoutProgramme);

    /**
     * 修改再保分出方案
     * 
     * @param cedeoutProgramme 再保分出方案
     * @return 结果
     */
    public int updateCedeoutProgramme(CedeoutProgrammeEntity cedeoutProgramme);

    /**
     * 删除再保分出方案
     * 
     * @param id 再保分出方案主键
     * @return 结果
     */
    int updateCedeoutProgrammeById(Long id);

    int deleteCedeoutProgrammeById(Long id);
    /**
     * 批量删除再保分出方案
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutProgrammeByIds(Long[] ids);
    
    /**
     * 批量修改回溯方案为常规方案
     * @param backTrackStatus
     * @param ids
     * @return
     */
    public int updateProgrammeBackTrackStatusByIds(@Param("backTrackStatus") Integer backTrackStatus, @Param("ids") List<Long> ids);
}
