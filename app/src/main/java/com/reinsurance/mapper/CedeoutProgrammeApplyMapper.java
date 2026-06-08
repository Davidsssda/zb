package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutProgrammeApplyEntity;
import com.reinsurance.query.CedeoutProgrammeApplyQuery;

/**
 * 再保分出方申请表Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface CedeoutProgrammeApplyMapper 
{
    /**
     * 查询再保分出方申请表
     * 
     * @param id 再保分出方申请表主键
     * @return 再保分出方申请表
     */
    public CedeoutProgrammeApplyEntity selectCedeoutProgrammeApplyById(Long id);

    /**
     * 查询再保分出方申请表列表
     * 
     * @param cedeoutProgrammeApplyQuery 再保分出方申请表
     * @return 再保分出方申请表集合
     */
    public List<CedeoutProgrammeApplyEntity> selectCedeoutProgrammeApplyList(CedeoutProgrammeApplyQuery cedeoutProgrammeApplyQuery);

    /**
     * 新增再保分出方申请表
     * 
     * @param cedeoutProgrammeApply 再保分出方申请表
     * @return 结果
     */
    public int insertCedeoutProgrammeApply(CedeoutProgrammeApplyEntity cedeoutProgrammeApply);

    /**
     * 修改再保分出方申请表
     * 
     * @param cedeoutProgrammeApply 再保分出方申请表
     * @return 结果
     */
    public int updateCedeoutProgrammeApply(CedeoutProgrammeApplyEntity cedeoutProgrammeApply);

    /**
     * 删除再保分出方申请表
     * 
     * @param id 再保分出方申请表主键
     * @return 结果
     */
    public int deleteCedeoutProgrammeApplyById(Long id);

    /**
     * 批量删除再保分出方申请表
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutProgrammeApplyByIds(Long[] ids);
}
