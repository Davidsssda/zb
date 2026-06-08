package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.CedeoutProgrammeLiabilityEntity;
import com.reinsurance.query.CedeoutProgrammeLiabilityQuery;

/**
 * 再保分出方案责任Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeLiabilityMapper 
{
    /**
     * 查询再保分出方案责任
     * 
     * @param id 再保分出方案责任主键
     * @return 再保分出方案责任
     */
    CedeoutProgrammeLiabilityEntity selectCedeoutProgrammeLiabilityById(Long id);

    List<CedeoutProgrammeLiabilityEntity> selectCedeoutProgrammeLiabilityListByContractCode(String contractCode);

    /**
     * 查询再保分出方案责任列表
     * 
     * @param cedeoutProgrammeLiabilityQuery 再保分出方案责任
     * @return 再保分出方案责任集合
     */
    List<CedeoutProgrammeLiabilityEntity> selectCedeoutProgrammeLiabilityList(CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery);

    /**
     * 查询再保分出方案责任列表
     *
     * @param cedeoutProgrammeLiabilityQuery 再保分出方案责任
     * @return 再保分出方案责任集合
     */
    List<CedeoutProgrammeLiabilityEntity> selectProgrammeLiabilityList(CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery);


    /**
     * 新增再保分出方案责任
     * 
     * @param cedeoutProgrammeLiability 再保分出方案责任
     * @return 结果
     */
    int insertCedeoutProgrammeLiability(CedeoutProgrammeLiabilityEntity cedeoutProgrammeLiability);

    /**
     * 修改再保分出方案责任
     * 
     * @param cedeoutProgrammeLiability 再保分出方案责任
     * @return 结果
     */
    int updateCedeoutProgrammeLiability(CedeoutProgrammeLiabilityEntity cedeoutProgrammeLiability);

    /**
     * 删除再保分出方案责任
     * 
     * @param id 再保分出方案责任主键
     * @return 结果
     */
    int deleteCedeoutProgrammeLiabilityById(Long id);
    int deleteCedeoutProgrammeLiabilityProgrammeCode(String programmeCode);
    /**
     * 批量删除再保分出方案责任
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutProgrammeLiabilityByIds(Long[] ids);
    
    /**
     * 获取所再保方案配置的险种编码
     * @param cedeoutProgrammeLiabilityQuery	
     * @return
     */
    List<String> selectProgrammeRiskCodeList(CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery);
}
