package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.LiabilityFormulaEntity;
import com.reinsurance.query.LiabilityFormulaQuery;

/**
 * 险种公式Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
public interface LiabilityFormulaMapper 
{
    /**
     * 查询险种公式
     * 
     * @param id 险种公式主键
     * @return 险种公式
     */
    public LiabilityFormulaEntity selectLiabilityFormulaById(Long id);

    /**
     * 查询险种公式列表
     * @param ids 
     * @return 险种公式集合
     */
    public List<LiabilityFormulaEntity> selectLiabilityFormulaByIds(Long [] ids);
    
    /**
     * 查询险种公式列表
     * 
     * @param liabilityFormulaQuery 险种公式
     * @return 险种公式集合
     */
    public List<LiabilityFormulaEntity> selectLiabilityFormulaList(LiabilityFormulaQuery liabilityFormulaQuery);

    /**
     * 新增险种公式
     * 
     * @param liabilityFormula 险种公式
     * @return 结果
     */
    public int insertLiabilityFormula(LiabilityFormulaEntity liabilityFormula);

    /**
     * 修改险种公式
     * 
     * @param liabilityFormula 险种公式
     * @return 结果
     */
    public int updateLiabilityFormula(LiabilityFormulaEntity liabilityFormula);

    /**
     * 删除险种公式
     * 
     * @param id 险种公式主键
     * @return 结果
     */
    public int deleteLiabilityFormulaById(Long id);

    /**
     * 批量删除险种公式
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteLiabilityFormulaByIds(Long[] ids);
    
    /**
     * 查询险种关联的公式
     * 
     * @param liabilityFormulaQuery 险种公式
     * @return 险种公式集合
     */
    public LiabilityFormulaEntity selectLiabilityFormula(LiabilityFormulaQuery liabilityFormulaQuery);
}
