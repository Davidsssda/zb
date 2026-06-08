package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutProgrammeRateApplyEntity;
import com.reinsurance.query.CedeoutProgrammeRateApplyQuery;

/**
 * 再保分出方案费率申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeRateApplyMapper 
{
    /**
     * 查询再保分出方案费率申请
     * 
     * @param id 再保分出方案费率申请主键
     * @return 再保分出方案费率申请
     */
    public CedeoutProgrammeRateApplyEntity selectCedeoutProgrammeRateApplyById(Long id);

    /**
     * 查询再保分出方案费率申请列表
     * 
     * @param cedeoutProgrammeRateApplyQuery 再保分出方案费率申请
     * @return 再保分出方案费率申请集合
     */
    public List<CedeoutProgrammeRateApplyEntity> selectCedeoutProgrammeRateApplyList(CedeoutProgrammeRateApplyQuery cedeoutProgrammeRateApplyQuery);

    /**
     * 新增再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateApply 再保分出方案费率申请
     * @return 结果
     */
    public int insertCedeoutProgrammeRateApply(CedeoutProgrammeRateApplyEntity cedeoutProgrammeRateApply);

    /**
     * 修改再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateApply 再保分出方案费率申请
     * @return 结果
     */
    public int updateCedeoutProgrammeRateApply(CedeoutProgrammeRateApplyEntity cedeoutProgrammeRateApply);

    /**
     * 删除再保分出方案费率申请
     * 
     * @param id 再保分出方案费率申请主键
     * @return 结果
     */
    public int deleteCedeoutProgrammeRateApplyById(Long id);

    /**
     * 批量删除再保分出方案费率申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutProgrammeRateApplyByIds(Long[] ids);
}
