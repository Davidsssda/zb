package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.CedeoutLiabilityApplyEntity;
import com.reinsurance.query.CedeoutLiabilityApplyQuery;

/**
 * 分保责任申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface CedeoutLiabilityApplyMapper 
{
    /**
     * 查询分保责任申请
     * 
     * @param id 分保责任申请主键
     * @return 分保责任申请
     */
    public CedeoutLiabilityApplyEntity selectCedeoutLiabilityApplyById(Long id);

    /**
     * 查询分保责任申请列表
     * 
     * @param cedeoutLiabilityApplyQuery 分保责任申请
     * @return 分保责任申请集合
     */
    public List<CedeoutLiabilityApplyEntity> selectCedeoutLiabilityApplyList(CedeoutLiabilityApplyQuery cedeoutLiabilityApplyQuery);

    /**
     * 新增分保责任申请
     * 
     * @param cedeoutLiabilityApply 分保责任申请
     * @return 结果
     */
    public int insertCedeoutLiabilityApply(CedeoutLiabilityApplyEntity cedeoutLiabilityApply);

    /**
     * 修改分保责任申请
     * 
     * @param cedeoutLiabilityApply 分保责任申请
     * @return 结果
     */
    public int updateCedeoutLiabilityApply(CedeoutLiabilityApplyEntity cedeoutLiabilityApply);

    /**
     * 删除分保责任申请
     * 
     * @param id 分保责任申请主键
     * @return 结果
     */
    public int deleteCedeoutLiabilityApplyById(Long id);

    /**
     * 批量删除分保责任申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutLiabilityApplyByIds(Long[] ids);
}
