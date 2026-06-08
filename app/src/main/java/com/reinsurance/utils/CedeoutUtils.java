package com.reinsurance.utils;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import cn.hutool.core.lang.Assert;

import com.google.common.collect.ImmutableMap;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.lightning.common.exception.ServiceException;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.ReservesFactorDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ResolvableType;
import org.springframework.util.ClassUtils;

import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.enums.BasicDataEnums.CoreRiskType;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;

public class CedeoutUtils {

	/**
	 * 生成分出/摊回批次号
	 * @param calcType	计算方式（详见CedeoutEnums）
	 * @return	批次号(calcType + yyyymmdd + 6位随机数)
	 */
	public static String getBatchNo(int calcType) {
		return String.valueOf(calcType) + DateUtils.dateTime() + RandomUtil.randomNumbers(6);
	}
	
	/**
	 * 获取一个分出分组号
	 * @param busiType	业务类型
	 * @param polNo	险种号
	 * @param liabilityCode 责任编码
	 * @return
	 */
	public static String getGroupNo(int busiType, String polNo, String liabilityCode) {
		return DateUtils.dateTime() + String.valueOf(busiType) + polNo + liabilityCode + RandomUtil.randomNumbers(6);
	}
	
	/**
	 * 获取一个批次号
	 * @param userId	用户Id
	 * @return
	 */
	public static String getBatchNo(Long userId) {
		DecimalFormat df = new DecimalFormat("0000");
		return df.format(userId) + DateUtils.dateTime() + RandomUtil.randomNumbers(3);
	}
	
	/**
	 * 核心被保险人健康状态转码
	 * @param insuredPassflag	健康状态
	 * @return
	 */
	public static Integer getInusredMrtclst(Integer insuredPassflag) {
		if(CedeoutEnums.健康状况_次标体.getValue() == insuredPassflag) {
			return 0;
		}else if(CedeoutEnums.健康状况_标准体.getValue() == insuredPassflag) {
			return 1;
		}
		return 1;
	}
	
	/**
	 * 获取原保总保费
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getTotalPremium(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (dwsReinsuTrade.getBasePremium() == null) {
			return BigDecimal.ZERO;
		}
		if(dwsReinsuTrade.getAddPremium() == null) {
			return dwsReinsuTrade.getBasePremium();
		}
		return dwsReinsuTrade.getBasePremium().add(dwsReinsuTrade.getAddPremium()).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 计算保单准备金
	 * 
	 * @param dwsReinsuTrade
	 * @param reservesFactor
	 * @return
	 */
	public static BigDecimal getContReserve(DwsReinsuTradeDTO dwsReinsuTrade, ReservesFactorDTO reservesFactor) {
		if(dwsReinsuTrade.getAmount() == null || reservesFactor.getInitReserve() == null) {
			return BigDecimal.ZERO;
		}
		return dwsReinsuTrade.getAmount().divide(reservesFactor.getAmount(), 4, RoundingMode.HALF_UP).multiply(reservesFactor.getInitReserve()).setScale(4, RoundingMode.HALF_UP);
	}

	/**
	 * 获取基础分保费 公式：(分出保额/1000*基础费率*分出比例)*折扣费率
	 * 
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getCedeoutPremium(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null || dwsReinsuTrade.getBusiType() == null || dwsReinsuTrade.getCedeoutMode() == null) {
			return BigDecimal.ZERO;
		}
		BigDecimal cedeoutPremium = BigDecimal.ZERO;
		if(CedeoutEnums.分出模式_净保费.getValue() == dwsReinsuTrade.getCedeoutMode() ) {//净费分保
			if (dwsReinsuTrade.getCedeoutAmount() == null || dwsReinsuTrade.getCedeoutAmount().floatValue() <=0 || dwsReinsuTrade.getRateDataValue() == null) {
				return cedeoutPremium;
			}
			if(dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_新单.getValue() || dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_续期.getValue()) {
				// 年缴： 分出保费 = 分出保额*分保费率*接受份额
				if(dwsReinsuTrade.getRsPayIntv() == CedeoutEnums.缴费频率_年交.getValue()){
					cedeoutPremium = dwsReinsuTrade.getCedeoutAmount().divide(dwsReinsuTrade.getRateDataUnit(), 8, RoundingMode.HALF_UP)
							.multiply(dwsReinsuTrade.getRateDataValue()).multiply(dwsReinsuTrade.getAcceptCopies()).setScale(2, RoundingMode.HALF_UP);
				}else { //目前其他情况都视为月缴 月缴： 分出保费=分出保额*分保费率/12*接受份额
					cedeoutPremium = dwsReinsuTrade.getCedeoutAmount().divide(dwsReinsuTrade.getRateDataUnit(), 8, RoundingMode.HALF_UP)
							.multiply(dwsReinsuTrade.getRateDataValue()).divide(new BigDecimal(12),8, RoundingMode.HALF_UP).multiply(dwsReinsuTrade.getAcceptCopies()).setScale(2, RoundingMode.HALF_UP);
				}
			}else  if(dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_保全.getValue()){
				//年缴：保全（计算公式:分出保额*分保费率*接受份额*未到期天数/365）
				if(dwsReinsuTrade.getRsPayIntv() == CedeoutEnums.缴费频率_年交.getValue()){
					Long unexpiredDays = getUnexpiredDays(dwsReinsuTrade.getBusiOccurDate(), dwsReinsuTrade.getContAnniversary());
					long totalDays = DateUtil.betweenDay(dwsReinsuTrade.getPreviousContAnniversary(),dwsReinsuTrade.getContAnniversary(), true);
					cedeoutPremium = dwsReinsuTrade.getCedeoutAmount().divide(dwsReinsuTrade.getRateDataUnit(), 8, RoundingMode.HALF_UP)
							.multiply(dwsReinsuTrade.getRateDataValue()).multiply(dwsReinsuTrade.getAcceptCopies())
							.multiply(new BigDecimal(unexpiredDays)).divide(new BigDecimal(totalDays),2, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);
				}else{ //月缴 保全（计算公式:分出保额*分保费率/12*接受份额）
					cedeoutPremium = dwsReinsuTrade.getCedeoutAmount().divide(dwsReinsuTrade.getRateDataUnit(), 8, RoundingMode.HALF_UP)
							.multiply(dwsReinsuTrade.getRateDataValue()).multiply(dwsReinsuTrade.getAcceptCopies())
							.divide(new BigDecimal(12),8, RoundingMode.HALF_UP).multiply(dwsReinsuTrade.getAcceptCopies())
							.setScale(2, RoundingMode.HALF_UP);
				}
			}
			if (dwsReinsuTrade.getDisRateDataValue() != null) {//折扣率
				cedeoutPremium = cedeoutPremium.multiply(dwsReinsuTrade.getDisRateDataValue()).setScale(2, RoundingMode.HALF_UP);
			}
		}else if(CedeoutEnums.分出模式_毛保费.getValue() == dwsReinsuTrade.getCedeoutMode()){//毛费分保
			if(dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_新单.getValue() || dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_续期.getValue()) {
				cedeoutPremium = dwsReinsuTrade.getTotalPremium().multiply(dwsReinsuTrade.getCedeoutScale()).multiply(dwsReinsuTrade.getAcceptCopies()).setScale(2, RoundingMode.HALF_UP);
			}else if(dwsReinsuTrade.getBusiType() == CedeoutEnums.业务类型_保全.getValue()) {
				if(dwsReinsuTrade.getRsPayIntv() == CedeoutEnums.缴费频率_年交.getValue()){
					long totalDays = DateUtil.betweenDay(dwsReinsuTrade.getPreviousContAnniversary(),dwsReinsuTrade.getContAnniversary(), true);
					Long unexpiredDays = getUnexpiredDays(dwsReinsuTrade.getBusiOccurDate(), dwsReinsuTrade.getContAnniversary());
					cedeoutPremium = dwsReinsuTrade.getTotalPremium().multiply(dwsReinsuTrade.getCedeoutScale()).multiply(dwsReinsuTrade.getAcceptCopies()).multiply(new BigDecimal(unexpiredDays)).divide(new BigDecimal(totalDays), 2, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);
				}else{
					cedeoutPremium = dwsReinsuTrade.getTotalPremium().multiply(dwsReinsuTrade.getCedeoutScale()).setScale(2, RoundingMode.HALF_UP);
				}
			}
		}
		return cedeoutPremium;
	}
	
	/**
	 * 获取次标加费的再保费
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getCedeoutAddPremium(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null || dwsReinsuTrade.getAddScale() == null || dwsReinsuTrade.getCedeoutPremium() == null) {
			return BigDecimal.ZERO;
		}
		return dwsReinsuTrade.getCedeoutPremium().multiply(dwsReinsuTrade.getAddScale()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取分出总保费
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getCedeoutTotalPremium(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (dwsReinsuTrade.getCedeoutPremium() == null) {
			return BigDecimal.ZERO;
		}
		if(dwsReinsuTrade.getCedeoutAddPremium() == null) {
			return dwsReinsuTrade.getCedeoutPremium();
		}
		return dwsReinsuTrade.getCedeoutPremium().add(dwsReinsuTrade.getCedeoutAddPremium()).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取增值税
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getAddedTax(DwsReinsuTradeDTO dwsReinsuTrade) {
		if(dwsReinsuTrade == null || dwsReinsuTrade.getCedeoutTotalPremium() == null || dwsReinsuTrade.getTaxRate() == null) {
			return BigDecimal.ZERO; 
		}
		return dwsReinsuTrade.getCedeoutTotalPremium().multiply(dwsReinsuTrade.getTaxRate()).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取退还增值税
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getReturnAddedTax(DwsReinsuTradeDTO dwsReinsuTrade) {
		if(dwsReinsuTrade == null || dwsReinsuTrade.getReturnTotalPremium() == null || dwsReinsuTrade.getTaxRate() == null) {
			return BigDecimal.ZERO; 
		}
		return dwsReinsuTrade.getReturnTotalPremium().multiply(dwsReinsuTrade.getTaxRate()).setScale(2, RoundingMode.HALF_UP).negate();
	}
	
	/**
	 * 获取摊回再保费
	 * @param busiOccurDate	摊回数据的业务发生日
	 * @param cedeoutReinsuTrade	分出对象
	 * @return
	 */
	public static BigDecimal getReturnPremium(Date busiOccurDate, DwsReinsuTradeDTO cedeoutReinsuTrade) {
		if (cedeoutReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (cedeoutReinsuTrade.getCedeoutPremium() == null || BigDecimal.ZERO.compareTo(cedeoutReinsuTrade.getCedeoutPremium()) == 0) {
			return BigDecimal.ZERO;
		}
		long unexpiredDays = getUnexpiredDays(busiOccurDate, cedeoutReinsuTrade.getContAnniversary());
		long totalDays = DateUtil.betweenDay(cedeoutReinsuTrade.getPreviousContAnniversary(),cedeoutReinsuTrade.getContAnniversary(), true);
		BigDecimal returnPremium = cedeoutReinsuTrade.getCedeoutPremium()
				.multiply(new BigDecimal(unexpiredDays)).setScale(2, RoundingMode.HALF_UP)
				.divide(new BigDecimal(totalDays), 2, RoundingMode.HALF_UP);
		return returnPremium.setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取摊回次标再保费
	 * @param busiOccurDate	摊回数据的业务发生日
	 * @param cedeoutReinsuTrade	分出对象
	 * @return
	 */
	public static BigDecimal getReturnCbPremium(Date busiOccurDate, DwsReinsuTradeDTO cedeoutReinsuTrade) {
		if (cedeoutReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (cedeoutReinsuTrade.getCedeoutAddPremium() == null  || BigDecimal.ZERO.compareTo(cedeoutReinsuTrade.getCedeoutAddPremium()) == 0) {
			return BigDecimal.ZERO;
		}
		long unexpiredDays = getUnexpiredDays(busiOccurDate, cedeoutReinsuTrade.getContAnniversary());
		long totalDays = DateUtil.betweenDay(cedeoutReinsuTrade.getPreviousContAnniversary(),cedeoutReinsuTrade.getContAnniversary(), true);
		BigDecimal returnCbPremium = cedeoutReinsuTrade.getCedeoutAddPremium().multiply(new BigDecimal(unexpiredDays)).divide(new BigDecimal(totalDays), 2, RoundingMode.HALF_UP);
		return returnCbPremium.setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取退回总再保费
	 * @param returnReinsuTrade
	 * @return
	 */
	public static BigDecimal getReturnTotalPremium(DwsReinsuTradeDTO returnReinsuTrade) {
		if (returnReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (returnReinsuTrade.getReturnPremium() == null) {
			return BigDecimal.ZERO;
		}
		if(returnReinsuTrade.getReturnCbPremium() == null) {
			return returnReinsuTrade.getReturnPremium();
		}
		return returnReinsuTrade.getReturnPremium().add(returnReinsuTrade.getReturnCbPremium()).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 计算摊回满期金
	 * @param cedeoutReinsuTrade 分出对象
	 * @return
	 */
	public static BigDecimal getReturnExpiredGold(DwsReinsuTradeDTO cedeoutReinsuTrade) {
		if(cedeoutReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if(cedeoutReinsuTrade.getAmount() == null || cedeoutReinsuTrade.getAcceptCopies() == null || cedeoutReinsuTrade.getCedeoutScale() == null) {
			return BigDecimal.ZERO;
		}
		return cedeoutReinsuTrade.getAmount().multiply(cedeoutReinsuTrade.getAcceptCopies()).multiply(cedeoutReinsuTrade.getCedeoutScale()).setScale(2, RoundingMode.HALF_UP);
	}

	/**
	 * 计算理赔金额
	 * @param reserves	期初准备金
	 * @param returnReinsuTrade	摊回记录
	 * @return
	 */
	public static BigDecimal getReturnClaimAmountNet(BigDecimal reserves, DwsReinsuTradeDTO returnReinsuTrade) {
		if(returnReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if(returnReinsuTrade.getClmRealpay() == null) {
			return BigDecimal.ZERO;
		}
		Assert.notNull(returnReinsuTrade.getClmRealpay(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少实际赔款.getValue())));
		Assert.notNull(returnReinsuTrade.getCedeoutScale(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少分保比例.getValue())));
		Assert.notNull(returnReinsuTrade.getAcceptCopies(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少接受份额.getValue())));
		//实际赔款
		BigDecimal clmRealpay = returnReinsuTrade.getClmRealpay().setScale(4, RoundingMode.HALF_UP);
		//分保比例
		BigDecimal cedeoutScale = returnReinsuTrade.getCedeoutScale().setScale(4, RoundingMode.HALF_UP);
		//接受份额
		BigDecimal acceptCopies = returnReinsuTrade.getAcceptCopies().setScale(4, RoundingMode.HALF_UP);
		BigDecimal returnClaimAmount = BigDecimal.ZERO;
		if(CoreRiskType.TYPE_3.getCode().equals(returnReinsuTrade.getRiskType3()) ||
				CoreRiskType.TYPE_4.getCode().equals(returnReinsuTrade.getRiskType3())) {//投连险、万能险 = 实际赔款 / K1 * K2 * 接受份额 * 分保比例
			BigDecimal k1 = CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ZERO);
			BigDecimal k2 = CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ONE);
			BigDecimal result = clmRealpay.divide(k1, 4, RoundingMode.HALF_UP).multiply(k2).multiply(acceptCopies).multiply(cedeoutScale);
			returnClaimAmount = result.setScale(2, RoundingMode.HALF_UP);
		}else if(CoreRiskType.TYPE_1.getCode().equals(returnReinsuTrade.getRiskType3()) ||
				CoreRiskType.TYPE_2.getCode().equals(returnReinsuTrade.getRiskType3())){
			//净费分保= 摊回赔款2= 赔付金额*分出保额/（风险保额+准备金）*接受份额, 毛费分保=理赔金额*分保比例*接受份额
			Assert.notNull(reserves, () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少准备金.getValue())));
			Assert.notNull(returnReinsuTrade.getCedeoutAmount(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少分出保额.getValue())));
			Assert.notNull(returnReinsuTrade.getInitRiskAmount(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少初始化风险保额.getValue())));
			BigDecimal cedeoutAmount = returnReinsuTrade.getCedeoutAmount().setScale(4, RoundingMode.HALF_UP);//分出保额
			BigDecimal initRiskAmount = returnReinsuTrade.getInitRiskAmount().setScale(4, RoundingMode.HALF_UP);//风险保额
			BigDecimal result = initRiskAmount.add(reserves);
			returnClaimAmount = clmRealpay.multiply(cedeoutAmount).divide(result,4, RoundingMode.HALF_UP).multiply(acceptCopies).setScale(2, RoundingMode.HALF_UP);
		} else {
			throw new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少险种类型.getValue()));
		}
		return returnClaimAmount;
	}

	/**
	 * 计算毛保费理赔金额
	 * @param reserves	期初准备金
	 * @param returnReinsuTrade	摊回记录
	 * @return
	 */
	public static BigDecimal getReturnClaimAmount(DwsReinsuTradeDTO returnReinsuTrade) {
		if(returnReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if(returnReinsuTrade.getClmRealpay() == null) {
			return BigDecimal.ZERO;
		}
		Assert.notNull(returnReinsuTrade.getClmRealpay(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少实际赔款.getValue())));
		Assert.notNull(returnReinsuTrade.getCedeoutScale(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少分保比例.getValue())));
		Assert.notNull(returnReinsuTrade.getAcceptCopies(), () -> new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少接受份额.getValue())));
		//实际赔款
		BigDecimal clmRealpay = returnReinsuTrade.getClmRealpay().setScale(4, RoundingMode.HALF_UP);
		//分保比例
		BigDecimal cedeoutScale = returnReinsuTrade.getCedeoutScale().setScale(4, RoundingMode.HALF_UP);
		//接受份额
		BigDecimal acceptCopies = returnReinsuTrade.getAcceptCopies().setScale(4, RoundingMode.HALF_UP);
		BigDecimal returnClaimAmount = BigDecimal.ZERO;
		if(CoreRiskType.TYPE_3.getCode().equals(returnReinsuTrade.getRiskType3()) ||
				CoreRiskType.TYPE_4.getCode().equals(returnReinsuTrade.getRiskType3())) {//投连险、万能险 = 实际赔款 / K1 * K2 * 接受份额 * 分保比例
			BigDecimal k1 = CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ZERO);
			BigDecimal k2 = CedeoutUtils.queryK(returnReinsuTrade.getInsuredAppAge(), returnReinsuTrade.getContYear(), BigDecimal.ONE);
			BigDecimal result = clmRealpay.divide(k1, 4, RoundingMode.HALF_UP).multiply(k2).multiply(acceptCopies).multiply(cedeoutScale);
			returnClaimAmount = result.setScale(2, RoundingMode.HALF_UP);
		}else if(CoreRiskType.TYPE_1.getCode().equals(returnReinsuTrade.getRiskType3()) ||
				CoreRiskType.TYPE_2.getCode().equals(returnReinsuTrade.getRiskType3())){
			returnClaimAmount = clmRealpay.multiply(cedeoutScale).multiply(acceptCopies).setScale(2, RoundingMode.HALF_UP);
		} else {
			throw new ServiceException(String.valueOf(CedeoutEnums.计算失败原因_缺少险种类型.getValue()));
		}
		return returnClaimAmount;
	}

	/**
	 * 获取分保佣金 公式：分出保费/1000*佣金率
	 * 
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getCedeoutCommission(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if(dwsReinsuTrade.getBusiType() != CedeoutEnums.业务类型_新单.getValue() && dwsReinsuTrade.getContYear() != BigDecimal.ONE.intValue()) {
			return BigDecimal.ZERO;
		}
		if (dwsReinsuTrade.getCedeoutTotalPremium() == null || dwsReinsuTrade.getComRateDataValue() == null) {
			return BigDecimal.ZERO;
		}
		BigDecimal cedeoutCommission = dwsReinsuTrade.getCedeoutTotalPremium().multiply(dwsReinsuTrade.getComRateDataValue()).setScale(2, RoundingMode.HALF_UP);
		return cedeoutCommission;
	}
	
	/**
	 * 获取分出比例
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getCedeoutScale(DwsReinsuTradeDTO dwsReinsuTrade) {
		if(dwsReinsuTrade.getCedeoutAmount() == null || dwsReinsuTrade.getInitRiskAmount() == null) {
			return BigDecimal.ZERO;
		}
		if(BigDecimal.ZERO.compareTo(dwsReinsuTrade.getCedeoutAmount()) >= 0) {
			return BigDecimal.ZERO;
		}
		if(BigDecimal.ZERO.compareTo(dwsReinsuTrade.getInitRiskAmount()) >= 0) {
			return BigDecimal.ZERO;
		}
		return dwsReinsuTrade.getCedeoutAmount().divide(dwsReinsuTrade.getInitRiskAmount(), 2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取自留比例
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getSelfScale(DwsReinsuTradeDTO dwsReinsuTrade) {
		if(dwsReinsuTrade.getSelfAmount() == null || dwsReinsuTrade.getInitRiskAmount() == null) {
			return BigDecimal.ZERO;
		}
		if(BigDecimal.ZERO.compareTo(dwsReinsuTrade.getSelfAmount()) >= 0) {
			return BigDecimal.ZERO;
		}
		if(BigDecimal.ZERO.compareTo(dwsReinsuTrade.getInitRiskAmount()) >= 0) {
			return BigDecimal.ZERO;
		}
		return dwsReinsuTrade.getSelfAmount().divide(dwsReinsuTrade.getInitRiskAmount(), 2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 获取保单的交费总期数
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static Integer getPayPeriods(DwsReinsuTradeDTO dwsReinsuTrade) {
		Integer payPeriods = 0;
		if(CedeoutEnums.缴费频率_趸交.getValue() == dwsReinsuTrade.getPayIntv()) {
			payPeriods = 1;
		}else if(CedeoutEnums.缴费频率_年交.getValue() == dwsReinsuTrade.getPayIntv()) {
			if(CedeoutStrEnums.期间单位_年.getValue().equals(dwsReinsuTrade.getPayendYearFlag())) {
				payPeriods = dwsReinsuTrade.getPayendYear();
			}else {
				payPeriods = dwsReinsuTrade.getPayendYear() - dwsReinsuTrade.getInsuredAppAge();
			}
		}else if(CedeoutEnums.缴费频率_月交.getValue() == dwsReinsuTrade.getPayIntv()) {
			if(CedeoutStrEnums.期间单位_年.getValue().equals(dwsReinsuTrade.getPayendYearFlag())) {
				payPeriods = dwsReinsuTrade.getPayendYear() * 12;
			}else {
				payPeriods = (dwsReinsuTrade.getPayendYear() - dwsReinsuTrade.getInsuredAppAge()) * 12;
			}
		}
		return payPeriods;
	}
	
	/**
	 * 获取保单的未交费期数<br/>
	 * <div style= 'margin-top :10px;'>年交</div>
	 * <div style= 'margin-left :25px;'>交多少年：总缴费期数-当前保单年度</div>
	 * <div style= 'margin-left :25px;'>交至几岁：总缴费期数-当前保单年度</div>
	 * <div style= 'margin-top :10px;'>月交：总缴费期数-险种生效日至业务发生日的月数</div>
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static Integer getUnPayPeriods(DwsReinsuTradeDTO dwsReinsuTrade) {
		Integer unPayPeriods = 0;
		if(CedeoutEnums.缴费频率_年交.getValue() == dwsReinsuTrade.getPayIntv()) {
			if(dwsReinsuTrade.getContYear() >= dwsReinsuTrade.getPayPeriods()) {
				unPayPeriods = BigDecimal.ZERO.intValue();
			}else {
				if(CedeoutStrEnums.期间单位_年.getValue().equals(dwsReinsuTrade.getPayendYearFlag())) {
					unPayPeriods = dwsReinsuTrade.getPayPeriods() - dwsReinsuTrade.getContYear();
				}else {
					unPayPeriods = dwsReinsuTrade.getPayPeriods() - dwsReinsuTrade.getContYear();
				}
			}
		}else if(CedeoutEnums.缴费频率_月交.getValue() == dwsReinsuTrade.getPayIntv()) {
			int pastMonths = (int)DateUtil.betweenMonth(dwsReinsuTrade.getRiskValiDate(), dwsReinsuTrade.getBusiOccurDate(), true);
			if(pastMonths >= dwsReinsuTrade.getPayPeriods()) {
				unPayPeriods = BigDecimal.ZERO.intValue();
			}else {
				unPayPeriods = dwsReinsuTrade.getPayPeriods() - (pastMonths == 0 ? 1 : pastMonths);
			}
		}
		return unPayPeriods > dwsReinsuTrade.getPayPeriods() ? dwsReinsuTrade.getPayPeriods() : unPayPeriods;
	}
	
	/**
	 * 计算365减去两个日期的时间差的天数
	 * @param busiOccurDate
	 * @param contAnniversary
	 * @return
	 */
	public static long getUnexpiredDays(Date busiOccurDate, Date contAnniversary) {
		long unexpiredDays = DateUtil.betweenDay(busiOccurDate, contAnniversary, true);
		if(unexpiredDays <= 0) {
			unexpiredDays = 0;
		}
		return unexpiredDays;
	}
	
	/**
	 * 获取应缴未交保费
	 * @param dwsReinsuTrade
	 * @return
	 */
	public static BigDecimal getUnPayPremium(DwsReinsuTradeDTO dwsReinsuTrade) {
		if (dwsReinsuTrade == null) {
			return BigDecimal.ZERO;
		}
		if (dwsReinsuTrade.getTotalPremium() == null || dwsReinsuTrade.getUnPayPeriods() == null) {
			return BigDecimal.ZERO;
		}
		return dwsReinsuTrade.getTotalPremium().multiply(new BigDecimal(dwsReinsuTrade.getUnPayPeriods())).setScale(2, RoundingMode.HALF_UP);
	}
	
	/**
	 * 把source的部分属性值取出来赋值给target
	 * @param copyProperties 赋值的属性
	 */
	public static void copyProperties(Object source, Object target, String... copyProperties) throws Exception {
		try {
			if (copyProperties == null) {
				return;
			}
			List<String> copyProList = Arrays.asList(copyProperties);
			PropertyDescriptor[] targetPds = BeanUtils.getPropertyDescriptors(target.getClass());
			for (PropertyDescriptor targetPd : targetPds) {
				Method writeMethod = targetPd.getWriteMethod();
				if (writeMethod != null && copyProList.contains(targetPd.getName())) {
					PropertyDescriptor sourcePd = BeanUtils.getPropertyDescriptor(source.getClass(), targetPd.getName());
					Method readMethod = sourcePd.getReadMethod();
					if (readMethod != null) {
						ResolvableType sourceResolvableType = ResolvableType.forMethodReturnType(readMethod);
						ResolvableType targetResolvableType = ResolvableType.forMethodParameter(writeMethod, 0);
						boolean isAssignable = (sourceResolvableType.hasUnresolvableGenerics()
								|| targetResolvableType.hasUnresolvableGenerics()
										? ClassUtils.isAssignable(writeMethod.getParameterTypes()[0],
												readMethod.getReturnType())
										: targetResolvableType.isAssignableFrom(sourceResolvableType));

						if (isAssignable) {
							if (!Modifier.isPublic(readMethod.getDeclaringClass().getModifiers())) {
								readMethod.setAccessible(true);
							}
							Object value = readMethod.invoke(source);
							if (!Modifier.isPublic(writeMethod.getDeclaringClass().getModifiers())) {
								writeMethod.setAccessible(true);
							}
							writeMethod.invoke(target, value);
						}
					}
				}
			}
		} catch (Exception e) {
			throw e;
		}
	}
	
	/**
	 * 获取 k值
	 * K1为（1.6,1.4,1.2)，K2为（0.6,0.4,0.2）
	 * @param insuredAppAge 被保险人投保时年龄
	 * @param contYear	保单年度
	 * @param sub 需要减掉的数
	 * @return k值
	 */
	public static BigDecimal queryK(int insuredAppAge, int contYear, BigDecimal sub) {
		//计算年龄
		int age = getContYearWithinArriveAge(insuredAppAge, contYear);
		if (age >= 18 && age <= 40) {//18-40
			return new BigDecimal("1.6").subtract(sub);
		} else if (age >= 41 && age <= 60) {//41-60
			return new BigDecimal("1.4").subtract(sub);
		} else {//17及以下、61及以上
			return new BigDecimal("1.2").subtract(sub);
		}
	}
	
	/**
	 * 获取保单年度内的年龄
	 * @param insuredAppAge
	 * @param contYear
	 * @return
	 */
	public static int getContYearWithinArriveAge(int insuredAppAge, int contYear) {
		return (insuredAppAge + contYear) - BigDecimal.ONE.intValue();
	}
	
	/**
	 * 获取原始合原的Map的key值
	 * @param dwsReinsuTrade 分出/摊回明细
	 * @return
	 */
	public static String getLiabilityContractKey(DwsReinsuTradeDTO dwsReinsuTrade) {
		return dwsReinsuTrade.getCompanyCode() + dwsReinsuTrade.getProgrammeCode() + dwsReinsuTrade.getRiskCode() + dwsReinsuTrade.getLiabilityCode();
	}
	
	/**
	 * 获取有效保额（有效保额 = 基本保额*（1+r）^（t-1））
	 * @param interestRateValue	复利利率（支持Aviator表达式）
	 * @param dwsReinsuTrade	分出对象
	 * @return
	 */
	public static BigDecimal getAvailableAmount(String interestRateValue, DwsReinsuTradeDTO dwsReinsuTrade) {
		if(NumberUtil.isNumber(interestRateValue)) {//表示统一利率
			return dwsReinsuTrade.getAmount().multiply(BigDecimal.ONE.add(new BigDecimal(interestRateValue)).pow(dwsReinsuTrade.getContYear() - 1)).setScale(4, RoundingMode.HALF_UP);
		}
		interestRateValue = interestRateValue.replace("&lt;", "<");
		Map<String, Object> paramValueMap = ImmutableMap.of("riskValiDate", dwsReinsuTrade.getRiskValiDate().getTime());
		BigDecimal formulaResultValue = new BigDecimal(AviatorEvaluator.compile(interestRateValue, false).execute(paramValueMap).toString()).setScale(3, RoundingMode.HALF_UP);
		return dwsReinsuTrade.getAmount().multiply(BigDecimal.ONE.add(formulaResultValue).pow(dwsReinsuTrade.getContYear() - 1)).setScale(4, RoundingMode.HALF_UP);
	}
	
	/**
	 * 判断保全项目是否需要分出
	 * @param edorType	保全项目编码
	 * @return
	 */
	public static boolean edorIsCedeout(String edorType) {
		if(CedeoutStrEnums.保全_加保.getValue().equals(edorType)
			|| CedeoutStrEnums.保全_新增险种.getValue().equals(edorType)
			|| CedeoutStrEnums.保全_复效.getValue().equals(edorType)
			|| CedeoutStrEnums.保全_回退.getValue().equals(edorType)) {
			return true;
		}
		return false;
	}
}
