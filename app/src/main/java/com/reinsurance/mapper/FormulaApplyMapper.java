package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaApplyEntity;
import com.reinsurance.query.FormulaApplyQuery;

/**
 * 计算公式申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaApplyMapper 
{
    /**
     * 查询计算公式申请
     * 
     * @param id 计算公式申请主键
     * @return 计算公式申请
     */
    public FormulaApplyEntity selectFormulaApplyById(Long id);

    /**
     * 查询计算公式申请列表
     * 
     * @param formulaApplyQuery 计算公式申请
     * @return 计算公式申请集合
     */
    public List<FormulaApplyEntity> selectFormulaApplyList(FormulaApplyQuery formulaApplyQuery);

    /**
     * 新增计算公式申请
     * 
     * @param formulaApply 计算公式申请
     * @return 结果
     */
    public int insertFormulaApply(FormulaApplyEntity formulaApply);

    /**
     * 修改计算公式申请
     * 
     * @param formulaApply 计算公式申请
     * @return 结果
     */
    public int updateFormulaApply(FormulaApplyEntity formulaApply);

    /**
     * 删除计算公式申请
     * 
     * @param id 计算公式申请主键
     * @return 结果
     */
    public int deleteFormulaApplyById(Long id);

    /**
     * 批量删除计算公式申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaApplyByIds(Long[] ids);
}
