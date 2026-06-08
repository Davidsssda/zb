package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.FormulaEntity;
import com.reinsurance.query.FormulaQuery;

/**
 * 计算公式Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface FormulaMapper 
{
    /**
     * 查询计算公式
     * 
     * @param id 计算公式主键
     * @return 计算公式
     */
    public FormulaEntity selectFormulaById(Long id);
    
    /**
     * 查询计算公式列表
     * 
     * @param ids 公式Id
     * @return 计算公式集合
     */
    public List<FormulaEntity> selectFormulaByIds(Long [] ids);
    
    /**
     * 查询计算公式列表
     * 
     * @param formulaQuery 计算公式
     * @return 计算公式集合
     */
    public List<FormulaEntity> selectFormulaList(FormulaQuery formulaQuery);

    /**
     * 新增计算公式
     * 
     * @param formula 计算公式
     * @return 结果
     */
    public int insertFormula(FormulaEntity formula);

    /**
     * 修改计算公式
     * 
     * @param formula 计算公式
     * @return 结果
     */
    public int updateFormula(FormulaEntity formula);

    /**
     * 删除计算公式
     * 
     * @param id 计算公式主键
     * @return 结果
     */
    public int deleteFormulaById(Long id);

    /**
     * 批量删除计算公式
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFormulaByIds(Long[] ids);
    
    /**
     * 查询险种责任关联的唯一公式
     * @param formulaCode
     * @return
     */
    public FormulaEntity selectFormulaByFormulaCode(String formulaCode);
}
