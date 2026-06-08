package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutProgrammeLiabilityApplyEntity;
import com.reinsurance.query.CedeoutProgrammeLiabilityApplyQuery;

/**
 * 再保分出方案责任申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeLiabilityApplyMapper 
{
    /**
     * 查询再保分出方案责任申请
     * 
     * @param id 再保分出方案责任申请主键
     * @return 再保分出方案责任申请
     */
    public CedeoutProgrammeLiabilityApplyEntity selectCedeoutProgrammeLiabilityApplyById(Long id);

    /**
     * 查询再保分出方案责任申请列表
     * 
     * @param cedeoutProgrammeLiabilityApplyQuery 再保分出方案责任申请
     * @return 再保分出方案责任申请集合
     */
    public List<CedeoutProgrammeLiabilityApplyEntity> selectCedeoutProgrammeLiabilityApplyList(CedeoutProgrammeLiabilityApplyQuery cedeoutProgrammeLiabilityApplyQuery);

    /**
     * 新增再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityApply 再保分出方案责任申请
     * @return 结果
     */
    public int insertCedeoutProgrammeLiabilityApply(CedeoutProgrammeLiabilityApplyEntity cedeoutProgrammeLiabilityApply);

    /**
     * 修改再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityApply 再保分出方案责任申请
     * @return 结果
     */
    public int updateCedeoutProgrammeLiabilityApply(CedeoutProgrammeLiabilityApplyEntity cedeoutProgrammeLiabilityApply);

    /**
     * 删除再保分出方案责任申请
     * 
     * @param id 再保分出方案责任申请主键
     * @return 结果
     */
    public int deleteCedeoutProgrammeLiabilityApplyById(Long id);

    /**
     * 批量删除再保分出方案责任申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutProgrammeLiabilityApplyByIds(Long[] ids);
}
