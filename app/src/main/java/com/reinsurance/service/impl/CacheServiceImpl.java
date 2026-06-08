package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.reinsurance.dto.FormulaDTO;
import com.reinsurance.dto.LiabilityFormulaDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import com.reinsurance.enums.CedeoutEnums;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.service.ISysDictTypeService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.CedeoutRateDataEntity;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.query.CedeoutRateDataQuery;
import com.reinsurance.query.FormulaQuery;
import com.reinsurance.query.LiabilityFormulaQuery;
import com.reinsurance.query.ReservesFactorQuery;
import com.reinsurance.service.ICacheService;
import com.reinsurance.service.ICedeoutRateInfoService;
import com.reinsurance.service.IFormulaService;
import com.reinsurance.service.IReservesFactorService;
import com.reinsurance.utils.ReinsuJsonUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CacheServiceImpl implements ICacheService {
	
	@Autowired
	private IFormulaService formulaService;
	
	@Autowired
	private ISysDictTypeService sysDictTypeService;

	@Autowired
	private IReservesFactorService reservesFactorService;
	
	@Autowired
	private ICedeoutRateInfoService cedeoutRateInfoService;
	
	@Override
	public void initCacheData() {
		List<SysDictData> reservesPlanCodeList = sysDictTypeService.selectDictDataByType(RsConstant.reservesPlanCode);
		if(CollUtil.isNotEmpty(reservesPlanCodeList)) {
			reservesPlanCodeHash = reservesPlanCodeList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
		}
		List<SysDictData> reservesRiskTypeList = sysDictTypeService.selectDictDataByType(RsConstant.reservesRiskType);
		if(CollUtil.isNotEmpty(reservesRiskTypeList)) {
			reservesRiskTypeHash = reservesRiskTypeList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
		}
		FormulaQuery formulaQuery = new FormulaQuery();
		formulaQuery.setStatus(CedeoutEnums.状态_有效.getValue());
		List<FormulaDTO> formulaList = formulaService.selectFormulaList(formulaQuery);
		if(CollUtil.isNotEmpty(formulaList)) {
			this.initFormula(formulaList);
		}
		log.info("初始化配置到缓存执行中, 初始化公式完成");
		
		LiabilityFormulaQuery liabilityFormulaQuery = new LiabilityFormulaQuery();
		liabilityFormulaQuery.setStatus(CedeoutEnums.状态_有效.getValue());
		List<LiabilityFormulaDTO> liabilityFormulaList = formulaService.selectLiabilityFormulaList(liabilityFormulaQuery);
		if(CollUtil.isNotEmpty(liabilityFormulaList)) {
			this.initLiabilityFormula(liabilityFormulaList);
		}
		log.info("初始化配置到缓存执行中, 初始化险种关联风险保额公式完成");
		
		List<SysDictData> reservesRiskCodeList = sysDictTypeService.selectDictDataByType(RsConstant.mustHaveReservesRiskCode);
		if(CollUtil.isNotEmpty(reservesRiskCodeList)) {
			for(SysDictData dictData : reservesRiskCodeList) {
				ReservesFactorQuery reservesFactorQuery = new ReservesFactorQuery();
				reservesFactorQuery.setRiskCode(dictData.getDictValue());
				reservesFactorQuery.setStatus(CedeoutEnums.状态_有效.getValue());
				int totalRows = reservesFactorService.selectReservesFactorCount(reservesFactorQuery);
				if(totalRows > 0) {
					int pageSize = 10000;
					int totalPage = (totalRows+pageSize-1)/pageSize;
					reservesFactorQuery.getParams().put("pageSize", pageSize);
					for(int pageNo=1; pageNo<=totalPage; pageNo++) {
						int startRows = (pageNo - 1) * pageSize;
						reservesFactorQuery.getParams().put("startRows", startRows);
						List<ReservesFactorEntity> reservesFactorList = reservesFactorService.selectReservesFactorValueList(reservesFactorQuery);
						if(CollUtil.isNotEmpty(reservesFactorList)) {
							this.initReservesFactor(reservesFactorQuery.getRiskCode(), reservesFactorList);
						}
					}
				}
				log.info("初始化配置到缓存执行中, riskCode:{}初始化准备金完成, totalRows:{}", dictData.getDictValue(), totalRows);
			}
		}
		log.info("初始化配置到缓存执行中, 初始化准备金完成");
		
		CedeoutRateDataQuery cedeoutRateDataQuery = new CedeoutRateDataQuery();
		cedeoutRateDataQuery.setRateType(CedeoutEnums.费率维护_费率.getValue());
		List<CedeoutRateDataEntity> cedeoutRateDataList = cedeoutRateInfoService.selectCedeoutRateDataValueList(cedeoutRateDataQuery);
		if(CollUtil.isNotEmpty(cedeoutRateDataList)) {
			this.initCedeoutRateData(cedeoutRateDataList);
		}
		log.info("初始化配置到缓存执行中, 初始化费率完成");
		
		cedeoutRateDataQuery = new CedeoutRateDataQuery();
		cedeoutRateDataQuery.setRateType(CedeoutEnums.费率维护_佣金率.getValue());
		cedeoutRateDataList = cedeoutRateInfoService.selectCedeoutRateDataValueList(cedeoutRateDataQuery);
		if(CollUtil.isNotEmpty(cedeoutRateDataList)) {
			this.initComCedeoutRateData(cedeoutRateDataList);
		}
		log.info("初始化配置到缓存执行中, 初始化佣金率完成");
		
		cedeoutRateDataQuery = new CedeoutRateDataQuery();
		cedeoutRateDataQuery.setRateType(CedeoutEnums.费率维护_折扣率.getValue());
		cedeoutRateDataList = cedeoutRateInfoService.selectCedeoutRateDataValueList(cedeoutRateDataQuery);
		if(CollUtil.isNotEmpty(cedeoutRateDataList)) {
			this.initDisCedeoutRateData(cedeoutRateDataList);
		}
		log.info("初始化配置到缓存执行中, 初始化折扣率完成");
	}

	@Override
	public void initFormula(List<FormulaDTO> formulaList) {
		Map<String, FormulaDTO> formulaHash = formulaList.stream().collect(Collectors.toMap(FormulaDTO::getFormulaCode, formula->formula));
		formulaDataCacheHash.putAll(formulaHash);
	}

	@Override
	public void setFormula(FormulaDTO formulaDTO) {
		if(formulaDTO == null) {
			return;
		}
		formulaDataCacheHash.put(formulaDTO.getFormulaCode(), formulaDTO);
	}

	@Override
	public FormulaDTO getFormula(String formulaCode) {
		try {
			if(StringUtils.isBlank(formulaCode)) {
				return null;
			}
			if(formulaDataCacheHash.containsKey(formulaCode)) {
				return (FormulaDTO)BeanUtils.cloneBean(formulaDataCacheHash.get(formulaCode));
			}
		}catch(Exception e) {
			log.error("从缓存中获取公式出错, query:{}", formulaCode, e);
		}
		return null;
	}

	@Override
	public FormulaDTO getFormula(FormulaQuery formulaQuery) {
		try {
			if (formulaQuery == null) {
				return null;
			}
			for (String key : formulaDataCacheHash.keySet()) {
				FormulaDTO formulaDTO = formulaDataCacheHash.get(key);
				if (formulaQuery.getFormulaType().equals(formulaQuery.getFormulaType())
						&& formulaQuery.getFormulaBigType() == formulaDTO.getFormulaBigType()
						&& formulaQuery.getPayIntv().equals(formulaDTO.getPayIntv())
						&& formulaQuery.getCedeoutWay() == formulaDTO.getCedeoutWay()
						&& formulaQuery.getCedeoutMode() == formulaDTO.getCedeoutMode()
						&& formulaQuery.getReinsuranceProject() == formulaDTO.getReinsuranceProject()
						&& formulaQuery.getStatus() == formulaDTO.getStatus()) {
					return (FormulaDTO)BeanUtils.cloneBean(formulaDTO);
				}
			}
		}catch(Exception e) {
			log.error("从缓存中获取公式出错, query:{}", ReinsuJsonUtil.toJsonString(formulaQuery), e);
		}
		return null;
	}

	@Override
	public void initLiabilityFormula(List<LiabilityFormulaDTO> liabilityFormulaList) {
		liabilityFormulaHash.putAll(liabilityFormulaList.stream().collect(Collectors.toMap(liabilityFormula->liabilityFormula.getId(), liabilityFormula->liabilityFormula)));
	}
	
	@Override
	public void setLiabilityFormula(LiabilityFormulaDTO liabilityFormulaDTO) {
		if(liabilityFormulaDTO == null) {
			return;
		}
		liabilityFormulaHash.put(liabilityFormulaDTO.getId(), liabilityFormulaDTO);
	}

	@Override
	public FormulaDTO getLiabilityFormula(LiabilityFormulaQuery liabilityFormulaQuery) {
		try {
			if(liabilityFormulaQuery == null) {
				return null;
			}
			String formulaCode = "";
			for(Long id : liabilityFormulaHash.keySet()) {
				LiabilityFormulaDTO liabilityFormulaDTO = liabilityFormulaHash.get(id);
				if(liabilityFormulaQuery.getStatus() == liabilityFormulaDTO.getStatus() &&
						liabilityFormulaQuery.getFormulaType().equals(liabilityFormulaDTO.getFormulaType()) &&
						liabilityFormulaQuery.getRiskCode().equals(liabilityFormulaDTO.getRiskCode()) && 
						liabilityFormulaQuery.getLiabilityCode().equals(liabilityFormulaDTO.getLiabilityCode()) && 
						liabilityFormulaQuery.getInsuredBusiOccurredAge() >= liabilityFormulaDTO.getMinAge() && 
						liabilityFormulaQuery.getInsuredBusiOccurredAge() <= liabilityFormulaDTO.getMaxAge() &&
						liabilityFormulaQuery.getPolicyYear() >= liabilityFormulaDTO.getMinPolicyYear() && 
						liabilityFormulaQuery.getPolicyYear() <= liabilityFormulaDTO.getMaxPolicyYear() && 
						liabilityFormulaQuery.getPayendExpire() == liabilityFormulaDTO.getPayendExpire() &&
						StringUtils.trimToEmpty(liabilityFormulaQuery.getSupportPlan()).equals(StringUtils.trimToEmpty(liabilityFormulaDTO.getSupportPlan()))) {
					formulaCode = liabilityFormulaDTO.getFormulaCode();
					break;
				}
			}

			if(StringUtils.isBlank(formulaCode)) {
				for(Long id : liabilityFormulaHash.keySet()) {
					LiabilityFormulaDTO liabilityFormulaDTO = liabilityFormulaHash.get(id);
					if(liabilityFormulaQuery.getStatus() == liabilityFormulaDTO.getStatus() &&
							liabilityFormulaQuery.getFormulaType().equals(liabilityFormulaDTO.getFormulaType()) &&
							liabilityFormulaQuery.getRiskCode().equals(liabilityFormulaDTO.getRiskCode()) &&
							liabilityFormulaQuery.getLiabilityCode().equals(liabilityFormulaDTO.getLiabilityCode()) &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() >= liabilityFormulaDTO.getMinAge() &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() <= liabilityFormulaDTO.getMaxAge() &&
							liabilityFormulaQuery.getPolicyYear() >= liabilityFormulaDTO.getMinPolicyYear() &&
							liabilityFormulaQuery.getPolicyYear() <= liabilityFormulaDTO.getMaxPolicyYear() &&
							liabilityFormulaQuery.getPayendExpire() == liabilityFormulaDTO.getPayendExpire()) {
						formulaCode = liabilityFormulaDTO.getFormulaCode();
						break;
					}
				}
			}

			if(StringUtils.isBlank(formulaCode)) {
				for(Long id : liabilityFormulaHash.keySet()) {
					LiabilityFormulaDTO liabilityFormulaDTO = liabilityFormulaHash.get(id);
					if(liabilityFormulaQuery.getStatus() == liabilityFormulaDTO.getStatus() &&
							liabilityFormulaQuery.getFormulaType().equals(liabilityFormulaDTO.getFormulaType()) &&
							liabilityFormulaQuery.getRiskCode().equals(liabilityFormulaDTO.getRiskCode()) &&
							liabilityFormulaQuery.getLiabilityCode().equals(liabilityFormulaDTO.getLiabilityCode()) &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() >= liabilityFormulaDTO.getMinAge() &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() <= liabilityFormulaDTO.getMaxAge() &&
							liabilityFormulaQuery.getPolicyYear() >= liabilityFormulaDTO.getMinPolicyYear() &&
							liabilityFormulaQuery.getPolicyYear() <= liabilityFormulaDTO.getMaxPolicyYear() &&
							StringUtils.trimToEmpty(liabilityFormulaQuery.getSupportPlan()).equals(StringUtils.trimToEmpty(liabilityFormulaDTO.getSupportPlan()))) {
						formulaCode = liabilityFormulaDTO.getFormulaCode();
						break;
					}
				}
			}

			if(StringUtils.isBlank(formulaCode)) {
				for(Long id : liabilityFormulaHash.keySet()) {
					LiabilityFormulaDTO liabilityFormulaDTO = liabilityFormulaHash.get(id);
					if(liabilityFormulaQuery.getStatus() == liabilityFormulaDTO.getStatus() &&
							liabilityFormulaQuery.getFormulaType().equals(liabilityFormulaDTO.getFormulaType()) &&
							liabilityFormulaQuery.getRiskCode().equals(liabilityFormulaDTO.getRiskCode()) &&
							liabilityFormulaQuery.getLiabilityCode().equals(liabilityFormulaDTO.getLiabilityCode()) &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() >= liabilityFormulaDTO.getMinAge() &&
							liabilityFormulaQuery.getInsuredBusiOccurredAge() <= liabilityFormulaDTO.getMaxAge() &&
							liabilityFormulaQuery.getPolicyYear() >= liabilityFormulaDTO.getMinPolicyYear() &&
							liabilityFormulaQuery.getPolicyYear() <= liabilityFormulaDTO.getMaxPolicyYear()) {
						formulaCode = liabilityFormulaDTO.getFormulaCode();
						break;
					}
				}
			}

			if(StringUtils.isNotBlank(formulaCode)) {
				if(formulaDataCacheHash.containsKey(formulaCode)) {
					return (FormulaDTO)BeanUtils.cloneBean(formulaDataCacheHash.get(formulaCode));
				}
			}
		}catch(Exception e) {
			log.error("从缓存中获取险种关联公式出错, query:{}", ReinsuJsonUtil.toJsonString(liabilityFormulaQuery), e);
		}
		return null;
	}
	
	
	@Override
	public void initReservesFactor(String riskCode, List<ReservesFactorEntity> reservesFactorList) {
		for(ReservesFactorEntity reservesFactor : reservesFactorList) {
			String reservesKey = "";
			if(reservesPlanCodeHash.containsKey(riskCode)) {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
							reservesFactor.getRiskCode(), 
							String.valueOf(reservesFactor.getInsuredSex()),
							String.valueOf(reservesFactor.getInsuredAge()), 
							String.valueOf(reservesFactor.getInsuYear()),
							reservesFactor.getInsuYearFlag(), 
							String.valueOf(reservesFactor.getPayendYear()), 
							reservesFactor.getPayendYearFlag(),
							String.valueOf(reservesFactor.getPolicyYear()),
							reservesFactor.getPlanCode());
			}else if(reservesRiskTypeHash.containsKey(riskCode)) {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
						reservesFactor.getRiskCode(), 
						String.valueOf(reservesFactor.getInsuredSex()),
						String.valueOf(reservesFactor.getInsuredAge()), 
						String.valueOf(reservesFactor.getInsuYear()),
						reservesFactor.getInsuYearFlag(), 
						String.valueOf(reservesFactor.getPayendYear()), 
						reservesFactor.getPayendYearFlag(),
						String.valueOf(reservesFactor.getPolicyYear()),
						reservesFactor.getRiskType());
			}else {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
							reservesFactor.getRiskCode(), 
							String.valueOf(reservesFactor.getInsuredSex()),
							String.valueOf(reservesFactor.getInsuredAge()), 
							String.valueOf(reservesFactor.getInsuYear()),
							reservesFactor.getInsuYearFlag(), 
							String.valueOf(reservesFactor.getPayendYear()), 
							reservesFactor.getPayendYearFlag(),
							String.valueOf(reservesFactor.getPolicyYear()));
			}
			reservesDataCacheHash.put(reservesKey, Arrays.asList(reservesFactor.getId(), reservesFactor.getAmount(), reservesFactor.getInitReserve()));
		}
	}

	@Override
	public void setReservesFactor(ReservesFactorDTO reservesFactor) {
		if(reservesFactor == null) {
			return;
		}
		String reservesKey = "";
		if(reservesPlanCodeHash.containsKey(reservesFactor.getRiskCode())) {
			reservesKey = StringUtils.joinWith(RsConstant.splicing, 
						reservesFactor.getRiskCode(), 
						String.valueOf(reservesFactor.getInsuredSex()),
						String.valueOf(reservesFactor.getInsuredAge()), 
						String.valueOf(reservesFactor.getInsuYear()),
						reservesFactor.getInsuYearFlag(), 
						String.valueOf(reservesFactor.getPayendYear()), 
						reservesFactor.getPayendYearFlag(),
						String.valueOf(reservesFactor.getPolicyYear()),
						reservesFactor.getPlanCode());
		}else if(reservesRiskTypeHash.containsKey(reservesFactor.getRiskCode())) {
			reservesKey = StringUtils.joinWith(RsConstant.splicing, 
					reservesFactor.getRiskCode(), 
					String.valueOf(reservesFactor.getInsuredSex()),
					String.valueOf(reservesFactor.getInsuredAge()), 
					String.valueOf(reservesFactor.getInsuYear()),
					reservesFactor.getInsuYearFlag(), 
					String.valueOf(reservesFactor.getPayendYear()), 
					reservesFactor.getPayendYearFlag(),
					String.valueOf(reservesFactor.getPolicyYear()),
					reservesFactor.getRiskType());
		}else {
			reservesKey = StringUtils.joinWith(RsConstant.splicing, 
						reservesFactor.getRiskCode(), 
						String.valueOf(reservesFactor.getInsuredSex()),
						String.valueOf(reservesFactor.getInsuredAge()), 
						String.valueOf(reservesFactor.getInsuYear()),
						reservesFactor.getInsuYearFlag(), 
						String.valueOf(reservesFactor.getPayendYear()), 
						reservesFactor.getPayendYearFlag(),
						String.valueOf(reservesFactor.getPolicyYear()));
		}
		reservesDataCacheHash.put(reservesKey, Arrays.asList(reservesFactor.getId(), reservesFactor.getAmount(), reservesFactor.getInitReserve()));
	}
	
	@Override
	public ReservesFactorDTO getReservesFactor(ReservesFactorQuery reservesFactor) {
		try {
			if (reservesFactor == null) {
				return null;
			}
			String reservesKey = "";
			if(reservesPlanCodeHash.containsKey(reservesFactor.getRiskCode())) {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
							reservesFactor.getRiskCode(), 
							String.valueOf(reservesFactor.getInsuredSex()),
							String.valueOf(reservesFactor.getInsuredAge()), 
							String.valueOf(reservesFactor.getInsuYear()),
							reservesFactor.getInsuYearFlag(), 
							String.valueOf(reservesFactor.getPayendYear()), 
							reservesFactor.getPayendYearFlag(),
							String.valueOf(reservesFactor.getPolicyYear()),
							reservesFactor.getPlanCode());
			}else if(reservesRiskTypeHash.containsKey(reservesFactor.getRiskCode())) {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
						reservesFactor.getRiskCode(),
						String.valueOf(reservesFactor.getInsuredSex()),
						String.valueOf(reservesFactor.getInsuredAge()),
						String.valueOf(reservesFactor.getInsuYear()),
						reservesFactor.getInsuYearFlag(),
						String.valueOf(reservesFactor.getPayendYear()),
						reservesFactor.getPayendYearFlag(),
						String.valueOf(reservesFactor.getPolicyYear()),
						reservesFactor.getRiskType());
			}else {
				reservesKey = StringUtils.joinWith(RsConstant.splicing, 
							reservesFactor.getRiskCode(), 
							String.valueOf(reservesFactor.getInsuredSex()),
							String.valueOf(reservesFactor.getInsuredAge()), 
							String.valueOf(reservesFactor.getInsuYear()),
							reservesFactor.getInsuYearFlag(), 
							String.valueOf(reservesFactor.getPayendYear()), 
							reservesFactor.getPayendYearFlag(),
							String.valueOf(reservesFactor.getPolicyYear()));
			}
			List<Object> reservesData = reservesDataCacheHash.get(reservesKey);
			if(CollUtil.isNotEmpty(reservesData)) {
				reservesFactor.setId((Long)reservesData.get(0));
				reservesFactor.setAmount((BigDecimal)reservesData.get(1));
				reservesFactor.setInitReserve((BigDecimal)reservesData.get(2));
				return BeanUtil.toBean(reservesFactor, ReservesFactorDTO.class);
			}
		}catch(Exception e) {
			log.error("从缓存中获取准备金出错, query:{}", ReinsuJsonUtil.toJsonString(reservesFactor), e);
		}
		return null;
	}

	@Override
	public void initCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList) {
		for(CedeoutRateDataEntity cedeoutRateData : cedeoutRateDataList) {
			String riskType = cedeoutRateData.getRiskType() == null ? "" : String.valueOf(cedeoutRateData.getRiskType());
			String insuredAge = cedeoutRateData.getInsuredAge() == null ? "" : String.valueOf(cedeoutRateData.getInsuredAge());
			String insuredAppAge = cedeoutRateData.getInsuredAppAge() == null ? "" : String.valueOf(cedeoutRateData.getInsuredAppAge());
			String insuredOccType = cedeoutRateData.getInsuredOccType() == null ? "" : String.valueOf(cedeoutRateData.getInsuredOccType());
			String insuredPeoples = cedeoutRateData.getInsuredPeoples() == null ? "" : String.valueOf(cedeoutRateData.getInsuredPeoples());
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getInsuredSex()), insuredAge, riskType, insuredAppAge, insuredOccType, insuredPeoples);
			rateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue(), cedeoutRateData.getRateUnit()));
		}
	}
	
	@Override
	public void initComCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList) {
		for(CedeoutRateDataEntity cedeoutRateData : cedeoutRateDataList) {
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getPolicyYear()));
			comRateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue()));
		}
	}
	
	@Override
	public void initDisCedeoutRateData(List<CedeoutRateDataEntity> cedeoutRateDataList) {
		for(CedeoutRateDataEntity cedeoutRateData : cedeoutRateDataList) {
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getInsuredSex()), StringUtils.trimToEmpty(cedeoutRateData.getSellType()));
			disRateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue()));
		}
	}
	
	@Override
	public void setCedeoutRateData(CedeoutRateDataDTO cedeoutRateData) {
		if (cedeoutRateData == null) {
			return;
		}
		String riskType = cedeoutRateData.getRiskType() == null ? "" : String.valueOf(cedeoutRateData.getRiskType());
		String insuredAge = cedeoutRateData.getInsuredAge() == null ? "" : String.valueOf(cedeoutRateData.getInsuredAge());
		String insuredAppAge = cedeoutRateData.getInsuredAppAge() == null ? "" : String.valueOf(cedeoutRateData.getInsuredAppAge());
		String insuredOccType = cedeoutRateData.getInsuredOccType() == null ? "" : String.valueOf(cedeoutRateData.getInsuredOccType());
		String insuredPeoples = cedeoutRateData.getInsuredPeoples() == null ? "" : String.valueOf(cedeoutRateData.getInsuredPeoples());
		String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getInsuredSex()), insuredAge, riskType, insuredAppAge, insuredOccType,insuredPeoples);
		rateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue(), cedeoutRateData.getRateUnit()));
	}
	
	@Override
	public void setComCedeoutRateData(CedeoutRateDataDTO cedeoutRateData) {
		if (cedeoutRateData == null) {
			return;
		}
		String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getPolicyYear()));
		comRateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue()));
	}
	
	@Override
	public void setDisCedeoutRateData(CedeoutRateDataDTO cedeoutRateData) {
		if (cedeoutRateData == null) {
			return;
		}
		String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateData.getRateCode(), String.valueOf(cedeoutRateData.getInsuredSex()), StringUtils.trimToEmpty(cedeoutRateData.getSellType()));
		disRateDataCacheHash.put(rateDataKey, Arrays.asList(cedeoutRateData.getId(), cedeoutRateData.getRateValue()));
	}
	
	@Override
	public CedeoutRateDataDTO getCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery) {
		try {
			if (cedeoutRateDataQuery == null) {
				return null;
			}
			String riskType = cedeoutRateDataQuery.getRiskType() == null ? "" : String.valueOf(cedeoutRateDataQuery.getRiskType());
			String insuredAge = cedeoutRateDataQuery.getInsuredAge() == null ? "" : String.valueOf(cedeoutRateDataQuery.getInsuredAge());
			String insuredAppAge = cedeoutRateDataQuery.getInsuredAppAge() == null ? "" : String.valueOf(cedeoutRateDataQuery.getInsuredAppAge());
			String insuredOccType = cedeoutRateDataQuery.getInsuredOccType() == null ? "" : String.valueOf(cedeoutRateDataQuery.getInsuredOccType());
			String insuredPeoples = cedeoutRateDataQuery.getInsuredPeoples() == null ? "" : String.valueOf(cedeoutRateDataQuery.getInsuredPeoples());
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateDataQuery.getRateCode(), String.valueOf(cedeoutRateDataQuery.getInsuredSex()), insuredAge, riskType, insuredAppAge, insuredOccType, insuredPeoples);
			if(rateDataCacheHash.containsKey(rateDataKey)) {
				List<Object> rateDataValue = rateDataCacheHash.get(rateDataKey);
				cedeoutRateDataQuery.setId((Long)rateDataValue.get(0));
				cedeoutRateDataQuery.setRateValue((BigDecimal)rateDataValue.get(1));
				cedeoutRateDataQuery.setRateUnit((BigDecimal)rateDataValue.get(2));
				CedeoutRateDataDTO cedeoutRateDataDTO = BeanUtil.toBean(cedeoutRateDataQuery, CedeoutRateDataDTO.class);
				return cedeoutRateDataDTO;
			}
		}catch(Exception e) {
			log.error("从缓存中获取费率出错, query:{}", ReinsuJsonUtil.toJsonString(cedeoutRateDataQuery), e);
		}
		return null;
	}
	
	
	@Override
	public CedeoutRateDataDTO getComCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery) {
		try {
			if (cedeoutRateDataQuery == null) {
				return null;
			}
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateDataQuery.getRateCode(), String.valueOf(cedeoutRateDataQuery.getPolicyYear()));
			if(comRateDataCacheHash.containsKey(rateDataKey)) {
				List<Object> rateDataValue = comRateDataCacheHash.get(rateDataKey);
				cedeoutRateDataQuery.setId((Long)rateDataValue.get(0));
				cedeoutRateDataQuery.setRateValue((BigDecimal)rateDataValue.get(1));
				return BeanUtil.toBean(cedeoutRateDataQuery, CedeoutRateDataDTO.class);
			}
		}catch(Exception e) {
			log.error("从缓存中获取佣金率出错, query:{}", ReinsuJsonUtil.toJsonString(cedeoutRateDataQuery), e);
		}
		return null;
	}
	
	
	@Override
	public CedeoutRateDataDTO getDisCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery) {
		try {
			if (cedeoutRateDataQuery == null) {
				return null;
			}
			String rateDataKey = StringUtils.joinWith(RsConstant.splicing, cedeoutRateDataQuery.getRateCode(), String.valueOf(cedeoutRateDataQuery.getInsuredSex()), StringUtils.trimToEmpty(cedeoutRateDataQuery.getSellType()));
			if(disRateDataCacheHash.containsKey(rateDataKey)) {
				List<Object> rateDataValue = disRateDataCacheHash.get(rateDataKey);
				cedeoutRateDataQuery.setId((Long)rateDataValue.get(0));
				cedeoutRateDataQuery.setRateValue((BigDecimal)rateDataValue.get(1));
				return BeanUtil.toBean(cedeoutRateDataQuery, CedeoutRateDataDTO.class);
			}
		}catch(Exception e) {
			log.error("从缓存中获取折扣率出错, query:{}", ReinsuJsonUtil.toJsonString(cedeoutRateDataQuery), e);
		}
		return null;
	}
	
	public void cleanFormula(String formulaCode) {
		formulaDataCacheHash.remove(formulaCode);
	}
	
	public void cleanLiabilityFormula(Long [] ids) {
		for(Long id : ids) {
			liabilityFormulaHash.remove(id);
		}
	}

	private static Map<String, String> reservesPlanCodeHash = new HashMap<String, String>();

	private static Map<String, String> reservesRiskTypeHash = new HashMap<String, String>();

	private static Map<Long, LiabilityFormulaDTO> liabilityFormulaHash = new HashMap<Long, LiabilityFormulaDTO>();
	
	private static Map<String, FormulaDTO> formulaDataCacheHash = new HashMap<String, FormulaDTO>();
	
	private static Map<String, List<Object>> reservesDataCacheHash = new HashMap<String, List<Object>>();
	
	private static Map<String, List<Object>> rateDataCacheHash = new HashMap<String, List<Object>>();
	
	private static Map<String, List<Object>> comRateDataCacheHash = new HashMap<String, List<Object>>();
	
	private static Map<String, List<Object>> disRateDataCacheHash = new HashMap<String, List<Object>>();
}
