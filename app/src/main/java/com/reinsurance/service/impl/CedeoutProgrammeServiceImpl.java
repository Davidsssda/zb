package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.service.ISysDictTypeService;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.enums.BasicDataEnums.DataTrackType;
import com.reinsurance.service.ICedeoutProgrammeService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.*;
import com.reinsurance.dto.*;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.enums.CedeoutStrEnums;
import com.reinsurance.mapper.*;
import com.reinsurance.query.*;
import com.reinsurance.service.IEntityService;
import com.reinsurance.service.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.utils.DateUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import static com.reinsurance.service.impl.CedeoutVirtualContractServiceImpl.getCedeoutScaleStr;

/**
 * 再保分出方案Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Service
public class CedeoutProgrammeServiceImpl implements ICedeoutProgrammeService {

    @Autowired
    private CedeoutProgrammeMapper cedeoutProgrammeMapper;
    
    @Autowired
    private CedeoutProgrammeApplyMapper cedeoutProgrammeApplyMapper;
    
    @Autowired
    private CedeoutProgrammeTrackMapper cedeoutProgrammeTrackMapper;
    
    @Autowired
    private CedeoutProgrammeLiabilityApplyMapper cedeoutProgrammeLiabilityApplyMapper;
    
    @Autowired
    private CedeoutProgrammeLiabilityMapper cedeoutProgrammeLiabilityMapper;
    
    @Autowired
    private CedeoutProgrammeLiabilityTrackMapper cedeoutProgrammeLiabilityTrackMapper;
    
    @Autowired
    private CedeoutProgrammeRateApplyMapper cedeoutProgrammeRateApplyMapper;
    
    @Autowired
    private CedeoutProgrammeRateMapper cedeoutProgrammeRateMapper;
    
    @Autowired
    private CedeoutProgrammeRateTrackMapper cedeoutProgrammeRateTrackMapper;

    @Autowired
    private CedeoutVirtualCompanyMapper cedeoutVirtualCompanyMapper;

    @Autowired
    private CedeoutVirtualContractMapper cedeoutVirtualContractMapper;

    @Autowired
    private CedeoutContractLiabilityMapper cedeoutContractLiabilityMapper;

    @Autowired
    private CedeoutLiabilityMapper cedeoutLiabilityMapper;

    @Autowired
    private IEntityService entityService;

    @Autowired
    private RiskLiabilityMapper riskLiabilityMapper;

    @Autowired
    private IRedisService redisService;

    @Autowired
    private CedeoutLiabilityContractRelMapper liabilityContractRelMapper;

    @Autowired
    private CedeoutContractMapper cedeoutContractMapper;
    
    @Autowired
    private ISysDictTypeService sysDictTypeService;

    /**
     * 查询再保分出方
     * 
     * @param id 再保分出方主键
     * @return 再保分出方
     */
    @Override
    public CedeoutProgrammeDTO selectCedeoutProgrammeById(Long id) {
    	CedeoutProgrammeEntity cedeoutProgrammeEntity = cedeoutProgrammeMapper.selectCedeoutProgrammeById(id);
        CedeoutProgrammeDTO programmeDTO = ReinsuObjectUtil.convertModel(cedeoutProgrammeEntity, CedeoutProgrammeDTO.class);

        //查询费率佣金率设置
        CedeoutProgrammeRateQuery cedeoutProgrammeRateQuery = new CedeoutProgrammeRateQuery();
        cedeoutProgrammeRateQuery.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
        List<CedeoutProgrammeRateEntity> rateEntityList = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(cedeoutProgrammeRateQuery);
        programmeDTO.setCedeoutCompanyNum(rateEntityList.size()+1);
        List<List<String>> companyShareRatioList  = new ArrayList<>();
        List<String> stringList1 = new ArrayList<>();
        List<String> stringList2 = new ArrayList<>();
        List<String> stringList3 = new ArrayList<>();
        stringList1.add("本公司");
        stringList2.add("1");
        stringList3.add("0");
        for (CedeoutProgrammeRateEntity rateEntity : rateEntityList) {
            CedeoutVirtualCompanyQuery virtualCompanyQuery = new CedeoutVirtualCompanyQuery();
            virtualCompanyQuery.setVirtualCode(programmeDTO.getVirtualCode());
            virtualCompanyQuery.setCompanyCode(rateEntity.getCompanyCode());
            List<CedeoutVirtualCompanyEntity> virtualCompanyEntityList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(virtualCompanyQuery);
            rateEntity.setCedeoutScale(virtualCompanyEntityList.get(0).getCedeoutScale());

            stringList1.add(rateEntity.getCompanyName());
            stringList2.add("0");
            stringList3.add(String.valueOf(virtualCompanyEntityList.get(0).getCedeoutScale()));
        }
        companyShareRatioList.add(stringList1);
        companyShareRatioList.add(stringList2);
        companyShareRatioList.add(stringList3);
        //查询险种责任方案
        CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
        cedeoutProgrammeLiabilityQuery.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
        List<CedeoutProgrammeLiabilityEntity> liabilityEntityList = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(cedeoutProgrammeLiabilityQuery);

        programmeDTO.setProgrammeRateDTOList(ReinsuObjectUtil.convertList(rateEntityList, CedeoutProgrammeRateDTO.class));
        programmeDTO.setProgrammeLiabilityDTOList(ReinsuObjectUtil.convertList(liabilityEntityList, CedeoutProgrammeLiabilityDTO.class));
        programmeDTO.setCompanyShareRatioList(companyShareRatioList);

        CedeoutLiabilityContractRelQuery query = new CedeoutLiabilityContractRelQuery();
        query.setProgrammeCode(programmeDTO.getProgrammeCode());
        List<CedeoutLiabilityContractRelEntity> relEntityList = liabilityContractRelMapper.selectCedeoutLiabilityContractRelList(query);
        programmeDTO.setProgrammeLiabilityContractRelDTOList(ReinsuObjectUtil.convertList(relEntityList, CedeoutLiabilityContractRelDTO.class));
        return programmeDTO;
    }

    /**
     * 查询再保分出方列表
     * 
     * @param cedeoutProgrammeQuery 再保分出方
     * @return 再保分出方
     */
    @Override
    public List<CedeoutProgrammeDTO> selectCedeoutProgrammeList(CedeoutProgrammeQuery cedeoutProgrammeQuery) {
        cedeoutProgrammeQuery.setIsDel(CedeoutEnums.未删除.getValue());
    	List<CedeoutProgrammeEntity> cedeoutProgrammeEntitys = cedeoutProgrammeMapper.selectCedeoutProgrammeList(cedeoutProgrammeQuery);
        List<CedeoutProgrammeDTO> dtoList = ReinsuObjectUtil.convertList(cedeoutProgrammeEntitys, CedeoutProgrammeDTO.class);
        for (CedeoutProgrammeDTO programmeDTO : dtoList) {
            CedeoutVirtualCompanyQuery companyQuery = new CedeoutVirtualCompanyQuery();
            companyQuery.setVirtualCode(programmeDTO.getVirtualCode());
            List<CedeoutVirtualCompanyEntity> companyEntityList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(companyQuery);
            StringBuilder shareRatioStr = new StringBuilder();
            for (CedeoutVirtualCompanyEntity virtualCompanyDTO: companyEntityList) {
                shareRatioStr.append(getCedeoutScaleStr(virtualCompanyDTO.getCedeoutScale()));
                shareRatioStr.append(",");
            }
            programmeDTO.setShareRatio(shareRatioStr.substring(0, shareRatioStr.length() - 1));
            String virtualName = cedeoutVirtualContractMapper.selectCedeoutVirtualContractByCode(programmeDTO.getVirtualCode()).getVirtualName();
            programmeDTO.setVirtualName(programmeDTO.getVirtualCode() + " " + virtualName);

            CedeoutLiabilityContractRelQuery query = new CedeoutLiabilityContractRelQuery();
            query.setProgrammeCode(programmeDTO.getProgrammeCode());
            List<CedeoutLiabilityContractRelEntity> relEntityList = liabilityContractRelMapper.selectCedeoutLiabilityContractRelList(query);
            programmeDTO.setProgrammeLiabilityContractRelDTOList(ReinsuObjectUtil.convertList(relEntityList, CedeoutLiabilityContractRelDTO.class));
        }
    	return dtoList;
    }

    /**
     * 新增再保分出方
     * 
     * @param cedeoutProgrammeDTO 再保分出方
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertCedeoutProgramme(CedeoutProgrammeDTO cedeoutProgrammeDTO) {
        int n = 0;
        try {
            CedeoutProgrammeEntity cedeoutProgrammeEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeDTO, CedeoutProgrammeEntity.class);
            cedeoutProgrammeEntity.setCreateBy(SecurityUtils.getUsername());
            cedeoutProgrammeEntity.setUpdateBy(SecurityUtils.getUsername());
            cedeoutProgrammeEntity.setCreateTime(DateUtils.getNowDate());
            cedeoutProgrammeEntity.setUpdateTime(DateUtils.getNowDate());
            cedeoutProgrammeEntity.setStatus(CedeoutEnums.状态_有效.getValue());
            String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
            cedeoutProgrammeEntity.setBatchNo(batchNo);
            cedeoutProgrammeEntity.setVersion(Long.valueOf(1));
            cedeoutProgrammeEntity.setIsDel(CedeoutEnums.未删除.getValue());
            String programmeCode = redisService.getUniqueCode(BasicDataEnums.RedisKeyModule.PROGRAMME);
            cedeoutProgrammeEntity.setProgrammeCode(programmeCode);

            //不可重复
            CedeoutProgrammeQuery query = new CedeoutProgrammeQuery();
            query.setProgrammeCode(programmeCode);
            List<CedeoutProgrammeEntity> list = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query);
            if(!CollectionUtils.isEmpty(list)){
                return -13;
            }
            //回溯方案时，校验业务发生区间字段必填
            if(cedeoutProgrammeDTO.getBackTrackStatus() == CedeoutEnums.是.getValue()){
                if(!StringUtils.isNotNull(cedeoutProgrammeDTO.getStartBusiOccurDate())
                        || !StringUtils.isNotNull(cedeoutProgrammeDTO.getEndBusiOccurDate())){
                    return -19;
                }
            }
            CedeoutProgrammeQuery query1 = new CedeoutProgrammeQuery();
            query1.setProgrammeName(cedeoutProgrammeDTO.getProgrammeName());
            List<CedeoutProgrammeEntity> list1 = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query1);
            if(!CollectionUtils.isEmpty(list1)){
                return -15;
            }
            // 如果选则毛费分保，则分保方式只能未成数分保 , 累计风险编码、是否累计置灰不可选择
            if(cedeoutProgrammeEntity.getCedeoutMode() == CedeoutEnums.分出模式_毛保费.getValue()){
                if(cedeoutProgrammeEntity.getCedeoutWay() != CedeoutEnums.分出方式_成数.getValue()){
                    return -14;
                }
                cedeoutProgrammeEntity.setAddupRiskName(null);
                cedeoutProgrammeEntity.setAddupRiskCode(null);
                cedeoutProgrammeEntity.setAddupAmountType(null);
            }

            // 校验再保方案必填字段  溢额层次数和分保方式联动：若分保方式为溢额分保和混合分保，溢额层次数必填 0 < x < 3。若为成数分保则溢额层=0。
            if(cedeoutProgrammeEntity.getCedeoutWay() != CedeoutEnums.分出方式_成数.getValue()){
                if(cedeoutProgrammeEntity.getExcessLevel() == null || cedeoutProgrammeEntity.getExcessLevel() < CedeoutEnums.溢额层次数_一层.getValue()){
                    return -1;
                }
                if(cedeoutProgrammeEntity.getCedeoutWay() == CedeoutEnums.分出方式_混合.getValue()){
                    cedeoutProgrammeEntity.setSelfScale(cedeoutProgrammeEntity.getSelfScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
                }else{
                    cedeoutProgrammeEntity.setSelfScale(null);
                }
            }else{
                if(cedeoutProgrammeEntity.getSelfScale() == null
                        || cedeoutProgrammeEntity.getSelfScale().compareTo(BigDecimal.ONE) < 0){
                    return -5;
                }
                cedeoutProgrammeEntity.setExcessLevel(0);
                cedeoutProgrammeEntity.setFirstExcessType(null);
                cedeoutProgrammeEntity.setFirstExcessValue(null);
                cedeoutProgrammeEntity.setSecondExcessType(null);
                cedeoutProgrammeEntity.setSecondExcessValue(null);
                cedeoutProgrammeEntity.setSelfScale(cedeoutProgrammeEntity.getSelfScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
            }


            if(cedeoutProgrammeEntity.getExcessLevel() > 0){
                // 如果溢额层次数 = 1, 那么溢额线类型必须为自留额  溢额层次数 = 2,溢额线类型=自留额的 数值一定要小于最大限额的数值
                if(cedeoutProgrammeEntity.getExcessLevel() == CedeoutEnums.溢额层次数_一层.getValue()){
                    if(cedeoutProgrammeEntity.getFirstExcessType() == null
                            || cedeoutProgrammeEntity.getFirstExcessType() != CedeoutEnums.溢额类型_自留额.getValue()
                            || cedeoutProgrammeEntity.getFirstExcessValue().compareTo(BigDecimal.ONE) < 0){
                        return -3;
                    }
                    cedeoutProgrammeEntity.setSecondExcessType(CedeoutEnums.溢额类型_最大限.getValue());
                    cedeoutProgrammeEntity.setSecondExcessValue(BigDecimal.valueOf(CedeoutEnums.溢额类型_最大额值.getValue()));
                }else if(cedeoutProgrammeEntity.getExcessLevel() == CedeoutEnums.溢额层次数_二层.getValue()){
                    if(cedeoutProgrammeEntity.getFirstExcessType() == CedeoutEnums.溢额类型_自留额.getValue()){
                        if(cedeoutProgrammeEntity.getFirstExcessValue().compareTo(cedeoutProgrammeEntity.getSecondExcessValue()) > 0){
                            return -4;
                        }
                    }
                    if(cedeoutProgrammeEntity.getSecondExcessType() == CedeoutEnums.溢额类型_自留额.getValue()){
                        if(cedeoutProgrammeEntity.getSecondExcessType().compareTo(cedeoutProgrammeEntity.getFirstExcessType()) > 0){
                            return -4;
                        }
                    }
                }else{
                    return -2;
                }
            }

            // 判断 费率佣金率设置 获取数值联动组装费率佣金率设置
            List<CedeoutProgrammeRateDTO> rateDTOList = cedeoutProgrammeDTO.getProgrammeRateDTOList();
            if(CollectionUtils.isEmpty(rateDTOList)){
                return -6; //费率佣金率设置必填
            }
            //如果是净费分保 则费率 佣金率 折扣率不能为空
            if(cedeoutProgrammeEntity.getCedeoutMode() == CedeoutEnums.分出模式_净保费.getValue()){
                boolean isCedeoutRateNull = rateDTOList.stream()
                        .anyMatch(entity ->  StringUtils.isEmpty(entity.getCedeoutRateCode()));
                boolean isCommissionRateNull = rateDTOList.stream()
                        .anyMatch(entity ->  StringUtils.isEmpty(entity.getCommissionRateCode()));
                if(isCedeoutRateNull || isCommissionRateNull){
                    return -16; //分出模式为净费分保, 则费率佣金率折扣率必填
                }
            }

            //查询 t_cedeout_virtual_company 虚拟合同再保公司关系表
            CedeoutVirtualCompanyQuery cedeoutVirtualCompanyQuery = new CedeoutVirtualCompanyQuery();
            cedeoutVirtualCompanyQuery.setVirtualCode(cedeoutProgrammeDTO.getVirtualCode());
            List<CedeoutVirtualCompanyEntity> virtualCompanyEntityList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(cedeoutVirtualCompanyQuery);
            if(CollectionUtils.isEmpty(virtualCompanyEntityList)){
                return -7; //费率佣金率设置入参错误
            }
            boolean flag = areFieldsEqual(rateDTOList,virtualCompanyEntityList,"companyCode");
            if(!flag){
                return -7; //费率佣金率设置入参错误
            }

            // 险种责任方案设置 可以设置多条 前端需增加新增按钮
            // 提供前端 险种编码查询list接口 查核心, 责任编码查询list接口 查再保, 根据险种和责任编码查询 原始合同接口 ( /reinsurance/contract/liability/getContractCodeList )
            // 原始合同编码会有多条 根据险种和责任编码和再保公司编码 去 t_cedeout_contract_liability 查再保合同编码列表
            List<CedeoutProgrammeLiabilityDTO> allLiabilityDTOList = cedeoutProgrammeDTO.getProgrammeLiabilityDTOList();
            if(CollectionUtils.isEmpty(allLiabilityDTOList)){
                return -8; //险种责任方案设置必填
            }
            //筛选出有效的数据
            List<CedeoutProgrammeLiabilityDTO> liabilityDTOList = allLiabilityDTOList.stream().filter(s->s.getStatus() == CedeoutEnums.状态_有效.getValue()).collect(Collectors.toList());

            if(!CollectionUtils.isEmpty(liabilityDTOList)){
                // 如果传入 liabilityDTOList.size() > 1 , 判断传入的时间是否有交集
                //根据险种和责任 分组， 判断每个组里面的时间是否有交集 如果有则return
                Map<String, List<CedeoutProgrammeLiabilityDTO>> stringListMap = liabilityDTOList.stream().collect(Collectors.groupingBy(cont -> cont.getRiskCode() + cont.getLiabilityCode()));
                for(String riskAndLiabilityCode : stringListMap.keySet()) {
                    List<CedeoutProgrammeLiabilityDTO> programmeLiabilityDTOList = stringListMap.get(riskAndLiabilityCode);
                    if(programmeLiabilityDTOList.size() > 1){
                        for (int i = 0; i < programmeLiabilityDTOList.size(); i++) {
                            CedeoutProgrammeLiabilityDTO time1 = programmeLiabilityDTOList.get(i);
                            for (int j = i + 1; j < programmeLiabilityDTOList.size(); j++) {
                                CedeoutProgrammeLiabilityDTO time2 = programmeLiabilityDTOList.get(j);
                                if (time1.getEndDate().after(time2.getStartDate()) && time2.getEndDate().after(time1.getStartDate())) {
                                    return -11; // 时间段重叠
                                }
                            }
                        }
                    }
                }

                /** 任何方案，同一缴费方式, 同一险种，同一责任，同一个毛费或者净费分保， 有效起止期不能有交集 */
                for (CedeoutProgrammeLiabilityDTO dto : liabilityDTOList) {
                    //判断险种责任是否分出 如果不分出 直接retuan
                    RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
                    riskLiabilityQuery.setRiskCode(dto.getRiskCode());
                    riskLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    riskLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    List<RiskLiabilityEntity> riskLiabilityEntityList = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
                    if(CollectionUtils.isEmpty(riskLiabilityEntityList) || riskLiabilityEntityList.get(0).getIsCedeOut() == CedeoutEnums.否.getValue()){
                        return -12;
                    }
                    /*CedeoutContractLiabilityQuery contractLiabilityQuery = new CedeoutContractLiabilityQuery();
                    contractLiabilityQuery.setRiskCode(dto.getRiskCode());
                    contractLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    contractLiabilityQuery.setStatus(0);
                    List<CedeoutContractLiabilityEntity> contractLiabilityList = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(contractLiabilityQuery);
                    if(CollectionUtils.isEmpty(contractLiabilityList)){
                        return -9; //没有匹配出原始合同编码
                    }*/
                    CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
                    cedeoutProgrammeLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    cedeoutProgrammeLiabilityQuery.setRiskCode(dto.getRiskCode());
                    cedeoutProgrammeLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    List<CedeoutProgrammeLiabilityEntity> liabilityEntityList = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(cedeoutProgrammeLiabilityQuery);
                    Date sDateDto = dto.getStartDate();
                    Date eDateDto = dto.getEndDate();
                    //判断时间不可相同 且 开始时间要小于结束时间
                    if(sDateDto.equals(eDateDto) || sDateDto.after(eDateDto)){
                        return -10;
                    }
                    //如果存在此险种责任  则时间不可重叠
                    if(!CollectionUtils.isEmpty(liabilityEntityList)){
                        for (CedeoutProgrammeLiabilityEntity liabilityEntity : liabilityEntityList) {
                            CedeoutProgrammeEntity entity = cedeoutProgrammeMapper.selectCedeoutProgrammeByCode(liabilityEntity.getProgrammeCode());
                            if(StringUtils.isNotNull(entity)){
                                if(entity.getPayIntv() != cedeoutProgrammeEntity.getPayIntv()){
                                    return -18;
                                }
                            }
                            Date sDate = liabilityEntity.getStartDate();
                            Date eDate = liabilityEntity.getEndDate();
                            //如果 sDateDto < eDate and eDateDto > sDate , 并且分出模式相同。 则返回 -11
                            if(sDateDto.before(eDate) && eDateDto.after(sDate)){
                                if(entity.getCedeoutMode() == cedeoutProgrammeEntity.getCedeoutMode()){
                                    return -11;
                                }
                            }
                        }
                    }
                }
            }

            List<CedeoutLiabilityContractRelDTO> relEntityList = cedeoutProgrammeDTO.getProgrammeLiabilityContractRelDTOList();
            if(CollectionUtils.isEmpty(relEntityList)){
                return -17; //再保合约设置必填
            }
            boolean isContractCodeFlag = relEntityList.stream()
                    .anyMatch(entity ->  StringUtils.isEmpty(entity.getContractCode()));
            if(isContractCodeFlag){
                return -17; //再保合约设置必填
            }

            //插入0 t_cedeout_programme 方案表
            cedeoutProgrammeEntity.setCedeoutCompanyNum(virtualCompanyEntityList.size()+1);
            if(cedeoutProgrammeEntity.getAddupRiskCode() != null){
                CedeoutLiabilityEntity entity = cedeoutLiabilityMapper.selectCedeoutLiabilityByCode(cedeoutProgrammeEntity.getAddupRiskCode());
                cedeoutProgrammeEntity.setAddupRiskName(entity.getAddupRiskName());
            }
            n = cedeoutProgrammeMapper.insertCedeoutProgramme(cedeoutProgrammeEntity);
            Long programmeId = cedeoutProgrammeEntity.getId(); //方案id


            // 提供前端一个接口 根据虚拟合同编码 查询 分保公司列表的接口  t_cedeout_virtual_company
            // 提供前端一个接口 查询 t_cedeout_rate_info 列表接口， 返回list 费率编号,分保佣金率编码,折扣率编码
            //循环便利组装数据 插入t_cedeout_programme_rate 方案费率表
            List<CedeoutProgrammeRateEntity> entityList = new ArrayList<>();
            for (CedeoutProgrammeRateDTO programmeRateDTO: rateDTOList) {
                CedeoutProgrammeRateEntity rateEntity = new CedeoutProgrammeRateEntity();
                rateEntity.setBatchNo(batchNo);
                rateEntity.setVersion(Long.valueOf(1));
                rateEntity.setCompanyCode(programmeRateDTO.getCompanyCode());
                rateEntity.setCompanyName(programmeRateDTO.getCompanyName());
                rateEntity.setVirtualCode(programmeRateDTO.getVirtualCode());
                rateEntity.setProgrammeId(programmeId);
                rateEntity.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
                rateEntity.setMinCedeoutAmount(programmeRateDTO.getMinCedeoutAmount());
                rateEntity.setMaxCedeoutAmount(programmeRateDTO.getMaxCedeoutAmount());
                rateEntity.setCedeoutRateCode(programmeRateDTO.getCedeoutRateCode());
                rateEntity.setCommissionRateCode(programmeRateDTO.getCommissionRateCode());
                rateEntity.setDisRateCode(programmeRateDTO.getDisRateCode());
                rateEntity.setStatus(CedeoutEnums.状态_有效.getValue());
                rateEntity.setIsDel(CedeoutEnums.未删除.getValue());
                rateEntity.setCreateBy(SecurityUtils.getUsername());
                rateEntity.setCreateTime(DateUtils.getNowDate());
                rateEntity.setUpdateBy(SecurityUtils.getUsername());
                rateEntity.setUpdateTime(DateUtils.getNowDate());
                entityList.add(rateEntity);
            }
            n = entityService.insertBatch(entityList);

            List<CedeoutProgrammeLiabilityEntity> liabilityEntityList = new ArrayList<>();
            for (CedeoutProgrammeLiabilityDTO liabilityDTO : allLiabilityDTOList) {
                StringBuilder contractCodeStr = new StringBuilder();
                CedeoutContractLiabilityQuery contractLiabilityQuery = new CedeoutContractLiabilityQuery();
                contractLiabilityQuery.setRiskCode(liabilityDTO.getRiskCode());
                contractLiabilityQuery.setLiabilityCode(liabilityDTO.getLiabilityCode());
                contractLiabilityQuery.setStatus(0);
                List<CedeoutContractLiabilityEntity> contractLiabilityList = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(contractLiabilityQuery);
                if(!CollectionUtils.isEmpty(contractLiabilityList)){
                    for (CedeoutContractLiabilityEntity contractLiabilityEntity : contractLiabilityList) {
                        contractCodeStr.append(contractLiabilityEntity.getContractCode()).append(",");
                    }
                }
                CedeoutProgrammeLiabilityEntity liabilityEntity = new CedeoutProgrammeLiabilityEntity();
                liabilityEntity.setBatchNo(batchNo);
                liabilityEntity.setVersion(Long.valueOf(1));
                liabilityEntity.setVirtualCode(liabilityDTO.getVirtualCode());
                liabilityEntity.setProgrammeId(programmeId);
                liabilityEntity.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
                liabilityEntity.setRiskCode(liabilityDTO.getRiskCode());
                liabilityEntity.setRiskName(liabilityDTO.getRiskName());
                liabilityEntity.setLiabilityCode(liabilityDTO.getLiabilityCode());
                liabilityEntity.setLiabilityName(liabilityDTO.getLiabilityName());
                liabilityEntity.setStartDate(liabilityDTO.getStartDate());
                liabilityEntity.setEndDate(liabilityDTO.getEndDate());
                liabilityEntity.setMateDateColumn(liabilityDTO.getMateDateColumn());
                liabilityEntity.setContractCode(contractCodeStr.substring(0, contractCodeStr.length() - 1));
                liabilityEntity.setStatus(StringUtils.isNotNull(liabilityDTO.getStatus()) ? liabilityDTO.getStatus() : CedeoutEnums.状态_有效.getValue());
                liabilityEntity.setIsDel(CedeoutEnums.未删除.getValue());
                liabilityEntity.setCreateBy(SecurityUtils.getUsername());
                liabilityEntity.setCreateTime(DateUtils.getNowDate());
                liabilityEntity.setUpdateBy(SecurityUtils.getUsername());
                liabilityEntity.setUpdateTime(DateUtils.getNowDate());
                liabilityEntityList.add(liabilityEntity);
            }
            // 插入 t_cedeout_programme_liability 方案险种责任表
            n = entityService.insertBatch(liabilityEntityList);
            //返回方案编码
            cedeoutProgrammeDTO.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());

            //插入险种责任 合同 关联关系表
            List<CedeoutLiabilityContractRelEntity> contractRelEntityList = new ArrayList<>();
            for (CedeoutLiabilityContractRelDTO liabilityContractRelDTO : relEntityList) {
                CedeoutLiabilityContractRelEntity contractRelEntity = new CedeoutLiabilityContractRelEntity();
                contractRelEntity.setProgrammeCode(programmeCode);
                contractRelEntity.setProgrammeName(cedeoutProgrammeDTO.getProgrammeName());
                contractRelEntity.setCompanyCode(liabilityContractRelDTO.getCompanyCode());
                contractRelEntity.setCompanyName(liabilityContractRelDTO.getCompanyName());
                contractRelEntity.setRiskCode(liabilityContractRelDTO.getRiskCode());
                contractRelEntity.setRiskName(liabilityContractRelDTO.getRiskName());
                contractRelEntity.setLiabilityCode(liabilityContractRelDTO.getLiabilityCode());
                contractRelEntity.setLiabilityName(liabilityContractRelDTO.getLiabilityName());
                CedeoutContractEntity contractEntity = cedeoutContractMapper.selectCedeoutContractByCode(liabilityContractRelDTO.getContractCode());
                if(contractEntity.getContractType() == CedeoutEnums.合同类型_主合同.getValue()){
                    contractRelEntity.setContractCode(contractEntity.getContractCode());
                    contractRelEntity.setContractName(contractEntity.getContractName());
                    contractRelEntity.setMainContractCode(contractEntity.getContractCode());
                    contractRelEntity.setMainContractName(contractEntity.getContractName());
                }else{
                    contractRelEntity.setMainContractCode(contractEntity.getMainContractCode());
                    CedeoutContractEntity contractEntity1 = cedeoutContractMapper.selectCedeoutContractByCode(contractEntity.getMainContractCode());
                    contractRelEntity.setContractCode(contractEntity.getContractCode());
                    contractRelEntity.setContractName(contractEntity.getContractName());
                    contractRelEntity.setMainContractCode(contractEntity1.getContractCode());
                    contractRelEntity.setMainContractName(contractEntity1.getContractName());
                }
                contractRelEntity.setStatus(CedeoutEnums.状态_有效.getValue());
                contractRelEntity.setIsDel(CedeoutEnums.未删除.getValue());
                contractRelEntity.setCreateBy(SecurityUtils.getUsername());
                contractRelEntity.setCreateTime(DateUtils.getNowDate());
                contractRelEntity.setUpdateBy(SecurityUtils.getUsername());
                contractRelEntity.setUpdateTime(DateUtils.getNowDate());
                contractRelEntityList.add(contractRelEntity);
            }
            n = entityService.insertBatch(contractRelEntityList);
        }catch (Exception e){
            e.printStackTrace();
        }
        return n;
    }

    public static boolean areFieldsEqual(List<CedeoutProgrammeRateDTO> list1, List<CedeoutVirtualCompanyEntity> list2, String fieldName) {
        if (list1.size() != list2.size()) {
            return false;
        }
        return IntStream.range(0, list1.size())
                .allMatch(i -> {
                    try {
                        var field1 = list1.get(i).getClass().getDeclaredField(fieldName);
                        field1.setAccessible(true);
                        var value1 = field1.get(list1.get(i));

                        var field2 = list2.get(i).getClass().getDeclaredField(fieldName);
                        field2.setAccessible(true);
                        var value2 = field2.get(list2.get(i));
                        return Objects.equals(value1, value2);
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    /**
     * 修改再保分出方
     * 
     * @param cedeoutProgrammeDTO 再保分出方
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCedeoutProgramme(CedeoutProgrammeDTO cedeoutProgrammeDTO) {
        int n = 0 ;
        try {
            String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
            if(cedeoutProgrammeDTO.getId() == null){
                return -20;
            }

            CedeoutProgrammeEntity programmeEntity = cedeoutProgrammeMapper.selectCedeoutProgrammeById(cedeoutProgrammeDTO.getId());
            //方案名称不可重复
            if(!cedeoutProgrammeDTO.getProgrammeName().equals(programmeEntity.getProgrammeName())){
                CedeoutProgrammeQuery query1 = new CedeoutProgrammeQuery();
                query1.setProgrammeName(cedeoutProgrammeDTO.getProgrammeName());
                List<CedeoutProgrammeEntity> list1 = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query1);
                if(!CollectionUtils.isEmpty(list1)){
                    return -15;
                }
            }
            //回溯方案时，校验业务发生区间字段必填
            if(cedeoutProgrammeDTO.getBackTrackStatus() == CedeoutEnums.是.getValue()){
                if(!StringUtils.isNotNull(cedeoutProgrammeDTO.getStartBusiOccurDate())
                        || !StringUtils.isNotNull(cedeoutProgrammeDTO.getEndBusiOccurDate())){
                    return -19;
                }
            }else{
                cedeoutProgrammeDTO.setStartBusiOccurDate(null);
                cedeoutProgrammeDTO.setEndBusiOccurDate(null);
            }

            CedeoutProgrammeEntity cedeoutProgrammeEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeDTO, CedeoutProgrammeEntity.class);
            cedeoutProgrammeEntity.setUpdateBy(SecurityUtils.getUsername());
            cedeoutProgrammeEntity.setUpdateTime(DateUtils.getNowDate());
            // 如果选则毛费分保，则分保方式只能未成数分保
            if(cedeoutProgrammeEntity.getCedeoutMode() == CedeoutEnums.分出模式_毛保费.getValue()){
                if(cedeoutProgrammeEntity.getCedeoutWay() != CedeoutEnums.分出方式_成数.getValue()){
                    return -14;
                }
                cedeoutProgrammeEntity.setAddupRiskCode(null);
                cedeoutProgrammeEntity.setAddupRiskName(null);
                cedeoutProgrammeEntity.setAddupAmountType(null);
            }
            // 校验再保方案必填字段  溢额层次数和分保方式联动：若分保方式为溢额分保和混合分保，溢额层次数必填 0 < x < 3。若为成数分保则溢额层=0。
            if(cedeoutProgrammeEntity.getCedeoutWay() != CedeoutEnums.分出方式_成数.getValue()){
                if(cedeoutProgrammeEntity.getExcessLevel() == null || cedeoutProgrammeEntity.getExcessLevel() < CedeoutEnums.溢额层次数_一层.getValue()){
                    return -1;
                }
                if(cedeoutProgrammeEntity.getCedeoutWay() == CedeoutEnums.分出方式_混合.getValue()){
                    cedeoutProgrammeEntity.setSelfScale(cedeoutProgrammeEntity.getSelfScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
                }else{
                    cedeoutProgrammeEntity.setSelfScale(null);
                }
            }else{
                if(cedeoutProgrammeEntity.getSelfScale() == null
                        || cedeoutProgrammeEntity.getSelfScale().compareTo(BigDecimal.ONE) < 0){
                    return -5;
                }
                cedeoutProgrammeEntity.setExcessLevel(0);
                cedeoutProgrammeEntity.setFirstExcessType(null);
                cedeoutProgrammeEntity.setFirstExcessValue(null);
                cedeoutProgrammeEntity.setSecondExcessType(null);
                cedeoutProgrammeEntity.setSecondExcessValue(null);
                cedeoutProgrammeEntity.setSelfScale(cedeoutProgrammeEntity.getSelfScale().divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP));
            }

            if(cedeoutProgrammeEntity.getExcessLevel() > 0){
                // 如果溢额层次数 = 1, 那么溢额线类型必须为自留额  溢额层次数 = 2,溢额线类型=自留额的 数值一定要小于最大限额的数值
                if(cedeoutProgrammeEntity.getExcessLevel() == CedeoutEnums.溢额层次数_一层.getValue()){
                    if(cedeoutProgrammeEntity.getFirstExcessType() == null
                            || cedeoutProgrammeEntity.getFirstExcessType() != CedeoutEnums.溢额类型_自留额.getValue()
                            || cedeoutProgrammeEntity.getFirstExcessValue().compareTo(BigDecimal.ONE) < 0){
                        return -3;
                    }
                    cedeoutProgrammeEntity.setSecondExcessType(CedeoutEnums.溢额类型_最大限.getValue());
                    cedeoutProgrammeEntity.setSecondExcessValue(BigDecimal.valueOf(CedeoutEnums.溢额类型_最大额值.getValue()));
                }else if(cedeoutProgrammeEntity.getExcessLevel() == CedeoutEnums.溢额层次数_二层.getValue()){
                    if(cedeoutProgrammeEntity.getFirstExcessType() == CedeoutEnums.溢额类型_自留额.getValue()){
                        if(cedeoutProgrammeEntity.getFirstExcessValue().compareTo(cedeoutProgrammeEntity.getSecondExcessValue()) > 0){
                            return -4;
                        }
                    }
                    if(cedeoutProgrammeEntity.getSecondExcessType() == CedeoutEnums.溢额类型_自留额.getValue()){
                        if(cedeoutProgrammeEntity.getSecondExcessType().compareTo(cedeoutProgrammeEntity.getFirstExcessType()) > 0){
                            return -4;
                        }
                    }
                }else{
                    return -2;
                }
            }

            // 判断 费率佣金率设置 获取数值联动组装费率佣金率设置
            List<CedeoutProgrammeRateDTO> rateDTOList = cedeoutProgrammeDTO.getProgrammeRateDTOList();
            if(CollectionUtils.isEmpty(rateDTOList)){
                return -6; //费率佣金率设置必填
            }
            //如果是净费分保 则费率 佣金率 折扣率不能为空
            if(cedeoutProgrammeEntity.getCedeoutMode() == CedeoutEnums.分出模式_净保费.getValue()){
                boolean isCedeoutRateNull = rateDTOList.stream()
                        .anyMatch(entity ->  StringUtils.isEmpty(entity.getCedeoutRateCode()));
                boolean isCommissionRateNull = rateDTOList.stream()
                        .anyMatch(entity ->  StringUtils.isEmpty(entity.getCommissionRateCode()));
                if(isCedeoutRateNull || isCommissionRateNull){
                    return -16; //分出模式为净费分保, 则费率佣金率折扣率必填
                }
            }
            CedeoutVirtualCompanyQuery cedeoutVirtualCompanyQuery = new CedeoutVirtualCompanyQuery();
            cedeoutVirtualCompanyQuery.setVirtualCode(cedeoutProgrammeDTO.getVirtualCode());
            List<CedeoutVirtualCompanyEntity> virtualCompanyEntityList = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(cedeoutVirtualCompanyQuery);
            if(CollectionUtils.isEmpty(virtualCompanyEntityList)){
                return -7; //费率佣金率设置入参错误
            }
            boolean flag = areFieldsEqual(rateDTOList,virtualCompanyEntityList,"companyCode");
            if(!flag){
                return -7; //费率佣金率设置入参错误
            }

            // 险种责任方案设置 可以设置多条 前端需增加新增按钮
            // 提供前端 险种编码查询list接口 查核心, 责任编码查询list接口 查再保, 根据险种和责任编码查询 原始合同接口 ( /reinsurance/contract/liability/getContractCodeList )
            // 原始合同编码会有多条 根据险种和责任编码和再保公司编码 去 t_cedeout_contract_liability 查再保合同编码列表
            List<CedeoutProgrammeLiabilityDTO> allLiabilityDTOList = cedeoutProgrammeDTO.getProgrammeLiabilityDTOList();
            if(CollectionUtils.isEmpty(allLiabilityDTOList)){
                return -8; //险种责任方案设置必填
            }

            List<CedeoutLiabilityContractRelDTO> relEntityList = cedeoutProgrammeDTO.getProgrammeLiabilityContractRelDTOList();
            if(CollectionUtils.isEmpty(relEntityList)){
                return -17; //再保合约设置必填
            }
            boolean isContractCodeFlag = relEntityList.stream()
                    .anyMatch(entity ->  StringUtils.isEmpty(entity.getContractCode()));
            if(isContractCodeFlag){
                return -17; //再保合约设置必填
            }
            //筛选出有效的数据
            List<CedeoutProgrammeLiabilityDTO> liabilityDTOList = allLiabilityDTOList.stream().filter(s->s.getStatus() == CedeoutEnums.状态_有效.getValue()).collect(Collectors.toList());
            if(!CollectionUtils.isEmpty(liabilityDTOList)){

                // 如果传入 liabilityDTOList.size() > 1 , 判断传入的时间是否有交集
                //根据险种和责任 分组， 判断每个组里面的时间是否有交集 如果有则return
                Map<String, List<CedeoutProgrammeLiabilityDTO>> stringListMap = liabilityDTOList.stream().collect(Collectors.groupingBy(cont -> cont.getRiskCode() + cont.getLiabilityCode()));
                for(String riskAndLiabilityCode : stringListMap.keySet()) {
                    List<CedeoutProgrammeLiabilityDTO> programmeLiabilityDTOList = stringListMap.get(riskAndLiabilityCode);
                    if(programmeLiabilityDTOList.size() > 1){
                        for (int i = 0; i < programmeLiabilityDTOList.size(); i++) {
                            CedeoutProgrammeLiabilityDTO time1 = programmeLiabilityDTOList.get(i);
                            for (int j = i + 1; j < programmeLiabilityDTOList.size(); j++) {
                                CedeoutProgrammeLiabilityDTO time2 = programmeLiabilityDTOList.get(j);
                                if (time1.getEndDate().after(time2.getStartDate()) && time2.getEndDate().after(time1.getStartDate())) {
                                    return -11; // 时间段重叠
                                }
                            }
                        }
                    }
                }

                // 任何方案同一险种同一责任 有效起止期不能有交接
                for (CedeoutProgrammeLiabilityDTO dto : liabilityDTOList) {
                    //判断险种责任是否分出 如果不分出 直接retuan
                    RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
                    riskLiabilityQuery.setRiskCode(dto.getRiskCode());
                    riskLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    riskLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    List<RiskLiabilityEntity> riskLiabilityEntityList = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
                    if(CollectionUtils.isEmpty(riskLiabilityEntityList) || riskLiabilityEntityList.get(0).getIsCedeOut() == CedeoutEnums.否.getValue()){
                        return -12;
                    }
                   /* CedeoutContractLiabilityQuery contractLiabilityQuery = new CedeoutContractLiabilityQuery();
                    contractLiabilityQuery.setRiskCode(dto.getRiskCode());
                    contractLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    contractLiabilityQuery.setStatus(0);
                    List<CedeoutContractLiabilityEntity> contractLiabilityList = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(contractLiabilityQuery);
                    if(CollectionUtils.isEmpty(contractLiabilityList)){
                        return -9; //没有匹配出原始合同编码
                    }*/
                    //获取该方案的险种责任id， 查询的时候排除掉
                    CedeoutProgrammeLiabilityQuery liabilityQuery = new CedeoutProgrammeLiabilityQuery();
                    liabilityQuery.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
                    List<CedeoutProgrammeLiabilityEntity> entityList = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(liabilityQuery);
                    List<Long> liabilityIds = new ArrayList<>();
                    entityList.forEach( f -> liabilityIds.add(f.getId()));

                    CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
                    cedeoutProgrammeLiabilityQuery.setLiabilityCode(dto.getLiabilityCode());
                    cedeoutProgrammeLiabilityQuery.setRiskCode(dto.getRiskCode());
                    cedeoutProgrammeLiabilityQuery.setLiabilityIds(liabilityIds);
                    cedeoutProgrammeLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
                    List<CedeoutProgrammeLiabilityEntity> liabilityEntityList = cedeoutProgrammeLiabilityMapper.selectProgrammeLiabilityList(cedeoutProgrammeLiabilityQuery);
                    Date sDateDto = dto.getStartDate();
                    Date eDateDto = dto.getEndDate();
                    //判断时间不可相同 且 开始时间要小于结束时间
                    if(sDateDto.equals(eDateDto) || sDateDto.after(eDateDto)){
                        return -10;
                    }
                    if(!CollectionUtils.isEmpty(liabilityEntityList)){
                        for (CedeoutProgrammeLiabilityEntity liabilityEntity : liabilityEntityList) {
                            CedeoutProgrammeEntity entity = cedeoutProgrammeMapper.selectCedeoutProgrammeByCode(liabilityEntity.getProgrammeCode());
                            if(StringUtils.isNotNull(entity)){
                                if(entity.getPayIntv() != cedeoutProgrammeEntity.getPayIntv()){
                                    return -18;
                                }
                            }
                            Date sDate = liabilityEntity.getStartDate();
                            Date eDate = liabilityEntity.getEndDate();
                            //如果 sDateDto < eDate, 并且 eDateDto > sDate 则返回 -11
                            if(sDateDto.before(eDate) && eDateDto.after(sDate)){
                                if(entity.getCedeoutMode() == cedeoutProgrammeEntity.getCedeoutMode()){
                                    return -11;
                                }
                            }
                        }
                    }
                }
            }

            //删除 t_cedeout_programme_liability 数据
            cedeoutProgrammeLiabilityMapper.deleteCedeoutProgrammeLiabilityProgrammeCode(cedeoutProgrammeDTO.getProgrammeCode());
            //删除 t_cedeout_programme_rate 数据
            cedeoutProgrammeRateMapper.deleteCedeoutProgrammeRateByProgrammeCode(cedeoutProgrammeDTO.getProgrammeCode());
            //删除 t_cedeout_liability_contract_rel 再保合约设置数据
            liabilityContractRelMapper.deleteCedeoutLiabilityContractRelByProgrammeCode(cedeoutProgrammeDTO.getProgrammeCode());

            //修改 t_cedeout_programme 方案表
            if(cedeoutProgrammeEntity.getAddupRiskCode() != null){
                CedeoutLiabilityEntity entity = cedeoutLiabilityMapper.selectCedeoutLiabilityByCode(cedeoutProgrammeEntity.getAddupRiskCode());
                cedeoutProgrammeEntity.setAddupRiskName(entity.getAddupRiskName());
            }
            cedeoutProgrammeEntity.setCedeoutCompanyNum(rateDTOList.size()+1);
            n = cedeoutProgrammeMapper.updateCedeoutProgramme(cedeoutProgrammeEntity);
            Long programmeId = cedeoutProgrammeEntity.getId(); //方案id

            // 提供前端一个接口 根据虚拟合同编码 查询 分保公司列表的接口  t_cedeout_virtual_company
            // 提供前端一个接口 查询 t_cedeout_rate_info 列表接口， 返回list 费率编号,分保佣金率编码,折扣率编码
            //循环便利组装数据 插入t_cedeout_programme_rate 方案费率表
            List<CedeoutProgrammeRateEntity> entityList = new ArrayList<>();
            for (CedeoutProgrammeRateDTO programmeRateDTO: rateDTOList) {
                CedeoutProgrammeRateEntity rateEntity = new CedeoutProgrammeRateEntity();
                rateEntity.setBatchNo(batchNo);
                rateEntity.setVersion(Long.valueOf(1));
                rateEntity.setCompanyCode(programmeRateDTO.getCompanyCode());
                rateEntity.setCompanyName(programmeRateDTO.getCompanyName());
                rateEntity.setVirtualCode(programmeRateDTO.getVirtualCode());
                rateEntity.setProgrammeId(programmeId);
                rateEntity.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
                rateEntity.setMinCedeoutAmount(programmeRateDTO.getMinCedeoutAmount());
                rateEntity.setMaxCedeoutAmount(programmeRateDTO.getMaxCedeoutAmount());
                rateEntity.setCedeoutRateCode(programmeRateDTO.getCedeoutRateCode());
                rateEntity.setCommissionRateCode(programmeRateDTO.getCommissionRateCode());
                rateEntity.setDisRateCode(programmeRateDTO.getDisRateCode());
                rateEntity.setStatus(CedeoutEnums.状态_有效.getValue());
                rateEntity.setIsDel(CedeoutEnums.未删除.getValue());
                rateEntity.setCreateBy(SecurityUtils.getUsername());
                rateEntity.setCreateTime(DateUtils.getNowDate());
                rateEntity.setUpdateBy(SecurityUtils.getUsername());
                rateEntity.setUpdateTime(DateUtils.getNowDate());
                entityList.add(rateEntity);
            }
            n = entityService.insertBatch(entityList);

            List<CedeoutProgrammeLiabilityEntity> liabilityEntityList = new ArrayList<>();
            for (CedeoutProgrammeLiabilityDTO liabilityDTO : allLiabilityDTOList) {
                StringBuilder contractCodeStr = new StringBuilder();
                CedeoutContractLiabilityQuery contractLiabilityQuery = new CedeoutContractLiabilityQuery();
                contractLiabilityQuery.setRiskCode(liabilityDTO.getRiskCode());
                contractLiabilityQuery.setLiabilityCode(liabilityDTO.getLiabilityCode());
                contractLiabilityQuery.setStatus(0);
                List<CedeoutContractLiabilityEntity> contractLiabilityList = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(contractLiabilityQuery);
                if(!CollectionUtils.isEmpty(contractLiabilityList)){
                    for (CedeoutContractLiabilityEntity contractLiabilityEntity : contractLiabilityList) {
                        contractCodeStr.append(contractLiabilityEntity.getContractCode()).append(",");
                    }
                }
                CedeoutProgrammeLiabilityEntity liabilityEntity = new CedeoutProgrammeLiabilityEntity();
                liabilityEntity.setBatchNo(batchNo);
                liabilityEntity.setVersion(Long.valueOf(1));
                liabilityEntity.setVirtualCode(liabilityDTO.getVirtualCode());
                liabilityEntity.setProgrammeId(programmeId);
                liabilityEntity.setProgrammeCode(cedeoutProgrammeEntity.getProgrammeCode());
                liabilityEntity.setRiskCode(liabilityDTO.getRiskCode());
                liabilityEntity.setRiskName(liabilityDTO.getRiskName());
                liabilityEntity.setLiabilityCode(liabilityDTO.getLiabilityCode());
                liabilityEntity.setLiabilityName(liabilityDTO.getLiabilityName());
                liabilityEntity.setStartDate(liabilityDTO.getStartDate());
                liabilityEntity.setEndDate(liabilityDTO.getEndDate());
                liabilityEntity.setMateDateColumn(liabilityDTO.getMateDateColumn());
                liabilityEntity.setContractCode(contractCodeStr.substring(0, contractCodeStr.length() - 1));
                liabilityEntity.setStatus(StringUtils.isNotNull(liabilityDTO.getStatus()) ? liabilityDTO.getStatus() : CedeoutEnums.状态_有效.getValue());
                liabilityEntity.setIsDel(CedeoutEnums.未删除.getValue());
                liabilityEntity.setCreateBy(SecurityUtils.getUsername());
                liabilityEntity.setCreateTime(DateUtils.getNowDate());
                liabilityEntity.setUpdateBy(SecurityUtils.getUsername());
                liabilityEntity.setUpdateTime(DateUtils.getNowDate());
                liabilityEntityList.add(liabilityEntity);
            }
            // 插入 t_cedeout_programme_liability 方案险种责任表
            n = entityService.insertBatch(liabilityEntityList);


            //插入险种责任 合同 关联关系表
            List<CedeoutLiabilityContractRelEntity> contractRelEntityList = new ArrayList<>();
            for (CedeoutLiabilityContractRelDTO liabilityContractRelDTO : relEntityList) {
                CedeoutLiabilityContractRelEntity contractRelEntity = new CedeoutLiabilityContractRelEntity();
                contractRelEntity.setProgrammeCode(cedeoutProgrammeDTO.getProgrammeCode());
                contractRelEntity.setProgrammeName(cedeoutProgrammeDTO.getProgrammeName());
                contractRelEntity.setCompanyCode(liabilityContractRelDTO.getCompanyCode());
                contractRelEntity.setCompanyName(liabilityContractRelDTO.getCompanyName());
                contractRelEntity.setRiskCode(liabilityContractRelDTO.getRiskCode());
                contractRelEntity.setRiskName(liabilityContractRelDTO.getRiskName());
                contractRelEntity.setLiabilityCode(liabilityContractRelDTO.getLiabilityCode());
                contractRelEntity.setLiabilityName(liabilityContractRelDTO.getLiabilityName());
                contractRelEntity.setContractCode(liabilityContractRelDTO.getContractCode());
                contractRelEntity.setContractName(liabilityContractRelDTO.getContractName());
                CedeoutContractEntity contractEntity = cedeoutContractMapper.selectCedeoutContractByCode(liabilityContractRelDTO.getContractCode());
                if(contractEntity.getContractType() == CedeoutEnums.合同类型_主合同.getValue()){
                    contractRelEntity.setContractCode(contractEntity.getContractCode());
                    contractRelEntity.setContractName(contractEntity.getContractName());
                    contractRelEntity.setMainContractCode(contractEntity.getContractCode());
                    contractRelEntity.setMainContractName(contractEntity.getContractName());
                }else{
                    contractRelEntity.setMainContractCode(contractEntity.getMainContractCode());
                    CedeoutContractEntity contractEntity1 = cedeoutContractMapper.selectCedeoutContractByCode(contractEntity.getMainContractCode());
                    contractRelEntity.setContractCode(contractEntity.getContractCode());
                    contractRelEntity.setContractName(contractEntity.getContractName());
                    contractRelEntity.setMainContractCode(contractEntity1.getContractCode());
                    contractRelEntity.setMainContractName(contractEntity1.getContractName());
                }
                contractRelEntity.setStatus(CedeoutEnums.状态_有效.getValue());
                contractRelEntity.setIsDel(CedeoutEnums.未删除.getValue());
                contractRelEntity.setCreateBy(SecurityUtils.getUsername());
                contractRelEntity.setCreateTime(DateUtils.getNowDate());
                contractRelEntity.setUpdateBy(SecurityUtils.getUsername());
                contractRelEntity.setUpdateTime(DateUtils.getNowDate());
                contractRelEntityList.add(contractRelEntity);
            }
            n = entityService.insertBatch(contractRelEntityList);
        }catch (Exception e){
            e.printStackTrace();
        }
        return n;
    }

    /**
     * 批量删除再保分出方
     * 
     * @param ids 需要删除的再保分出方主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeByIds(Long[] ids)
    {
        return cedeoutProgrammeMapper.deleteCedeoutProgrammeByIds(ids);
    }

    /**
     * 删除再保分出方信息
     * 
     * @param id 再保分出方主键
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeById(Long id) {
        //todo 判断是否可以删除
        return -1;
        //return cedeoutProgrammeMapper.updateCedeoutProgrammeById(id);
    }
    
    /**
     * 查询再保分出方申请表
     * 
     * @param id 再保分出方申请表主键
     * @return 再保分出方申请表
     */
    @Override
    public CedeoutProgrammeApplyDTO selectCedeoutProgrammeApplyById(Long id)
    {
    	CedeoutProgrammeApplyEntity cedeoutProgrammeApplyEntity = cedeoutProgrammeApplyMapper.selectCedeoutProgrammeApplyById(id);
        return ReinsuObjectUtil.convertModel(cedeoutProgrammeApplyEntity, CedeoutProgrammeApplyDTO.class);
    }

    /**
     * 查询再保分出方申请表列表
     * 
     * @param cedeoutProgrammeApplyQuery 再保分出方申请表
     * @return 再保分出方申请表
     */
    @Override
    public List<CedeoutProgrammeApplyDTO> selectCedeoutProgrammeApplyList(CedeoutProgrammeApplyQuery cedeoutProgrammeApplyQuery)
    {
    	List<CedeoutProgrammeApplyEntity> cedeoutProgrammeApplyEntitys = cedeoutProgrammeApplyMapper.selectCedeoutProgrammeApplyList(cedeoutProgrammeApplyQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeApplyEntitys, CedeoutProgrammeApplyDTO.class);
    }

    /**
     * 新增再保分出方申请表
     * 
     * @param cedeoutProgrammeApplyDTO 再保分出方申请表
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeApply(CedeoutProgrammeApplyDTO cedeoutProgrammeApplyDTO)
    {
    	CedeoutProgrammeApplyEntity cedeoutProgrammeApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeApplyDTO, CedeoutProgrammeApplyEntity.class);
    	if(cedeoutProgrammeApplyEntity.getCreateTime() == null) {
    		cedeoutProgrammeApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutProgrammeApplyMapper.insertCedeoutProgrammeApply(cedeoutProgrammeApplyEntity);
    }

    /**
     * 修改再保分出方申请表
     * 
     * @param cedeoutProgrammeApplyDTO 再保分出方申请表
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeApply(CedeoutProgrammeApplyDTO cedeoutProgrammeApplyDTO)
    {
    	CedeoutProgrammeApplyEntity cedeoutProgrammeApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeApplyDTO, CedeoutProgrammeApplyEntity.class);
    	if(cedeoutProgrammeApplyEntity.getUpdateTime() == null) {
    		cedeoutProgrammeApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutProgrammeApplyMapper.updateCedeoutProgrammeApply(cedeoutProgrammeApplyEntity);
    }

    /**
     * 批量删除再保分出方申请表
     * 
     * @param ids 需要删除的再保分出方申请表主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeApplyByIds(Long[] ids)
    {
        return cedeoutProgrammeApplyMapper.deleteCedeoutProgrammeApplyByIds(ids);
    }

    /**
     * 删除再保分出方申请表信息
     * 
     * @param id 再保分出方申请表主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeApplyById(Long id)
    {
        return cedeoutProgrammeApplyMapper.deleteCedeoutProgrammeApplyById(id);
    }
    
    /**
     * 查询再保分出方案轨迹
     * 
     * @param trackId 再保分出方案轨迹主键
     * @return 再保分出方案轨迹
     */
    @Override
    public CedeoutProgrammeTrackDTO selectCedeoutProgrammeTrackByTrackId(Long trackId)
    {
    	CedeoutProgrammeTrackEntity cedeoutProgrammeTrackEntity = cedeoutProgrammeTrackMapper.selectCedeoutProgrammeTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(cedeoutProgrammeTrackEntity, CedeoutProgrammeTrackDTO.class);
    }

    /**
     * 查询再保分出方申请表列表
     * 
     * @param cedeoutProgrammeTrackQuery 再保分出方申请表
     * @return 再保分出方申请表
     */
    @Override
    public List<CedeoutProgrammeTrackDTO> selectCedeoutProgrammeTrackList(CedeoutProgrammeTrackQuery cedeoutProgrammeTrackQuery)
    {
    	List<CedeoutProgrammeTrackEntity> cedeoutProgrammeTrackEntitys = cedeoutProgrammeTrackMapper.selectCedeoutProgrammeTrackList(cedeoutProgrammeTrackQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeTrackEntitys, CedeoutProgrammeTrackDTO.class);
    }

    /**
     * 新增再保分出方申请表
     * 
     * @param cedeoutProgrammeTrackDTO 再保分出方申请表
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeTrack(CedeoutProgrammeTrackDTO cedeoutProgrammeTrackDTO)
    {
    	CedeoutProgrammeTrackEntity cedeoutProgrammeTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeTrackDTO, CedeoutProgrammeTrackEntity.class);
    	if(cedeoutProgrammeTrackEntity.getCreateTime() == null) {
    		cedeoutProgrammeTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutProgrammeTrackMapper.insertCedeoutProgrammeTrack(cedeoutProgrammeTrackEntity);
    }

    /**
     * 修改再保分出方申请表
     * 
     * @param cedeoutProgrammeTrackDTO 再保分出方申请表
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeTrack(CedeoutProgrammeTrackDTO cedeoutProgrammeTrackDTO)
    {
    	CedeoutProgrammeTrackEntity cedeoutProgrammeTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeTrackDTO, CedeoutProgrammeTrackEntity.class);
    	if(cedeoutProgrammeTrackEntity.getUpdateTime() == null) {
    		cedeoutProgrammeTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutProgrammeTrackMapper.updateCedeoutProgrammeTrack(cedeoutProgrammeTrackEntity);
    }

    /**
     * 批量删除再保分出方案轨迹
     * 
     * @param trackIds 需要删除的再保分出方案轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutProgrammeTrackMapper.deleteCedeoutProgrammeTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保分出方案轨迹信息
     * 
     * @param trackId 再保分出方案轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeTrackByTrackId(Long trackId)
    {
        return cedeoutProgrammeTrackMapper.deleteCedeoutProgrammeTrackByTrackId(trackId);
    }
    
    /**
     * 查询再保分出方案责任申请
     * 
     * @param id 再保分出方案责任申请主键
     * @return 再保分出方案责任申请
     */
    @Override
    public CedeoutProgrammeLiabilityApplyDTO selectCedeoutProgrammeLiabilityApplyById(Long id)
    {
    	
    	CedeoutProgrammeLiabilityApplyEntity cedeoutProgrammeLiabilityApplyEntity = cedeoutProgrammeLiabilityApplyMapper.selectCedeoutProgrammeLiabilityApplyById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityApplyEntity, CedeoutProgrammeLiabilityApplyDTO.class);
    }

    /**
     * 查询再保分出方案责任申请列表
     * 
     * @param cedeoutProgrammeLiabilityApplyQuery 再保分出方案责任申请
     * @return 再保分出方案责任申请
     */
    @Override
    public List<CedeoutProgrammeLiabilityApplyDTO> selectCedeoutProgrammeLiabilityApplyList(CedeoutProgrammeLiabilityApplyQuery cedeoutProgrammeLiabilityApplyQuery)
    {
    	List<CedeoutProgrammeLiabilityApplyEntity> cedeoutProgrammeLiabilityApplyEntitys = cedeoutProgrammeLiabilityApplyMapper.selectCedeoutProgrammeLiabilityApplyList(cedeoutProgrammeLiabilityApplyQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeLiabilityApplyEntitys, CedeoutProgrammeLiabilityApplyDTO.class);
    }

    /**
     * 新增再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityApplyDTO 再保分出方案责任申请
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeLiabilityApply(CedeoutProgrammeLiabilityApplyDTO cedeoutProgrammeLiabilityApplyDTO)
    {
    	CedeoutProgrammeLiabilityApplyEntity cedeoutProgrammeLiabilityApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityApplyDTO, CedeoutProgrammeLiabilityApplyEntity.class);
    	if(cedeoutProgrammeLiabilityApplyEntity.getCreateTime() == null) {
    		cedeoutProgrammeLiabilityApplyEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityApplyMapper.insertCedeoutProgrammeLiabilityApply(cedeoutProgrammeLiabilityApplyEntity);
    }

    /**
     * 修改再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityApplyDTO 再保分出方案责任申请
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeLiabilityApply(CedeoutProgrammeLiabilityApplyDTO cedeoutProgrammeLiabilityApplyDTO)
    {
    	CedeoutProgrammeLiabilityApplyEntity cedeoutProgrammeLiabilityApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityApplyDTO, CedeoutProgrammeLiabilityApplyEntity.class);
    	if(cedeoutProgrammeLiabilityApplyEntity.getUpdateTime() == null) {
    		cedeoutProgrammeLiabilityApplyEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityApplyMapper.updateCedeoutProgrammeLiabilityApply(cedeoutProgrammeLiabilityApplyEntity);
    }

    /**
     * 批量删除再保分出方案责任申请
     * 
     * @param ids 需要删除的再保分出方案责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityApplyByIds(Long[] ids)
    {
        return cedeoutProgrammeLiabilityApplyMapper.deleteCedeoutProgrammeLiabilityApplyByIds(ids);
    }

    /**
     * 删除再保分出方案责任申请信息
     * 
     * @param id 再保分出方案责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityApplyById(Long id)
    {
        return cedeoutProgrammeLiabilityApplyMapper.deleteCedeoutProgrammeLiabilityApplyById(id);
    }
    
    /**
     * 查询再保分出方案责任申请
     * 
     * @param id 再保分出方案责任申请主键
     * @return 再保分出方案责任申请
     */
    @Override
    public CedeoutProgrammeLiabilityDTO selectCedeoutProgrammeLiabilityById(Long id)
    {
    	
    	CedeoutProgrammeLiabilityEntity cedeoutProgrammeLiabilityEntity = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityEntity, CedeoutProgrammeLiabilityDTO.class);
    }

    /**
     * 查询再保分出方案责任申请列表
     * 
     * @param cedeoutProgrammeLiabilityQuery 再保分出方案责任申请
     * @return 再保分出方案责任申请
     */
    @Override
    public List<CedeoutProgrammeLiabilityDTO> selectCedeoutProgrammeLiabilityList(CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery)
    {
    	List<CedeoutProgrammeLiabilityEntity> cedeoutProgrammeLiabilityEntitys = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(cedeoutProgrammeLiabilityQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeLiabilityEntitys, CedeoutProgrammeLiabilityDTO.class);
    }

    /**
     * 新增再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityDTO 再保分出方案责任申请
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeLiability(CedeoutProgrammeLiabilityDTO cedeoutProgrammeLiabilityDTO)
    {
    	CedeoutProgrammeLiabilityEntity cedeoutProgrammeLiabilityEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityDTO, CedeoutProgrammeLiabilityEntity.class);
    	if(cedeoutProgrammeLiabilityEntity.getCreateTime() == null) {
    		cedeoutProgrammeLiabilityEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityMapper.insertCedeoutProgrammeLiability(cedeoutProgrammeLiabilityEntity);
    }

    /**
     * 修改再保分出方案责任申请
     * 
     * @param cedeoutProgrammeLiabilityDTO 再保分出方案责任申请
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeLiability(CedeoutProgrammeLiabilityDTO cedeoutProgrammeLiabilityDTO)
    {
    	CedeoutProgrammeLiabilityEntity cedeoutProgrammeLiabilityEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityDTO, CedeoutProgrammeLiabilityEntity.class);
    	if(cedeoutProgrammeLiabilityEntity.getUpdateTime() == null) {
    		cedeoutProgrammeLiabilityEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityMapper.updateCedeoutProgrammeLiability(cedeoutProgrammeLiabilityEntity);
    }

    /**
     * 批量删除再保分出方案责任申请
     * 
     * @param ids 需要删除的再保分出方案责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityByIds(Long[] ids)
    {
        return cedeoutProgrammeLiabilityMapper.deleteCedeoutProgrammeLiabilityByIds(ids);
    }

    /**
     * 删除再保分出方案责任
     * 
     * @param id 再保分出方案责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityById(Long id)
    {
        return cedeoutProgrammeLiabilityMapper.deleteCedeoutProgrammeLiabilityById(id);
    }
    
    @Override
	public List<String> selectProgrammeRiskCodeList() {
    	CedeoutProgrammeLiabilityQuery cedeoutProgrammeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
    	cedeoutProgrammeLiabilityQuery.setIsDel(CedeoutEnums.未删除.getValue());
    	cedeoutProgrammeLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
		return cedeoutProgrammeLiabilityMapper.selectProgrammeRiskCodeList(cedeoutProgrammeLiabilityQuery);
	}

	/**
     * 查询再保分出方案责任轨迹
     * 
     * @param trackId 再保分出方案责任轨迹主键
     * @return 再保分出方案责任轨迹
     */
    @Override
    public CedeoutProgrammeLiabilityTrackDTO selectCedeoutProgrammeLiabilityTrackByTrackId(Long trackId)
    {
    	
    	CedeoutProgrammeLiabilityTrackEntity cedeoutProgrammeLiabilityTrackEntity = cedeoutProgrammeLiabilityTrackMapper.selectCedeoutProgrammeLiabilityTrackByTrackId(trackId);
    	return ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityTrackEntity, CedeoutProgrammeLiabilityTrackDTO.class);
    }

    /**
     * 查询再保分出方案责任轨迹列表
     * 
     * @param cedeoutProgrammeLiabilityTrackQuery 再保分出方案责任轨迹
     * @return 再保分出方案责任轨迹
     */
    @Override
    public List<CedeoutProgrammeLiabilityTrackDTO> selectCedeoutProgrammeLiabilityTrackList(CedeoutProgrammeLiabilityTrackQuery cedeoutProgrammeLiabilityTrackQuery)
    {
    	List<CedeoutProgrammeLiabilityTrackEntity> cedeoutProgrammeLiabilityTrackEntitys = cedeoutProgrammeLiabilityTrackMapper.selectCedeoutProgrammeLiabilityTrackList(cedeoutProgrammeLiabilityTrackQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeLiabilityTrackEntitys, CedeoutProgrammeLiabilityTrackDTO.class);
    }

    /**
     * 新增再保分出方案责任轨迹
     * 
     * @param cedeoutProgrammeLiabilityTrackDTO 再保分出方案责任轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeLiabilityTrack(CedeoutProgrammeLiabilityTrackDTO cedeoutProgrammeLiabilityTrackDTO)
    {
    	CedeoutProgrammeLiabilityTrackEntity cedeoutProgrammeLiabilityTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityTrackDTO, CedeoutProgrammeLiabilityTrackEntity.class);
    	if(cedeoutProgrammeLiabilityTrackEntity.getCreateTime() == null) {
    		cedeoutProgrammeLiabilityTrackEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityTrackMapper.insertCedeoutProgrammeLiabilityTrack(cedeoutProgrammeLiabilityTrackEntity);
    }

    /**
     * 修改再保分出方案责任轨迹
     * 
     * @param cedeoutProgrammeLiabilityTrackDTO 再保分出方案责任轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeLiabilityTrack(CedeoutProgrammeLiabilityTrackDTO cedeoutProgrammeLiabilityTrackDTO)
    {
    	CedeoutProgrammeLiabilityTrackEntity cedeoutProgrammeLiabilityTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeLiabilityTrackDTO, CedeoutProgrammeLiabilityTrackEntity.class);
    	if(cedeoutProgrammeLiabilityTrackEntity.getUpdateTime() == null) {
    		cedeoutProgrammeLiabilityTrackEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeLiabilityTrackMapper.updateCedeoutProgrammeLiabilityTrack(cedeoutProgrammeLiabilityTrackEntity);
    }

    /**
     * 批量删除再保分出方案责任轨迹
     * 
     * @param trackIds 需要删除的再保分出方案责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutProgrammeLiabilityTrackMapper.deleteCedeoutProgrammeLiabilityTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保分出方案责任轨迹信息
     * 
     * @param trackId 再保分出方案责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeLiabilityTrackByTrackId(Long trackId)
    {
        return cedeoutProgrammeLiabilityTrackMapper.deleteCedeoutProgrammeLiabilityTrackByTrackId(trackId);
    }
    
    /**
     * 查询再保分出方案费率申请
     * 
     * @param id 再保分出方案费率申请主键
     * @return 再保分出方案费率申请
     */
    @Override
    public CedeoutProgrammeRateApplyDTO selectCedeoutProgrammeRateApplyById(Long id)
    {
    	CedeoutProgrammeRateApplyEntity cedeoutProgrammeRateApplyEntity = cedeoutProgrammeRateApplyMapper.selectCedeoutProgrammeRateApplyById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutProgrammeRateApplyEntity, CedeoutProgrammeRateApplyDTO.class);
    }

    /**
     * 查询再保分出方案费率申请列表
     * 
     * @param cedeoutProgrammeRateApplyQuery 再保分出方案费率申请
     * @return 再保分出方案费率申请
     */
    @Override
    public List<CedeoutProgrammeRateApplyDTO> selectCedeoutProgrammeRateApplyList(CedeoutProgrammeRateApplyQuery cedeoutProgrammeRateApplyQuery)
    {
    	List<CedeoutProgrammeRateApplyEntity> tCedeoutProgrammeRateApplyEntitys = cedeoutProgrammeRateApplyMapper.selectCedeoutProgrammeRateApplyList(cedeoutProgrammeRateApplyQuery);
    	return ReinsuObjectUtil.convertList(tCedeoutProgrammeRateApplyEntitys, CedeoutProgrammeRateApplyDTO.class);
    }

    /**
     * 新增再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateApplyDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeRateApply(CedeoutProgrammeRateApplyDTO cedeoutProgrammeRateApplyDTO)
    {
    	CedeoutProgrammeRateApplyEntity cedeoutProgrammeRateApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateApplyDTO, CedeoutProgrammeRateApplyEntity.class);
    	if(cedeoutProgrammeRateApplyEntity.getCreateTime() == null) {
    		cedeoutProgrammeRateApplyEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateApplyMapper.insertCedeoutProgrammeRateApply(cedeoutProgrammeRateApplyEntity);
    }

    /**
     * 修改再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateApplyDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeRateApply(CedeoutProgrammeRateApplyDTO cedeoutProgrammeRateApplyDTO)
    {
        CedeoutProgrammeRateApplyEntity cedeoutProgrammeRateApplyEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateApplyDTO, CedeoutProgrammeRateApplyEntity.class);
    	if(cedeoutProgrammeRateApplyEntity.getUpdateTime() == null) {
    		cedeoutProgrammeRateApplyEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateApplyMapper.updateCedeoutProgrammeRateApply(cedeoutProgrammeRateApplyEntity);
    }

    /**
     * 批量删除再保分出方案费率申请
     * 
     * @param ids 需要删除的再保分出方案费率申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateApplyByIds(Long[] ids)
    {
        return cedeoutProgrammeRateApplyMapper.deleteCedeoutProgrammeRateApplyByIds(ids);
    }

    /**
     * 删除再保分出方案费率申请信息
     * 
     * @param id 再保分出方案费率申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateApplyById(Long id)
    {
        return cedeoutProgrammeRateApplyMapper.deleteCedeoutProgrammeRateApplyById(id);
    }
    
    /**
     * 查询再保分出方案费率申请
     * 
     * @param id 再保分出方案费率申请主键
     * @return 再保分出方案费率申请
     */
    @Override
    public CedeoutProgrammeRateDTO selectCedeoutProgrammeRateById(Long id)
    {
    	CedeoutProgrammeRateEntity cedeoutProgrammeRateEntity = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateById(id);
    	return ReinsuObjectUtil.convertModel(cedeoutProgrammeRateEntity, CedeoutProgrammeRateDTO.class);
    }

    /**
     * 查询再保分出方案费率申请列表
     * 
     * @param cedeoutProgrammeRateQuery 再保分出方案费率申请
     * @return 再保分出方案费率申请
     */
    @Override
    public List<CedeoutProgrammeRateDTO> selectCedeoutProgrammeRateList(CedeoutProgrammeRateQuery cedeoutProgrammeRateQuery)
    {
    	List<CedeoutProgrammeRateEntity> cedeoutProgrammeRateEntitys = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(cedeoutProgrammeRateQuery);
    	return ReinsuObjectUtil.convertList(cedeoutProgrammeRateEntitys, CedeoutProgrammeRateDTO.class);
    }

    /**
     * 新增再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeRate(CedeoutProgrammeRateDTO cedeoutProgrammeRateDTO)
    {
    	CedeoutProgrammeRateEntity cedeoutProgrammeRateEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateDTO, CedeoutProgrammeRateEntity.class);
    	if(cedeoutProgrammeRateEntity.getCreateTime() == null) {
    		cedeoutProgrammeRateEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateMapper.insertCedeoutProgrammeRate(cedeoutProgrammeRateEntity);
    }

    /**
     * 修改再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeRate(CedeoutProgrammeRateDTO cedeoutProgrammeRateDTO)
    {
        CedeoutProgrammeRateEntity cedeoutProgrammeRateEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateDTO, CedeoutProgrammeRateEntity.class);
    	if(cedeoutProgrammeRateEntity.getUpdateTime() == null) {
    		cedeoutProgrammeRateEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateMapper.updateCedeoutProgrammeRate(cedeoutProgrammeRateEntity);
    }

    /**
     * 批量删除再保分出方案费率申请
     * 
     * @param ids 需要删除的再保分出方案费率申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateByIds(Long[] ids)
    {
        return cedeoutProgrammeRateMapper.deleteCedeoutProgrammeRateByIds(ids);
    }

    /**
     * 删除再保分出方案费率
     * 
     * @param id 再保分出方案费率申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateById(Long id)
    {
        return cedeoutProgrammeRateMapper.deleteCedeoutProgrammeRateById(id);
    }
    
    /**
     * 查询再保分出方案费率轨迹
     * 
     * @param trackId 再保分出方案费率轨迹主键
     * @return 再保分出方案费率轨迹
     */
    @Override
    public CedeoutProgrammeRateTrackDTO selectCedeoutProgrammeRateTrackByTrackId(Long trackId)
    {
    	CedeoutProgrammeRateTrackEntity cedeoutProgrammeRateTrackEntity = cedeoutProgrammeRateTrackMapper.selectCedeoutProgrammeRateTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(cedeoutProgrammeRateTrackEntity, CedeoutProgrammeRateTrackDTO.class);
    }

    /**
     * 查询再保分出方案费率申请列表
     * 
     * @param cedeoutProgrammeRateTrackQuery 再保分出方案费率申请
     * @return 再保分出方案费率申请
     */
    @Override
    public List<CedeoutProgrammeRateTrackDTO> selectCedeoutProgrammeRateTrackList(CedeoutProgrammeRateTrackQuery cedeoutProgrammeRateTrackQuery)
    {
    	List<CedeoutProgrammeRateTrackEntity> tCedeoutProgrammeRateTrackEntitys = cedeoutProgrammeRateTrackMapper.selectCedeoutProgrammeRateTrackList(cedeoutProgrammeRateTrackQuery);
    	return ReinsuObjectUtil.convertList(tCedeoutProgrammeRateTrackEntitys, CedeoutProgrammeRateTrackDTO.class);
    }

    /**
     * 新增再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateTrackDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int insertCedeoutProgrammeRateTrack(CedeoutProgrammeRateTrackDTO cedeoutProgrammeRateTrackDTO)
    {
    	CedeoutProgrammeRateTrackEntity cedeoutProgrammeRateTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateTrackDTO, CedeoutProgrammeRateTrackEntity.class);
    	if(cedeoutProgrammeRateTrackEntity.getCreateTime() == null) {
    		cedeoutProgrammeRateTrackEntity.setCreateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateTrackMapper.insertCedeoutProgrammeRateTrack(cedeoutProgrammeRateTrackEntity);
    }

    /**
     * 修改再保分出方案费率申请
     * 
     * @param cedeoutProgrammeRateTrackDTO 再保分出方案费率申请
     * @return 结果
     */
    @Override
    public int updateCedeoutProgrammeRateTrack(CedeoutProgrammeRateTrackDTO cedeoutProgrammeRateTrackDTO)
    {
        CedeoutProgrammeRateTrackEntity cedeoutProgrammeRateTrackEntity = ReinsuObjectUtil.convertModel(cedeoutProgrammeRateTrackDTO, CedeoutProgrammeRateTrackEntity.class);
    	if(cedeoutProgrammeRateTrackEntity.getUpdateTime() == null) {
    		cedeoutProgrammeRateTrackEntity.setUpdateTime(DateUtils.getNowDate());
        }
        return cedeoutProgrammeRateTrackMapper.updateCedeoutProgrammeRateTrack(cedeoutProgrammeRateTrackEntity);
    }

    /**
     * 批量删除再保分出方案费率轨迹
     * 
     * @param trackIds 需要删除的再保分出方案费率轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutProgrammeRateTrackMapper.deleteCedeoutProgrammeRateTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保分出方案费率轨迹信息
     * 
     * @param trackId 再保分出方案费率轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutProgrammeRateTrackByTrackId(Long trackId)
    {
        return cedeoutProgrammeRateTrackMapper.deleteCedeoutProgrammeRateTrackByTrackId(trackId);
    }

	@Override
	public Map<String, CedeoutLiabilityContractRelDTO> getLiabilityContractHash() {
		Map<String, CedeoutLiabilityContractRelDTO> result = new HashMap<String, CedeoutLiabilityContractRelDTO>();
		CedeoutLiabilityContractRelQuery query = new CedeoutLiabilityContractRelQuery();
		List<CedeoutLiabilityContractRelEntity> list = liabilityContractRelMapper.selectCedeoutLiabilityContractRelList(query);
		if(CollUtil.isNotEmpty(list)) {
			for(CedeoutLiabilityContractRelEntity liabilityContractRel : list) {
				String key = liabilityContractRel.getCompanyCode() + liabilityContractRel.getProgrammeCode() + liabilityContractRel.getRiskCode() + liabilityContractRel.getLiabilityCode();
				result.put(key, ReinsuObjectUtil.convertModel(liabilityContractRel, CedeoutLiabilityContractRelDTO.class));
			}
		}
		return result;
	}

	@Override
	public Map<String, Object> getCedeoutConfigByParams(Integer payIntv, Integer backTrackStatus) {
		Map<String, Object> result = new HashMap<String, Object>();
		/**再保责任基础配置*/
		RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
    	riskLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
		List<RiskLiabilityEntity> riskLiabilitys = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
		if(CollUtil.isNotEmpty(riskLiabilitys)) {
			List<RiskLiabilityDTO> riskLiabilityList = ReinsuObjectUtil.convertList(riskLiabilitys, RiskLiabilityDTO.class);
			result.put(CedeoutStrEnums.再保责任基本配置.getValue(), riskLiabilityList.stream().collect(Collectors.toMap(rl -> String.join(RsConstant.splicing, rl.getRiskCode(), rl.getLiabilityCode()), rl -> rl)));
		}
		
		/**增额险种的复利配置*/
		List<SysDictData> interestAmountRiskList = sysDictTypeService.selectDictDataByType(RsConstant.interestAmountRiskCode);
		if(CollUtil.isNotEmpty(interestAmountRiskList)) {
			result.put(CedeoutStrEnums.保额复利险种.getValue(), interestAmountRiskList.stream().collect(Collectors.toMap(SysDictData::getDictLabel, SysDictData::getDictValue)));
		}
		
		/**必须匹配准备金的险种列表*/
		List<SysDictData> mustHaveReservesRiskList = sysDictTypeService.selectDictDataByType(RsConstant.mustHaveReservesRiskCode);
		if(CollUtil.isNotEmpty(mustHaveReservesRiskList)) {
			result.put(CedeoutStrEnums.匹配准备金险种.getValue(), mustHaveReservesRiskList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel)));
		}
		
		/**未来应缴保费计算特殊险种*/
		List<SysDictData> unpayPremiumRiskCodeList = sysDictTypeService.selectDictDataByType(RsConstant.unpayPremiumRiskCode);
		if(CollUtil.isNotEmpty(unpayPremiumRiskCodeList)) {
			result.put(CedeoutStrEnums.未来应缴保费险种.getValue(), unpayPremiumRiskCodeList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel)));
		}
		
		/**不需要匹配费率/折扣率/佣金率的给付责任*/
		List<SysDictData> ignoreRateGetDutyCodeList = sysDictTypeService.selectDictDataByType(RsConstant.ignoreRateGetDutyCode);
		if(CollUtil.isNotEmpty(ignoreRateGetDutyCodeList)) {
			result.put(CedeoutStrEnums.不匹配再保费率给付责任.getValue(), ignoreRateGetDutyCodeList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel)));
		}
		
		/**查询所有虚拟合同*/
		List<String> virtualCodes = null;
		CedeoutVirtualContractQuery virtualContractQuery = new CedeoutVirtualContractQuery();
        virtualContractQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        virtualContractQuery.getParams().put("effectiveDate", DateUtils.getNowDate());
        List<CedeoutVirtualContractEntity> virtualContracts = cedeoutVirtualContractMapper.selectCedeoutVirtualContractList(virtualContractQuery);
        if(CollUtil.isNotEmpty(virtualContracts)){
        	virtualCodes = virtualContracts.stream().map(CedeoutVirtualContractEntity::getVirtualCode).collect(Collectors.toList());
        	List<CedeoutVirtualContractDTO> virtualContractList = ReinsuObjectUtil.convertList(virtualContracts, CedeoutVirtualContractDTO.class);
        	Map<String, CedeoutVirtualContractDTO> virtualContractHash = virtualContractList.stream().collect(Collectors.toMap(virtualContract -> virtualContract.getVirtualCode(), virtualContract -> virtualContract));
        	result.put(CedeoutStrEnums.再保方案_虚拟合同.getValue(), virtualContractHash);
        }
        
        /**查询虚拟合同的再保公司、接受份额*/
        CedeoutVirtualCompanyQuery virtualCompanyQuery = new CedeoutVirtualCompanyQuery();
        virtualCompanyQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        virtualCompanyQuery.getParams().put("virtualCodes", virtualCodes);
        List<CedeoutVirtualCompanyEntity> virtualCompanys = cedeoutVirtualCompanyMapper.selectCedeoutVirtualCompanyList(virtualCompanyQuery);
        if(CollUtil.isNotEmpty(virtualCompanys)){
        	List<CedeoutVirtualCompanyDTO> virtualCompanyList = ReinsuObjectUtil.convertList(virtualCompanys, CedeoutVirtualCompanyDTO.class);
        	Map<String, List<CedeoutVirtualCompanyDTO>> virtualCompanyHash = virtualCompanyList.stream().collect(Collectors.groupingBy(CedeoutVirtualCompanyDTO::getVirtualCode));
        	result.put(CedeoutStrEnums.再保方案_再保公司.getValue(), virtualCompanyHash);
        }
        /**查询虚拟合同的再保方案*/
        List<String> programmeCodes = null;
        CedeoutProgrammeQuery programmeQuery = new CedeoutProgrammeQuery();
        if(payIntv != null) {
        	programmeQuery.setPayIntv(payIntv);
        }
        if(backTrackStatus != null) {
        	programmeQuery.setBackTrackStatus(backTrackStatus);
        }
        programmeQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        programmeQuery.getParams().put("virtualCodes", virtualCodes);
        List<CedeoutProgrammeEntity> programmes = cedeoutProgrammeMapper.selectCedeoutProgrammeList(programmeQuery);
        if(CollUtil.isNotEmpty(programmes)){
        	programmeCodes = programmes.stream().map(CedeoutProgrammeEntity::getProgrammeCode).collect(Collectors.toList());
        	List<CedeoutProgrammeDTO> programmeList = ReinsuObjectUtil.convertList(programmes, CedeoutProgrammeDTO.class);
        	Map<String, CedeoutProgrammeDTO> programmeHash = programmeList.stream().collect(Collectors.toMap(programme -> programme.getProgrammeCode(), programme -> programme));
        	result.put(CedeoutStrEnums.再保方案_方案信息.getValue(), programmeHash);
        }
        
        /**获取方案使用的再保责任*/
        CedeoutProgrammeLiabilityQuery programmeLiabilityQuery = new CedeoutProgrammeLiabilityQuery();
        programmeLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        programmeLiabilityQuery.getParams().put("programmeCodes", programmeCodes);
        List<CedeoutProgrammeLiabilityEntity> programmeLiabilitys = cedeoutProgrammeLiabilityMapper.selectCedeoutProgrammeLiabilityList(programmeLiabilityQuery);
        if(CollUtil.isNotEmpty(programmeLiabilitys)){
        	result.put(CedeoutStrEnums.再保方案_方案责任.getValue(), ReinsuObjectUtil.convertList(programmeLiabilitys, CedeoutProgrammeLiabilityDTO.class));
        }
        
        /**获取方案使用的费率配置*/
        CedeoutProgrammeRateQuery programmeRateQuery = new CedeoutProgrammeRateQuery();
        programmeRateQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        programmeRateQuery.getParams().put("programmeCodes", programmeCodes);
        List<CedeoutProgrammeRateEntity> programmeRates = cedeoutProgrammeRateMapper.selectCedeoutProgrammeRateList(programmeRateQuery);
        if(CollUtil.isNotEmpty(programmeRates)){
        	List<CedeoutProgrammeRateDTO> programmeRateList = ReinsuObjectUtil.convertList(programmeRates, CedeoutProgrammeRateDTO.class);
        	result.put(CedeoutStrEnums.再保方案_费率信息.getValue(), programmeRateList.stream().collect(Collectors.groupingBy(CedeoutProgrammeRateDTO::getProgrammeCode)));
        }
        /**再保合约信息*/
        CedeoutLiabilityContractRelQuery liabilityContractRelQuery = new CedeoutLiabilityContractRelQuery();
        liabilityContractRelQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        liabilityContractRelQuery.getParams().put("programmeCodes", programmeCodes);
		List<CedeoutLiabilityContractRelEntity> liabilityContractRels = liabilityContractRelMapper.selectCedeoutLiabilityContractRelList(liabilityContractRelQuery);
		if(CollUtil.isNotEmpty(liabilityContractRels)) {
			List<CedeoutLiabilityContractRelDTO> liabilityContractRelList = ReinsuObjectUtil.convertList(liabilityContractRels, CedeoutLiabilityContractRelDTO.class);
			result.put(CedeoutStrEnums.再保方案_合同信息.getValue(), liabilityContractRelList.stream().collect(Collectors.toMap(rel -> String.join("", rel.getCompanyCode(), rel.getProgrammeCode(), rel.getRiskCode(), rel.getLiabilityCode()), rel -> rel)));
		}
        return result;
	}

	@Override
	public int updateProgrammeBackTrackStatusByIds(List<Long> ids) {
		return cedeoutProgrammeMapper.updateProgrammeBackTrackStatusByIds(DataTrackType.常规数据.getCode(), ids);
	}
    
}
