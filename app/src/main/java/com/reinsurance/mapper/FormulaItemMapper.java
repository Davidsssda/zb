package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaItemEntity;
import com.reinsurance.query.FormulaItemQuery;

/**
 * 公式项Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaItemMapper 
{
    /**
     * 查询公式项
     * 
     * @param id 公式项主键
     * @return 公式项
     */
    public FormulaItemEntity selectFormulaItemById(Long id);

    /**
     * 查询公式项列表
     * 
     * @param formulaItemQuery 公式项
     * @return 公式项集合
     */
    public List<FormulaItemEntity> selectFormulaItemList(FormulaItemQuery formulaItemQuery);

    /**
     * 新增公式项
     * 
     * @param formulaItem 公式项
     * @return 结果
     */
    public int insertFormulaItem(FormulaItemEntity formulaItem);

    /**
     * 修改公式项
     * 
     * @param formulaItem 公式项
     * @return 结果
     */
    public int updateFormulaItem(FormulaItemEntity formulaItem);

    /**
     * 删除公式项
     * 
     * @param id 公式项主键
     * @return 结果
     */
    public int deleteFormulaItemById(Long id);

    /**
     * 批量删除公式项
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaItemByIds(Long[] ids);
}
