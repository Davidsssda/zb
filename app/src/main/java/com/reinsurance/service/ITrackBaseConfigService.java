package com.reinsurance.service;

import java.math.BigDecimal;

import com.jd.lightning.common.core.domain.R;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.dto.ReservesFactorDTO;

public interface ITrackBaseConfigService {

    /**
     * 查询准备金因子（给回溯功能使用，切换数据源）
     * @param dwsReinsuTradeDTO 待分出保单
     * @return 准备金因子集合
     */
    public ReservesFactorDTO selectReservesFactor(DwsReinsuTradeDTO dwsReinsuTradeDTO);
    
    /**
     * 查询一条费率数据(给回溯功能使用，切换数据源)
     * @param rateType
     * @param dwsReinsuTradeDTO 保单信息
     * @return 费率数据集合
     */
    CedeoutRateDataDTO selectCedeoutRateData(Integer rateType, DwsReinsuTradeDTO dwsReinsuTradeDTO);
    
    /**
     * 获取唯一的公式并计算结果（给回溯功能使用，切换数据源）
     * @param formulaBigType
     * @param formulaType
     * @param dwsReinsuTradeDTO
     * @return
     */
    R<BigDecimal> getFormulaCalcResultValue(Integer formulaBigType, String formulaType, DwsReinsuTradeDTO dwsReinsuTradeDTO);
    
}
