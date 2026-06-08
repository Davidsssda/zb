package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.CedeoutRateDataApplyEntity;
import com.reinsurance.query.CedeoutRateDataApplyQuery;

/**
 * 费率数据申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface CedeoutRateDataApplyMapper 
{
    /**
     * 查询费率数据申请
     * 
     * @param id 费率数据申请主键
     * @return 费率数据申请
     */
    public CedeoutRateDataApplyEntity selectCedeoutRateDataApplyById(Long id);

    /**
     * 查询费率数据申请列表
     * 
     * @param cedeoutRateDataApplyQuery 费率数据申请
     * @return 费率数据申请集合
     */
    public List<CedeoutRateDataApplyEntity> selectCedeoutRateDataApplyList(CedeoutRateDataApplyQuery cedeoutRateDataApplyQuery);

    /**
     * 新增费率数据申请
     * 
     * @param cedeoutRateDataApply 费率数据申请
     * @return 结果
     */
    public int insertCedeoutRateDataApply(CedeoutRateDataApplyEntity cedeoutRateDataApply);

    /**
     * 修改费率数据申请
     * 
     * @param cedeoutRateDataApply 费率数据申请
     * @return 结果
     */
    public int updateCedeoutRateDataApply(CedeoutRateDataApplyEntity cedeoutRateDataApply);

    /**
     * 删除费率数据申请
     * 
     * @param id 费率数据申请主键
     * @return 结果
     */
    public int deleteCedeoutRateDataApplyById(Long id);

    /**
     * 批量删除费率数据申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCedeoutRateDataApplyByIds(Long[] ids);
}
