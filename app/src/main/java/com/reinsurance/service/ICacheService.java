package com.reinsurance.service;

import java.util.List;

import com.reinsurance.dto.FormulaDTO;
import com.reinsurance.dto.LiabilityFormulaDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.domain.CedeoutRateDataEntity;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.query.CedeoutRateDataQuery;
import com.reinsurance.query.FormulaQuery;
import com.reinsurance.query.LiabilityFormulaQuery;
import com.reinsurance.query.ReservesFactorQuery;

public interface ICacheService {
	
	/**
	 * 加载配置到缓存
	 */
	public void initCacheData();
	
	/**
	 * 初始化公式缓存
	 * @param formulaList
	 */
	public void initFormula(List<FormulaDTO> formulaList);
	
	/**
	 * 公式加入缓存
	 * @param formulaDTO
	 */
	public void setFormula(FormulaDTO formulaDTO);
	
	/**
	 * 获取缓存公式
	 * @param formulaCode
	 * @return
	 */
	public FormulaDTO getFormula(String formulaCode);
	
	/**
	 * 获取缓存公式
	 * @param formulaQuery
	 * @return
	 */
	public FormulaDTO getFormula(FormulaQuery formulaQuery);
	
	/**
	 * 初始化险种关联公式缓存
	 * @param liabilityFormulaList
	 */
	public void initLiabilityFormula(List<LiabilityFormulaDTO> liabilityFormulaList);
	
	/**
	 * 险种关联公式加入缓存
	 * @param liabilityFormulaDTO
	 */
	public void setLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO);
	
	/**
	 * 获取缓存险种关联的公式
	 * @param liabilityFormulaQuery
	 * @return
	 */
	public FormulaDTO getLiabilityFormula(LiabilityFormulaQuery liabilityFormulaQuery);
	
	/**
	 * 初始化准备金缓存（每次加载一个险种的）
	 * @param riskCode
	 * @param reservesFactorList
	 */
	public void initReservesFactor(String riskCode, List<ReservesFactorEntity> reservesFactorList);
	
	/**
	 * 准备金加入缓存
	 * @param reservesFactorDTO
	 */
	public void setReservesFactor(ReservesFactorDTO reservesFactorDTO);
	
	/**
	 * 获取缓存准备金
	 * @param reservesFactorQuery
	 * @return
	 */
	public ReservesFactorDTO getReservesFactor(ReservesFactorQuery reservesFactorQuery);
	
	/**
	 * 初始化费率缓存
	 * @param cedeoutRateDataList 费率类型
	 * @param cedeoutRateDataList
	 */
	public void initCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList);
	
	/**
	 * 初始化佣金率缓存
	 * @param cedeoutRateDataList 费率类型
	 * @param cedeoutRateDataList
	 */
	public void initComCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList);
	
	/**
	 * 初始化折扣率缓存
	 * @param cedeoutRateDataList 费率类型
	 * @param cedeoutRateDataList
	 */
	public void initDisCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList);
	
	/**
	 * 费率加入缓存
	 * @param cedeoutRateDataDTO
	 */
	public void setCedeoutRateData(CedeoutRateDataDTO cedeoutRateDataDTO);
	
	/**
	 * 费率加入缓存
	 * @param cedeoutRateDataDTO
	 */
	public void setComCedeoutRateData(CedeoutRateDataDTO cedeoutRateDataDTO);
	
	/**
	 * 费率加入缓存
	 * @param cedeoutRateDataDTO
	 */
	public void setDisCedeoutRateData(CedeoutRateDataDTO cedeoutRateDataDTO);
	
	/**
	 * 获取缓存费率
	 * @param cedeoutRateDataQuery
	 * @return
	 */
	public CedeoutRateDataDTO getCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery);
	
	/**
	 * 获取缓存佣金率
	 * @param cedeoutRateDataQuery
	 * @return
	 */
	public CedeoutRateDataDTO getComCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery);
	
	/**
	 * 获取缓存折扣率
	 * @param cedeoutRateDataQuery
	 * @return
	 */
	public CedeoutRateDataDTO getDisCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery);
	
	/**
	 * 清除公式缓存
	 * @param formulaCode
	 */
	public void cleanFormula(String formulaCode);
	
	/**
	 * 清除险种公式关联缓存
	 * @param ids
	 */
	public void cleanLiabilityFormula(Long [] ids);
	
}
