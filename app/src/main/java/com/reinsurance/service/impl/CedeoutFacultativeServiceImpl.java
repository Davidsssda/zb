package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.*;
import com.reinsurance.dto.*;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.mapper.*;
import com.reinsurance.query.*;
import com.reinsurance.service.*;
import com.reinsurance.utils.CedeoutUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.utils.ReinsuObjectUtil;

/**
 * 临分数据Service业务层处理
 *
 * @author admin
 * @date 2024-05-31
 */
@Service
public class CedeoutFacultativeServiceImpl implements ICedeoutFacultativeService {

    @Autowired
    private IDwsPolicyService dwsPolicyService;

    @Autowired
    private CedeoutFacultativeMapper cedeoutFacultativeMapper;

    @Autowired
    private CedeoutProgrammeLiabilityMapper cedeoutProgrammeLiabilityMapper;

    @Autowired
    private CedeoutProgrammeMapper cedeoutProgrammeMapper;

    @Autowired
    private CedeoutVirtualContractMapper cedeoutVirtualContractMapper;

    @Autowired
    private CedeoutVirtualCompanyMapper cedeoutVirtualCompanyMapper;

    @Autowired
    private CedeoutProgrammeRateMapper cedeoutProgrammeRateMapper;

    @Autowired
    private RiskLiabilityMapper riskLiabilityMapper;

    @Autowired
    private IDwsReinsuTradeService dwsReinsuTradeMapper;

    @Autowired
    private IRiskLiabilityService riskLiabilityService;

    /**
     * 查询临分数据
     *
     * @param id 临分数据主键
     * @return 临分数据
     */
    @Override
    public CedeoutFacultativeDTO selectCedeoutFacultativeById(Long id) {
            CedeoutFacultativeEntity tCedeoutFacultativeEntity = cedeoutFacultativeMapper.selectCedeoutFacultativeById(id);
        return ReinsuObjectUtil.convertModel(tCedeoutFacultativeEntity, CedeoutFacultativeDTO.class);
    }

    /**
     * 查询临分数据列表
     *
     * @param cedeoutFacultativeQuery 临分数据
     * @return 临分数据
     */
    @Override
    public List<CedeoutFacultativeDTO> selectCedeoutFacultativeList(CedeoutFacultativeQuery cedeoutFacultativeQuery) {
        List<CedeoutFacultativeEntity> list = cedeoutFacultativeMapper.selectCedeoutFacultativeList(cedeoutFacultativeQuery);
        return ReinsuObjectUtil.convertList(list, CedeoutFacultativeDTO.class);
    }

    /**
     * 新增临分数据
     *
     * @param cedeoutFacultativeDTO 临分数据
     * @return 结果
     */
    @Override
    public int insertCedeoutFacultative(CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        CedeoutFacultativeEntity cedeoutFacultativeEntity = ReinsuObjectUtil.convertModel(cedeoutFacultativeDTO, CedeoutFacultativeEntity.class);
        cedeoutFacultativeEntity.setCreateTime(DateUtils.getNowDate());
        return cedeoutFacultativeMapper.insertCedeoutFacultative(cedeoutFacultativeEntity);
    }

    /**
     * 修改临分数据
     *
     * @param cedeoutFacultativeDTO 临分数据
     * @return 结果
     */
    @Override
    public int updateCedeoutFacultative(CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        CedeoutFacultativeEntity cedeoutFacultativeEntity = ReinsuObjectUtil.convertModel(cedeoutFacultativeDTO, CedeoutFacultativeEntity.class);
        cedeoutFacultativeEntity.setUpdateTime(DateUtils.getNowDate());
        cedeoutFacultativeEntity.setUpdateBy(SecurityUtils.getUsername());
        //修改操作，将置为自定义方案
        if (StrUtil.isNotBlank(cedeoutFacultativeDTO.getProgrammeCode())) {
            cedeoutFacultativeEntity.setCedeoutType(BasicDataEnums.CedeoutFacultativeCedeoutType.STATUS_3.getCode());
        }
        return cedeoutFacultativeMapper.updateCedeoutFacultative(cedeoutFacultativeEntity);
    }

    /**
     * 批量删除临分数据
     *
     * @param ids 需要删除的临分数据主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutFacultativeByIds(Long[] ids) {
        return cedeoutFacultativeMapper.deleteCedeoutFacultativeByIds(ids);
    }

    /**
     * 删除临分数据信息
     *
     * @param id 临分数据主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutFacultativeById(Long id) {
        return cedeoutFacultativeMapper.deleteCedeoutFacultativeById(id);
    }

    /**
     * 自留分保/合同分保/自定义方案
     */
    @Override
    public void cedeoutType(CedeoutFacultativeCedeoutTypeDTO cedeoutTypeDTO) {
        List<CedeoutFacultativeEntity> cedeoutFacultativeEntities = cedeoutFacultativeMapper.selectCedeoutFacultativeByIds(cedeoutTypeDTO.getIds());
        for (CedeoutFacultativeEntity cedeoutFacultativeEntity : cedeoutFacultativeEntities) {
            //自定义方案
            if (BasicDataEnums.CedeoutFacultativeCedeoutType.STATUS_3.getCode().equals(cedeoutTypeDTO.getType())) {
                cedeoutFacultativeEntity.setProgrammeCode(cedeoutTypeDTO.getProgrammeCode());
            }
            //合同分保
            if (BasicDataEnums.CedeoutFacultativeCedeoutType.STATUS_2.getCode().equals(cedeoutTypeDTO.getType())) {
                //查询保单数据
                DwsPolicyEntity dwsPolicyEntityQuery = new DwsPolicyEntity();
                dwsPolicyEntityQuery.setContNo(cedeoutFacultativeEntity.getContNo());
                dwsPolicyEntityQuery.setRiskCode(cedeoutFacultativeEntity.getRiskCode());
                dwsPolicyEntityQuery.setInsuredNo(cedeoutFacultativeEntity.getInsuredNo());
                List<DwsPolicyEntity> dwsPolicyEntities = dwsPolicyService.selectDwsPolicyList(dwsPolicyEntityQuery);
                Assert.notNull(dwsPolicyEntities, () -> new ServiceException("未找到对应的保单信息，请检查"));
                DwsPolicyEntity policyEntity = dwsPolicyEntities.get(0);
                Assert.notNull(policyEntity.getRiskValiDate(), () -> new ServiceException("未找到保单生效日期，请检查"));
                CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
                cedeoutProgrammeLiabilityQuery.setRiskCode(cedeoutFacultativeEntity.getRiskCode());
                cedeoutProgrammeLiabilityQuery.setLiabilityCode(cedeoutFacultativeEntity.getLiabilityCode());
                cedeoutProgrammeLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                Map<String, Object> params = MapUtil.newHashMap();
                params.put(RsConstant.paramsStartDate, policyEntity.getRiskValiDate());
                params.put(RsConstant.paramsEndDate, policyEntity.getRiskValiDate());
                cedeoutProgrammeLiabilityQuery.setParams(params);
                List<CedeoutProgrammeLiabilityEntity> cedeoutProgrammeLiabilityEntities = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(cedeoutProgrammeLiabilityQuery);
                if (CollectionUtil.isEmpty(cedeoutProgrammeLiabilityEntities)) {
                    throw new ServiceException("未找到对应的方案，请检查");
                }
                //多个方案，逗号分隔
                String codes = cedeoutProgrammeLiabilityEntities.stream().map(CedeoutProgrammeLiabilityEntity::getProgrammeCode).collect(Collectors.joining(","));
                cedeoutFacultativeEntity.setProgrammeCode(codes);
            }
            //自留分保
            if (BasicDataEnums.CedeoutFacultativeCedeoutType.STATUS_1.getCode().equals(cedeoutTypeDTO.getType())) {
                cedeoutFacultativeEntity.setProgrammeCode("");
            }
            cedeoutFacultativeEntity.setCedeoutType(cedeoutTypeDTO.getType());
            cedeoutFacultativeMapper.updateCedeoutFacultative(cedeoutFacultativeEntity);
        }
    }

    /**
     * 录入完毕
     */
    @Override
    public void inputCompleted(Long[] ids) {
        String batchNo = CedeoutUtils.getBatchNo(CedeoutEnums.执行方式_自动.getValue());
        Date nowDate = DateUtils.getNowDate();
        StringJoiner sj = new StringJoiner("<br>");
        //查询险种责任信息
        Map<String, RiskLiabilityDTO> riskLiabilityHash = riskLiabilityService.selectRiskLiabilityHash();
        if(MapUtil.isEmpty(riskLiabilityHash)) {
            sj.add("未查询到险种责任信息");
            return;
        }
        List<DwsReinsuTradeDTO> reinsuTrades = CollectionUtil.list(false);
        for (Long id : ids) {
            CedeoutFacultativeEntity cf = cedeoutFacultativeMapper.selectCedeoutFacultativeById(id);
            if (ObjectUtil.isNull(cf)) {
                sj.add("未查询到要录入的数据，ID为：" + id);
                continue;
            }
            //如果是自留分保，不处理
            if (BasicDataEnums.CedeoutFacultativeCedeoutType.STATUS_1.getCode().equals(cf.getCedeoutType())) {
                continue;
            }
            //查询保单数据，条件：cont_no + risk_code + insured_no
            DwsPolicyEntity dwsPolicyEntity = new DwsPolicyEntity();
            dwsPolicyEntity.setContNo(cf.getContNo());
            dwsPolicyEntity.setRiskCode(cf.getRiskCode());
            dwsPolicyEntity.setInsuredNo(cf.getInsuredNo());
            List<DwsPolicyEntity> dwsPolicyEntities = dwsPolicyService.selectDwsPolicyList(dwsPolicyEntity);
            if (CollectionUtil.isEmpty(dwsPolicyEntities)) {
                sj.add("保单号：" + cf.getContNo() + "险种编码：" + cf.getRiskCode() + "，给付责任编码：" + cf.getGetDutyCode() + "，未查询到保单数据，请检查");
                continue;
            }
            //如果未填方案
            if (StrUtil.isBlank(cf.getProgrammeCode())) {
                sj.add("保单号：" + cf.getContNo() + "险种编码：" + cf.getRiskCode() + "，再保责任编码：" + cf.getLiabilityCode() + "，未配置再保方案，请检查");
                continue;
            }
            //拷贝保单数据，转换
            DwsPolicyEntity policyEntity = dwsPolicyEntities.get(0);
            DwsReinsuTradeDTO dwsReinsuTrade = ReinsuObjectUtil.convertModel(policyEntity, DwsReinsuTradeDTO.class);
            if (StrUtil.isNotBlank(cf.getGetDutyCode())) {
                //给付责任映射
                Map<String, String> getDutyMap = dwsPolicyEntities.stream().collect(Collectors.toMap(DwsPolicyEntity::getGetDutyCode, DwsPolicyEntity::getGetDutyName, (v1, v2) -> v1));
                StringJoiner getDutyNames = new StringJoiner(",");
                String[] getDutyCodes = cf.getGetDutyCode().split(",");
                for (String getDutyCode : getDutyCodes) {
                    getDutyNames.add(Optional.ofNullable(getDutyMap.get(getDutyCode)).orElse("无"));
                }
                dwsReinsuTrade.setGetDutyCodes(cf.getGetDutyCode());
                dwsReinsuTrade.setGetDutyNames(getDutyNames.toString());
            }
            dwsReinsuTrade.setBatchNo(batchNo);
            dwsReinsuTrade.setFacultativeWay(cf.getCedeoutType());
            dwsReinsuTrade.setDataType(CedeoutEnums.数据类型_分出.getValue());
            dwsReinsuTrade.setDataCopy(CedeoutEnums.数据_原始.getValue());
            dwsReinsuTrade.setCedeoutCount(BigDecimal.ONE.intValue());
            //获取税率
            RiskLiabilityDTO riskLiabilityDTO = riskLiabilityHash.get(cf.getRiskCode() + RsConstant.splicing + cf.getLiabilityCode());
            if (ObjectUtil.isNotNull(riskLiabilityDTO)) {
                dwsReinsuTrade.setTaxRate(riskLiabilityDTO.getTaxRate());
            } else {
                sj.add("保单号：" + cf.getContNo() + "险种编码：" + cf.getRiskCode() + "，再保责任编码：" + cf.getLiabilityCode() + "，未配置险种责任信息，请检查");
                continue;
            }
            //方案编码，逗号分隔
            String[] programmeCodes = cf.getProgrammeCode().split(",");
            for (String programmeCode : programmeCodes) {
                //查询再保方案
                CedeoutProgrammeEntity programme = cedeoutProgrammeMapper.selectCedeoutProgrammeByCode(programmeCode);
                if (ObjectUtil.isNull(programme)) {
                    sj.add("险种编码：" + cf.getRiskCode() + "，再保责任编码：" + cf.getLiabilityCode() + "，未查询到再保方案，请检查");
                    continue;
                }
                //虚拟合约编码
                if (StrUtil.isBlank(programme.getVirtualCode())) {
                    sj.add("方案名称：" + programme.getProgrammeName() + "，该方案未配置虚拟合同，请检查");
                    continue;
                }
                //查询虚拟合约
                CedeoutVirtualContractQuery cedeoutVirtualContractQuery = new CedeoutVirtualContractQuery();
                cedeoutVirtualContractQuery.setVirtualCode(programme.getVirtualCode());
                List<CedeoutVirtualContractEntity> cedeoutVirtualContractEntitys = cedeoutVirtualContractMapper.selectCedeoutVirtualContractList(cedeoutVirtualContractQuery);
                if (CollectionUtil.isEmpty(cedeoutVirtualContractEntitys)) {
                    sj.add("方案名称：" + programme.getProgrammeName() + "，该方案未查询到虚拟合同，请检查");
                    continue;
                }
                for (CedeoutVirtualContractEntity virtualContract : cedeoutVirtualContractEntitys) {
                    //查询再保公司
                    CedeoutVirtualCompanyQuery cedeoutVirtualCompanyQuery = new CedeoutVirtualCompanyQuery();
                    cedeoutVirtualCompanyQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    cedeoutVirtualCompanyQuery.setVirtualCode(virtualContract.getVirtualCode());
                    List<CedeoutVirtualCompanyEntity> virtualCompanys = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(cedeoutVirtualCompanyQuery);
                    if(CollUtil.isEmpty(virtualCompanys)){
                        sj.add("方案名称：" + programme.getProgrammeName() + "，虚拟合同编码：" + virtualContract.getVirtualCode() + "，虚拟合同未查询到再保公司，请检查");
                        continue;
                    }
                    //查询方案使用的费率配置
                    CedeoutProgrammeRateQuery programmeRateQuery = new CedeoutProgrammeRateQuery();
                    programmeRateQuery.setProgrammeCode(programme.getProgrammeCode());
                    programmeRateQuery.setVirtualCode(virtualContract.getVirtualCode());
                    programmeRateQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    List<CedeoutProgrammeRateEntity> programmeRates = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(programmeRateQuery);
                    if(CollUtil.isEmpty(programmeRates)){
                        sj.add("方案名称：" + programme.getProgrammeName() + "，虚拟合同编码：" + virtualContract.getVirtualCode() + "，未查询到费率，请检查");
                        continue;
                    }
                    //查询再保责任
                    RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
                    riskLiabilityQuery.setLiabilityCode(cf.getLiabilityCode());
                    riskLiabilityQuery.setRiskCode(cf.getRiskCode());
                    List<RiskLiabilityEntity> riskLiabilityEntities = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
                    if (CollectionUtil.isEmpty(riskLiabilityEntities)) {
                        sj.add("险种编码：" + cf.getRiskCode() + "，再保责任编码：" + cf.getLiabilityCode() + "，未查询到再保责任数据，请检查");
                        continue;
                    }
                    dwsReinsuTrade.setProgrammeCode(programme.getProgrammeCode());
                    dwsReinsuTrade.setProgrammeName(programme.getProgrammeName());
                    dwsReinsuTrade.setLiabilityCode(cf.getLiabilityCode());
                    dwsReinsuTrade.setLiabilityName(riskLiabilityEntities.get(0).getLiabilityName());
                    //再保公司取第一家公司数据
                    dwsReinsuTrade.setCompanyCode(virtualCompanys.get(0).getCompanyCode());
                    dwsReinsuTrade.setCompanyName(virtualCompanys.get(0).getCompanyName());
                    dwsReinsuTrade.setDataGroupNo(CedeoutUtils.getGroupNo(dwsReinsuTrade.getBusiType(), dwsReinsuTrade.getPolNo(), dwsReinsuTrade.getLiabilityCode()));
                    dwsReinsuTrade.setTotalPremium(dwsReinsuTrade.getBasePremium().add(Optional.ofNullable(dwsReinsuTrade.getAddPremium()).orElse(BigDecimal.ZERO)));
                    dwsReinsuTrade.setPayPeriods(CedeoutUtils.getPayPeriods(dwsReinsuTrade));
                    dwsReinsuTrade.setUnPayPeriods(CedeoutUtils.getUnPayPeriods(dwsReinsuTrade));
                    dwsReinsuTrade.setInPayPeriods(dwsReinsuTrade.getPayPeriods() - dwsReinsuTrade.getUnPayPeriods());
                    dwsReinsuTrade.setRsPayIntv(programme.getPayIntv());
                    dwsReinsuTrade.setCalcType(CedeoutEnums.执行方式_手动.getValue());
                    dwsReinsuTrade.setCedeoutWay(programme.getCedeoutWay());
                    dwsReinsuTrade.setCedeoutMode(programme.getCedeoutMode());
                    dwsReinsuTrade.setCedeoutType(CedeoutEnums.分保方案类型_临时分保.getValue());
                    dwsReinsuTrade.setCalcStatus(CedeoutEnums.计算状态_未计算.getValue());
                    dwsReinsuTrade.setAcceptCopies(virtualCompanys.get(0).getCedeoutScale());
                    if(CedeoutEnums.溢额类型_自留额.getValue().equals(programme.getFirstExcessType())) {
                        dwsReinsuTrade.setProgrammeSelfAmount(programme.getFirstExcessValue());
                    }else if(CedeoutEnums.溢额类型_自留额.getValue().equals(programme.getSecondExcessType())){
                        dwsReinsuTrade.setProgrammeSelfAmount(programme.getSecondExcessValue());
                    }else {
                        dwsReinsuTrade.setProgrammeSelfAmount(policyEntity.getAmount());
                    }
                    dwsReinsuTrade.setAvailableAmount(dwsReinsuTrade.getAmount());
                    dwsReinsuTrade.setProgrammeSelfScale(programme.getSelfScale());
                    dwsReinsuTrade.setAddupRiskCode(programme.getAddupRiskCode());
                    dwsReinsuTrade.setAddupRiskName(programme.getAddupRiskName());
                    dwsReinsuTrade.setAddupAmountType(programme.getAddupAmountType());
                    CedeoutProgrammeRateEntity programmeRate = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(dwsReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
                    dwsReinsuTrade.setRateCode(programmeRate.getCedeoutRateCode());
                    dwsReinsuTrade.setComRateCode(programmeRate.getCommissionRateCode());
                    dwsReinsuTrade.setDisRateCode(programmeRate.getDisRateCode());
                    dwsReinsuTrade.setCreateTime(nowDate);
                    dwsReinsuTrade.setCreateBy(SecurityUtils.getUsername());
                    //插入分出记录到宽表
                    reinsuTrades.add(dwsReinsuTrade);
                    //根据虚拟合同的再保公司数进行分出保单复制
                    for(int compnayIndex = 1; compnayIndex < virtualCompanys.size(); compnayIndex++) {
                        CedeoutVirtualCompanyEntity virtualCompany = virtualCompanys.get(compnayIndex);
                        DwsReinsuTradeDTO copyDwsReinsuTrade = ReinsuObjectUtil.convertModel(dwsReinsuTrade, DwsReinsuTradeDTO.class);
                        copyDwsReinsuTrade.setId(null);
                        copyDwsReinsuTrade.setDataCopy(CedeoutEnums.数据_复制.getValue());
                        copyDwsReinsuTrade.setCompanyCode(virtualCompany.getCompanyCode());
                        copyDwsReinsuTrade.setCompanyName(virtualCompany.getCompanyName());
                        copyDwsReinsuTrade.setAcceptCopies(virtualCompany.getCedeoutScale());
                        CedeoutProgrammeRateEntity programmeRate2 = programmeRates.stream().filter(rate -> rate.getCompanyCode().equals(copyDwsReinsuTrade.getCompanyCode())).collect(Collectors.toList()).get(0);
                        copyDwsReinsuTrade.setRateCode(programmeRate2.getCedeoutRateCode());
                        copyDwsReinsuTrade.setComRateCode(programmeRate2.getCommissionRateCode());
                        copyDwsReinsuTrade.setDisRateCode(programmeRate2.getDisRateCode());
                        //插入分出记录到宽表
                        reinsuTrades.add(copyDwsReinsuTrade);
                    }
                }
            }
        }
        if (StrUtil.isNotBlank(sj.toString())) {
            throw new ServiceException(sj.toString());
        }
        if (CollectionUtil.isNotEmpty(reinsuTrades)) {
            dwsReinsuTradeMapper.insertBatchDwsReinsuTrade(reinsuTrades);
        }
        //修改状态
        for (Long id : ids) {
            CedeoutFacultativeEntity cf = cedeoutFacultativeMapper.selectCedeoutFacultativeById(id);
            cf.setDataStatus(BasicDataEnums.CedeoutFacultativeDataStatus.STATUS_2.getCode());
            cedeoutFacultativeMapper.updateCedeoutFacultative(cf);
        }
    }

    /**
     * 调整临分数据
     *
     * @param cedeoutFacultativeDTO 临分数据
     * @return 结果
     */
    @Override
    public int adjustment(CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        CedeoutFacultativeEntity cf = ReinsuObjectUtil.convertModel(cedeoutFacultativeDTO, CedeoutFacultativeEntity.class);
        //查询宽表中录入完毕的数据
        DwsReinsuTradeQuery dwsReinsuTradeQuery = new DwsReinsuTradeQuery();
        dwsReinsuTradeQuery.setContNo(cf.getContNo());
        dwsReinsuTradeQuery.setRiskCode(cf.getRiskCode());
        dwsReinsuTradeQuery.setInsuredNo(cf.getInsuredNo());
        dwsReinsuTradeQuery.setCedeoutType(CedeoutEnums.分保方案类型_临时分保.getValue());
        dwsReinsuTradeQuery.setDataType(CedeoutEnums.数据类型_分出.getValue());
        dwsReinsuTradeQuery.setLiabilityCode(cf.getLiabilityCode());
        List<DwsReinsuTradeDTO> dwsReinsuTradeDTOS = dwsReinsuTradeMapper.selectDwsReinsuTradeList(dwsReinsuTradeQuery);
        if (CollectionUtil.isNotEmpty(dwsReinsuTradeDTOS)) {
            Long[] ids = dwsReinsuTradeDTOS.stream().map(DwsReinsuTradeDTO::getId).toArray(Long[]::new);
            //删除宽表中的分出记录
            dwsReinsuTradeMapper.deleteDwsReinsuTradeByIds(ids);
        }
        //修改临分数据状态，更改为待处理，这样就可以再次点击录入完毕
        cf.setDataStatus(BasicDataEnums.CedeoutFacultativeDataStatus.STATUS_1.getCode());
        cf.setUpdateTime(DateUtils.getNowDate());
        cf.setUpdateBy(SecurityUtils.getUsername());
        return cedeoutFacultativeMapper.updateCedeoutFacultative(cf);
    }

}
