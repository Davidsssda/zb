package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaItemApplyEntity;
import com.reinsurance.query.FormulaItemApplyQuery;

/**
 * 公式项申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaItemApplyMapper 
{
    /**
     * 查询公式项申请
     * 
     * @param id 公式项申请主键
     * @return 公式项申请
     */
    public FormulaItemApplyEntity selectFormulaItemApplyById(Long id);

    /**
     * 查询公式项申请列表
     * 
     * @param formulaItemApplyQuery 公式项申请
     * @return 公式项申请集合
     */
    public List<FormulaItemApplyEntity> selectFormulaItemApplyList(FormulaItemApplyQuery formulaItemApplyQuery);

    /**
     * 新增公式项申请
     * 
     * @param formulaItemApply 公式项申请
     * @return 结果
     */
    public int insertFormulaItemApply(FormulaItemApplyEntity formulaItemApply);

    /**
     * 修改公式项申请
     * 
     * @param formulaItemApply 公式项申请
     * @return 结果
     */
    public int updateFormulaItemApply(FormulaItemApplyEntity formulaItemApply);

    /**
     * 删除公式项申请
     * 
     * @param id 公式项申请主键
     * @return 结果
     */
    public int deleteFormulaItemApplyById(Long id);

    /**
     * 批量删除公式项申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaItemApplyByIds(Long[] ids);
}
