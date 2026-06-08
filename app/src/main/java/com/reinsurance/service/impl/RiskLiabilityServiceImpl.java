package com.reinsurance.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.service.IRiskLiabilityService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.domain.*;
import com.reinsurance.dto.*;
import com.reinsurance.mapper.*;
import com.reinsurance.query.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.DictUtils;

/**
 * 险种责任Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Service
public class RiskLiabilityServiceImpl implements IRiskLiabilityService
{
    @Autowired
    private RiskLiabilityMapper riskLiabilityMapper;
    
    @Autowired
    private LiabilityMappingMapper liabilityMappingMapper;
    
    @Autowired
    private RiskLiabilityApplyMapper riskLiabilityApplyMapper;
    
    @Autowired
    private RiskLiabilityTrackMapper riskLiabilityTrackMapper;
    
    @Autowired
    private LiabilityMappingApplyMapper liabilityMappingApplyMapper;
    
    @Autowired
    private LiabilityMappingTrackMapper liabilityMappingTrackMapper;

    @Autowired
    private CedeoutContractLiabilityMapper cedeoutContractLiabilityMapper;

    @Autowired
    private ReservesFactorMapper reservesFactorMapper;

    @Autowired
    private BasicDataMaintainMapper basicDataMaintainMapper;
    
    @Autowired
    private RiskLiabilityPeriodMapper riskLiabilityPeriodMapper;

    /**
     * 根据险种查询责任
     * @param riskCode 险种编码
     * @return
     */
    @Override
    public Map<String, List<SysDictData>> getLiabilityByRiskCodes(List<String> riskCode) {
        List<RiskLiabilityEntity> riskLiabilityEntities;
        if (CollectionUtil.isEmpty(riskCode)) {
            //查所有
            RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
            riskLiabilityQuery.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
            riskLiabilityEntities = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
        } else {
            //指定险种编码查
            riskLiabilityEntities = riskLiabilityMapper.selectRiskLiabilityByRiskCodes(riskCode);
        }
        return riskLiabilityEntities.stream().collect(
            Collectors.groupingBy(
                RiskLiabilityEntity::getRiskCode,
                    Collectors.mapping(
                        v -> {
                            SysDictData sysDictData = new SysDictData();
                            sysDictData.setDictLabel(v.getLiabilityName());
                            sysDictData.setDictValue(v.getLiabilityCode());
                            sysDictData.setListClass("");
                            return sysDictData;
                        },
                        Collectors.toList()
                    )
            )
        );
    }

    /**
     * 根据险种查询核心
     * @param riskCode 险种编码
     * @return
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public Map<String, List<SysDictData>> getCoreLiabilityByRiskCodes(List<String> riskCode) {
        List<RiskLiabilityCoreReleDTO> riskLiabilityCoreReleDTOS;
        if (CollectionUtil.isEmpty(riskCode)) {
            //查所有
            riskLiabilityCoreReleDTOS = basicDataMaintainMapper.selectCoreInsuranceLiabilityByRiskCodes(null);
        } else {
            //指定险种编码查
            riskLiabilityCoreReleDTOS = basicDataMaintainMapper.selectCoreInsuranceLiabilityByRiskCodes(riskCode);
        }
        //数据按险种编码去重
        Map<String, List<SysDictData>> riskMap = riskLiabilityCoreReleDTOS.stream().collect(
            Collectors.groupingBy(
                RiskLiabilityCoreReleDTO::getRiskcode,
                Collectors.mapping(
                    v -> {
                        SysDictData sysDictData = new SysDictData();
                        sysDictData.setDictLabel(v.getGetdutyname());
                        sysDictData.setDictValue(v.getGetdutycode());
                        sysDictData.setListClass("");
                        return sysDictData;
                    },
                    Collectors.toList()
                )
            )
        );
        //相同riskcode，但getdutycode相同的数据去重
        Map<String, List<SysDictData>> resultMap = MapUtil.newHashMap();
        for (String key : riskMap.keySet()) {
            List<SysDictData> resultList = CollectionUtil.distinct(riskMap.get(key), d -> d.getDictValue() + d.getDictLabel(), false);
            resultMap.put(key, resultList);
        }
        return resultMap;
    }

    /**
     * 查询险种责任
     * 
     * @param id 险种责任主键
     * @return 险种责任
     */
    @Override
    public RiskLiabilityDTO selectRiskLiabilityById(Long id)
    {
    	RiskLiabilityEntity riskLiabilityEntity = riskLiabilityMapper.selectRiskLiabilityById(id);
    	RiskLiabilityDTO riskLiabilityDTO = ReinsuObjectUtil.convertModel(riskLiabilityEntity, RiskLiabilityDTO.class);
    	if(riskLiabilityDTO != null) {
    		RiskLiabilityPeriodQuery riskLiabilityPeriodQuery = new RiskLiabilityPeriodQuery();
    		riskLiabilityPeriodQuery.setRiskCode(riskLiabilityEntity.getRiskCode());
    		riskLiabilityPeriodQuery.setLiabilityCode(riskLiabilityEntity.getLiabilityCode());
    		List<RiskLiabilityPeriodEntity> periodTypeList = riskLiabilityPeriodMapper.selectRiskLiabilityPeriodList(riskLiabilityPeriodQuery);
    		riskLiabilityDTO.setPeriodTypeList(ReinsuObjectUtil.convertList(periodTypeList, RiskLiabilityPeriodDTO.class));
    	}
        return riskLiabilityDTO;
    }

    /**
     * 查询险种责任列表
     * 
     * @param riskLiabilityQuery 险种责任
     * @return 险种责任
     */
    @Override
    public List<RiskLiabilityDTO> selectRiskLiabilityList(RiskLiabilityQuery riskLiabilityQuery)
    {
    	List<RiskLiabilityEntity> riskLiabilityEntitys = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
    	List<RiskLiabilityDTO> riskLiabilityList = ReinsuObjectUtil.convertList(riskLiabilityEntitys, RiskLiabilityDTO.class);
    	if(CollUtil.isEmpty(riskLiabilityList)) {
    		return riskLiabilityList;
    	}
		List<RiskLiabilityPeriodEntity> periodTypeList = riskLiabilityPeriodMapper.selectRiskLiabilityPeriodList(null);
		if(CollUtil.isEmpty(periodTypeList)) {
			return riskLiabilityList;
		}
		Map<String, Map<String, List<RiskLiabilityPeriodEntity>>> riskPeriodGroups = periodTypeList.stream().collect(Collectors.groupingBy(RiskLiabilityPeriodEntity::getRiskCode, Collectors.groupingBy(RiskLiabilityPeriodEntity::getLiabilityCode)));
		for(RiskLiabilityDTO riskLiability : riskLiabilityList) {
			Map<String, List<RiskLiabilityPeriodEntity>> riskPeriodGroup = riskPeriodGroups.get(riskLiability.getRiskCode());
			if(MapUtil.isNotEmpty(riskPeriodGroup)) {
				riskLiability.setPeriodTypeList(ReinsuObjectUtil.convertList(riskPeriodGroup.get(riskLiability.getLiabilityCode()), RiskLiabilityPeriodDTO.class));
                if(CollUtil.isNotEmpty(riskLiability.getPeriodTypeList())){
                    List<String> insPeriodTypeNames = riskLiability.getPeriodTypeList().stream().map(RiskLiabilityPeriodDTO::getPeriodTypeName).collect(Collectors.toList());
                    riskLiability.setInsPeriodTypeNames(String.join("、", insPeriodTypeNames));
                }
			}
    	}
        return riskLiabilityList;
    }
    
    

    @Override
	public Map<String, RiskLiabilityDTO> selectRiskLiabilityHash() {
    	RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
    	riskLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
    	Map<String, RiskLiabilityDTO> riskLiabilityHash = new HashMap<String, RiskLiabilityDTO>();
    	List<RiskLiabilityEntity> list = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
    	if(CollUtil.isNotEmpty(list)) {
    		List<RiskLiabilityDTO> riskLiabilityList = ReinsuObjectUtil.convertList(list, RiskLiabilityDTO.class);
    		riskLiabilityHash = riskLiabilityList.stream().collect(Collectors.toMap(riskLiability -> riskLiability.getRiskCode() + RsConstant.splicing + riskLiability.getLiabilityCode(), riskLiability -> riskLiability));
    	}
    	return riskLiabilityHash;
	}

	/**
     * 新增险种责任
     * 
     * @param riskLiabilityDTO 险种责任
     * @return 结果
     */
    @Override
    @Transactional
    public int insertRiskLiability(RiskLiabilityDTO riskLiabilityDTO) {
        RiskLiabilityQuery riskLiabilityQuery = new RiskLiabilityQuery();
        riskLiabilityQuery.setRiskCode(riskLiabilityDTO.getRiskCode());
        riskLiabilityQuery.setLiabilityCode(riskLiabilityDTO.getLiabilityCode());
        List<RiskLiabilityEntity> rl = riskLiabilityMapper.selectRiskLiabilityList(riskLiabilityQuery);
        if (CollectionUtil.isNotEmpty(rl)) { throw new ServiceException("新增失败，险种责任编码+再报责任编码重复"); }
        RiskLiabilityEntity riskLiabilityEntity = ReinsuObjectUtil.convertModel(riskLiabilityDTO, RiskLiabilityEntity.class);
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        riskLiabilityEntity.setBatchNo(batchNo);
        riskLiabilityEntity.setVersion(0L);
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        riskLiabilityEntity.setCreateBy(username);
        riskLiabilityEntity.setUpdateBy(username);
        riskLiabilityEntity.setCreateTime(nowDate);
        riskLiabilityEntity.setUpdateTime(nowDate);
        String insProductTypeName = DictUtils.getDictLabel(RsConstant.regulatorProductType, riskLiabilityDTO.getInsProductType());
        if(StringUtils.isNotEmpty(insProductTypeName)) {
			String [] productTypeNames = insProductTypeName.split("-");
			riskLiabilityEntity.setInsProductTypeName(productTypeNames[productTypeNames.length - 1]);
		}
        riskLiabilityEntity.setInsLiabilityTypeName(DictUtils.getDictLabel(RsConstant.regulatorLiabilityType, riskLiabilityDTO.getInsLiabilityType()));
        
        List<RiskLiabilityPeriodEntity> riskLiabilityPeriodList = ReinsuObjectUtil.convertList(riskLiabilityDTO.getPeriodTypeList(), RiskLiabilityPeriodEntity.class);
        for(RiskLiabilityPeriodEntity period : riskLiabilityPeriodList) {
        	period.setCreateBy(riskLiabilityEntity.getCreateBy());
        	period.setUpdateBy(riskLiabilityEntity.getUpdateBy());
        	period.setCreateTime(riskLiabilityEntity.getCreateTime());
        	period.setUpdateTime(riskLiabilityEntity.getUpdateTime());
        	period.setRiskCode(riskLiabilityDTO.getRiskCode());
        	period.setRiskName(riskLiabilityDTO.getRiskName());
        	period.setLiabilityCode(riskLiabilityDTO.getLiabilityCode());
        	period.setLiabilityName(riskLiabilityDTO.getLiabilityName());
        }
        riskLiabilityPeriodMapper.batchInsertRiskLiabilityPeriod(riskLiabilityPeriodList);
        return riskLiabilityMapper.insertRiskLiability(riskLiabilityEntity);
    }

    /**
     * 修改险种责任
     * 
     * @param riskLiabilityDTO 险种责任
     * @return 结果
     */
    @Override
    @Transactional
    public int updateRiskLiability(RiskLiabilityDTO riskLiabilityDTO) {
        RiskLiabilityEntity oldRiskLiabilityEntity = riskLiabilityMapper.selectRiskLiabilityById(riskLiabilityDTO.getId());
        if (ObjectUtil.isNull(oldRiskLiabilityEntity)) { throw new ServiceException("未找到险种责任数据，请刷新后重试"); }
        //校验险种责任是否关联
        checkRiskLiabilityUpdate(oldRiskLiabilityEntity, riskLiabilityDTO);
        RiskLiabilityEntity riskLiabilityEntity = ReinsuObjectUtil.convertModel(riskLiabilityDTO, RiskLiabilityEntity.class);
        riskLiabilityEntity.setUpdateTime(DateUtils.getNowDate());
        riskLiabilityEntity.setUpdateBy(SecurityUtils.getUsername());
        riskLiabilityEntity.setVersion(oldRiskLiabilityEntity.getVersion() + 1);
        String insProductTypeName = DictUtils.getDictLabel(RsConstant.regulatorProductType, riskLiabilityDTO.getInsProductType());
        if(StringUtils.isNotEmpty(insProductTypeName)) {
			String [] productTypeNames = insProductTypeName.split("-");
			riskLiabilityEntity.setInsProductTypeName(productTypeNames[productTypeNames.length - 1]);
		}
        riskLiabilityEntity.setInsLiabilityTypeName(DictUtils.getDictLabel(RsConstant.regulatorLiabilityType, riskLiabilityDTO.getInsLiabilityType()));
        
        List<RiskLiabilityPeriodEntity> riskLiabilityPeriodList = ReinsuObjectUtil.convertList(riskLiabilityDTO.getPeriodTypeList(), RiskLiabilityPeriodEntity.class);
        for(RiskLiabilityPeriodEntity period : riskLiabilityPeriodList) {
        	period.setCreateBy(riskLiabilityEntity.getUpdateBy());
        	period.setUpdateBy(riskLiabilityEntity.getUpdateBy());
        	period.setCreateTime(riskLiabilityEntity.getUpdateTime());
        	period.setUpdateTime(riskLiabilityEntity.getUpdateTime());
        	period.setRiskCode(riskLiabilityDTO.getRiskCode());
        	period.setRiskName(riskLiabilityDTO.getRiskName());
        	period.setLiabilityCode(riskLiabilityDTO.getLiabilityCode());
        	period.setLiabilityName(riskLiabilityDTO.getLiabilityName());
        }
        riskLiabilityPeriodMapper.deleteRiskLiabilityPeriods(riskLiabilityDTO.getRiskCode(), riskLiabilityDTO.getLiabilityCode());
        riskLiabilityPeriodMapper.batchInsertRiskLiabilityPeriod(riskLiabilityPeriodList);
        return riskLiabilityMapper.updateRiskLiability(riskLiabilityEntity);
    }

    /**
     * 批量删除险种责任
     * 
     * @param ids 需要删除的险种责任主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRiskLiabilityByIds(Long[] ids)
    {
        List<RiskLiabilityEntity> riskLiabilityEntities = riskLiabilityMapper.selectRiskLiabilityByIds(Arrays.asList(ids));
        if (CollectionUtil.isEmpty(riskLiabilityEntities)) { throw new ServiceException("未找到险种责任数据，请刷新后重试"); }
        //校验险种责任是否关联
        for (RiskLiabilityEntity riskLiabilityEntity : riskLiabilityEntities) {
            //检查险种责任是否有映射
            List<LiabilityMappingEntity> mappingEntities = liabilityMappingMapper.selectLiabilityMappingByRiskCodeAndRsLiabilityCode(riskLiabilityEntity.getRiskCode(), riskLiabilityEntity.getLiabilityCode());
            if (CollectionUtil.isNotEmpty(mappingEntities)) {
                throw new ServiceException("该险种编码存在映射数据，不允许删除");
            }
            //检查准备金因子
            List<ReservesFactorEntity> reservesFactorEntities = reservesFactorMapper.selectReservesFactorByRiskCode(riskLiabilityEntity.getRiskCode());
            if (CollectionUtil.isNotEmpty(reservesFactorEntities)) {
                throw new ServiceException("该险种编码存在准备金因子数据，不允许删除");
            }
            checkRiskLiabilityDelete(riskLiabilityEntity);
        }
        for(RiskLiabilityEntity riskLiability : riskLiabilityEntities) {
        	riskLiabilityPeriodMapper.deleteRiskLiabilityPeriods(riskLiability.getRiskCode(), riskLiability.getLiabilityCode());
        }
        return riskLiabilityMapper.deleteRiskLiabilityByIds(ids);
    }

    /**
     * 删除险种责任
     * 
     * @param id 险种责任主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRiskLiabilityById(Long id)
    {
        RiskLiabilityEntity oldRiskLiabilityEntity = riskLiabilityMapper.selectRiskLiabilityById(id);
        if (ObjectUtil.isNull(oldRiskLiabilityEntity)) { throw new ServiceException("未找到险种责任数据，请刷新后重试"); }
        //校验险种责任是否关联
        checkRiskLiabilityDelete(oldRiskLiabilityEntity);
        
        riskLiabilityPeriodMapper.deleteRiskLiabilityPeriods(oldRiskLiabilityEntity.getRiskCode(), oldRiskLiabilityEntity.getLiabilityCode());
        return riskLiabilityMapper.deleteRiskLiabilityById(id);
    }

    /**
     * 校验险种责任是否关联
     * @param oldRiskLiabilityEntity 原数据
     * @param newRiskLiabilityDTO 新数据
     */
    private void checkRiskLiabilityUpdate(RiskLiabilityEntity oldRiskLiabilityEntity, RiskLiabilityDTO newRiskLiabilityDTO) {
        //如果该数据已绑定，不允许修改再保责任编码和再保责任名称
        CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery = new CedeoutContractLiabilityQuery();
        cedeoutContractLiabilityQuery.setRiskCode(oldRiskLiabilityEntity.getRiskCode());
        cedeoutContractLiabilityQuery.setLiabilityCode(oldRiskLiabilityEntity.getLiabilityCode());
        List<CedeoutContractLiabilityEntity> cedeoutContractLiabilityEntities = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(cedeoutContractLiabilityQuery);
        if (CollectionUtil.isNotEmpty(cedeoutContractLiabilityEntities)) {
            if (!oldRiskLiabilityEntity.getLiabilityCode().equals(newRiskLiabilityDTO.getLiabilityCode())) {
                throw new ServiceException("再保合同信息维护已使用该责任编码，请解绑后再在此处修改");
            }
            if (!oldRiskLiabilityEntity.getLiabilityName().equals(newRiskLiabilityDTO.getLiabilityName())) {
                throw new ServiceException("再保合同信息维护已使用该责任名称，请解绑后再在此处修改");
            }
        }
    }

    /**
     * 校验险种责任是否关联
     * @param oldRiskLiabilityEntity 原数据
     */
    private void checkRiskLiabilityDelete(RiskLiabilityEntity oldRiskLiabilityEntity) {
        //如果该数据已绑定，不允许修改再保责任编码和再保责任名称
        CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery = new CedeoutContractLiabilityQuery();
        cedeoutContractLiabilityQuery.setRiskCode(oldRiskLiabilityEntity.getRiskCode());
        cedeoutContractLiabilityQuery.setLiabilityCode(oldRiskLiabilityEntity.getLiabilityCode());
        List<CedeoutContractLiabilityEntity> cedeoutContractLiabilityEntities = cedeoutContractLiabilityMapper.selectCedeoutContractLiabilityList(cedeoutContractLiabilityQuery);
        if (CollectionUtil.isNotEmpty(cedeoutContractLiabilityEntities)) {
            throw new ServiceException("再保合同信息维护已使用该责任编码，请解绑后再在此处删除");
        }
    }
    
    /**
     * 查询险种责任申请
     * 
     * @param id 险种责任申请主键
     * @return 险种责任申请
     */
    @Override
    public RiskLiabilityApplyDTO selectRiskLiabilityApplyById(Long id)
    {
    	RiskLiabilityApplyEntity riskLiabilityApplyEntity = riskLiabilityApplyMapper.selectRiskLiabilityApplyById(id);
        return ReinsuObjectUtil.convertModel(riskLiabilityApplyEntity, RiskLiabilityApplyDTO.class);
    }

    /**
     * 查询险种责任申请列表
     * 
     * @param riskLiabilityApplyQuery 险种责任申请
     * @return 险种责任申请
     */
    @Override
    public List<RiskLiabilityApplyDTO> selectRiskLiabilityApplyList(RiskLiabilityApplyQuery riskLiabilityApplyQuery)
    {
    	List<RiskLiabilityApplyEntity> riskLiabilityApplyEntitys = riskLiabilityApplyMapper.selectRiskLiabilityApplyList(riskLiabilityApplyQuery);
        return ReinsuObjectUtil.convertList(riskLiabilityApplyEntitys, RiskLiabilityApplyDTO.class);
    }

    /**
     * 新增险种责任申请
     * 
     * @param riskLiabilityApplyDTO 险种责任申请
     * @return 结果
     */
    @Override
    public int insertRiskLiabilityApply(RiskLiabilityApplyDTO riskLiabilityApplyDTO)
    {
    	RiskLiabilityApplyEntity riskLiabilityApplyEntity = ReinsuObjectUtil.convertModel(riskLiabilityApplyDTO, RiskLiabilityApplyEntity.class);
    	if(riskLiabilityApplyEntity.getCreateTime() == null) {
    		riskLiabilityApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return riskLiabilityApplyMapper.insertRiskLiabilityApply(riskLiabilityApplyEntity);
    }

    /**
     * 修改险种责任申请
     * 
     * @param riskLiabilityApplyDTO 险种责任申请
     * @return 结果
     */
    @Override
    public int updateRiskLiabilityApply(RiskLiabilityApplyDTO riskLiabilityApplyDTO)
    {
    	RiskLiabilityApplyEntity riskLiabilityApplyEntity = ReinsuObjectUtil.convertModel(riskLiabilityApplyDTO, RiskLiabilityApplyEntity.class);
    	if(riskLiabilityApplyEntity.getUpdateTime() == null) {
    		riskLiabilityApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return riskLiabilityApplyMapper.updateRiskLiabilityApply(riskLiabilityApplyEntity);
    }

    /**
     * 批量删除险种责任申请
     * 
     * @param ids 需要删除的险种责任申请主键
     * @return 结果
     */
    @Override
    public int deleteRiskLiabilityApplyByIds(Long[] ids)
    {
        return riskLiabilityApplyMapper.deleteRiskLiabilityApplyByIds(ids);
    }

    /**
     * 删除险种责任申请
     * 
     * @param id 险种责任申请主键
     * @return 结果
     */
    @Override
    public int deleteRiskLiabilityApplyById(Long id)
    {
        return riskLiabilityApplyMapper.deleteRiskLiabilityApplyById(id);
    }
    
    /**
     * 查询险种责任轨迹
     * 
     * @param trackId 险种责任轨迹主键
     * @return 险种责任轨迹
     */
    @Override
    public RiskLiabilityTrackDTO selectRiskLiabilityTrackByTrackId(Long trackId)
    {
    	RiskLiabilityTrackEntity riskLiabilityTrackEntity = riskLiabilityTrackMapper.selectRiskLiabilityTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(riskLiabilityTrackEntity, RiskLiabilityTrackDTO.class);
    }

    /**
     * 查询险种责任轨迹列表
     * 
     * @param riskLiabilityTrackQuery 险种责任轨迹
     * @return 险种责任轨迹
     */
    @Override
    public List<RiskLiabilityTrackDTO> selectRiskLiabilityTrackList(RiskLiabilityTrackQuery riskLiabilityTrackQuery)
    {
    	List<RiskLiabilityTrackEntity> riskLiabilityTrackEntitys = riskLiabilityTrackMapper.selectRiskLiabilityTrackList(riskLiabilityTrackQuery);
        return ReinsuObjectUtil.convertList(riskLiabilityTrackEntitys, RiskLiabilityTrackDTO.class);
    }

    /**
     * 新增险种责任轨迹
     * 
     * @param riskLiabilityTrackDTO 险种责任轨迹
     * @return 结果
     */
    @Override
    public int insertRiskLiabilityTrack(RiskLiabilityTrackDTO riskLiabilityTrackDTO)
    {
    	RiskLiabilityTrackEntity riskLiabilityTrackEntity = ReinsuObjectUtil.convertModel(riskLiabilityTrackDTO, RiskLiabilityTrackEntity.class);
    	if(riskLiabilityTrackEntity.getCreateTime() == null) {
    		riskLiabilityTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return riskLiabilityTrackMapper.insertRiskLiabilityTrack(riskLiabilityTrackEntity);
    }

    /**
     * 修改险种责任轨迹
     * 
     * @param riskLiabilityTrackDTO 险种责任轨迹
     * @return 结果
     */
    @Override
    public int updateRiskLiabilityTrack(RiskLiabilityTrackDTO riskLiabilityTrackDTO)
    {
    	RiskLiabilityTrackEntity riskLiabilityTrackEntity = ReinsuObjectUtil.convertModel(riskLiabilityTrackDTO, RiskLiabilityTrackEntity.class);
    	if(riskLiabilityTrackEntity.getUpdateTime() == null) {
    		riskLiabilityTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return riskLiabilityTrackMapper.updateRiskLiabilityTrack(riskLiabilityTrackEntity);
    }

    /**
     * 批量删除险种责任轨迹
     * 
     * @param trackIds 需要删除的险种责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteRiskLiabilityTrackByTrackIds(Long[] trackIds)
    {
        return riskLiabilityTrackMapper.deleteRiskLiabilityTrackByTrackIds(trackIds);
    }

    /**
     * 删除险种责任轨迹信息
     * 
     * @param trackId 险种责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteRiskLiabilityTrackByTrackId(Long trackId)
    {
        return riskLiabilityTrackMapper.deleteRiskLiabilityTrackByTrackId(trackId);
    }
    
    /**
     * 查询再保责任映射
     * 
     * @param id 再保责任映射主键
     * @return 再保责任映射
     */
    @Override
    public LiabilityMappingDTO selectLiabilityMappingById(Long id)
    {
    	LiabilityMappingEntity liabilityMappingEntity = liabilityMappingMapper.selectLiabilityMappingById(id);
        return ReinsuObjectUtil.convertModel(liabilityMappingEntity, LiabilityMappingDTO.class);
    }

    /**
     * 查询再保责任映射列表
     * 
     * @param liabilityMappingQuery 再保责任映射
     * @return 再保责任映射
     */
    @Override
    public List<LiabilityMappingDTO> selectLiabilityMappingList(LiabilityMappingQuery liabilityMappingQuery)
    {
    	List<LiabilityMappingEntity> liabilityMappingEntitys = liabilityMappingMapper.selectLiabilityMappingList(liabilityMappingQuery);
        return ReinsuObjectUtil.convertList(liabilityMappingEntitys, LiabilityMappingDTO.class);
    }

    /**
     * 新增再保责任映射
     * 
     * @param liabilityMappingDTO 再保责任映射
     * @return 结果
     */
    @Override
    public int insertLiabilityMapping(LiabilityMappingDTO liabilityMappingDTO)
    {
        //校验是否重复
        if (BasicDataEnums.Status.STATUS_0.getCode().equals(liabilityMappingDTO.getStatus())) {
            checkLiabilityMapping(liabilityMappingDTO);
        }
        LiabilityMappingEntity liabilityMappingEntity = ReinsuObjectUtil.convertModel(liabilityMappingDTO, LiabilityMappingEntity.class);
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        liabilityMappingEntity.setBatchNo(batchNo);
        liabilityMappingEntity.setVersion(0L);
        liabilityMappingEntity.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        liabilityMappingEntity.setClLiabilityCode(liabilityMappingDTO.getLisLiabilityCode());
        liabilityMappingEntity.setClLiabilityName(liabilityMappingDTO.getLisLiabilityName());
        Date nowDate = DateUtils.getNowDate();
        String username = SecurityUtils.getUsername();
        liabilityMappingEntity.setCreateBy(username);
        liabilityMappingEntity.setUpdateBy(username);
        liabilityMappingEntity.setCreateTime(nowDate);
        liabilityMappingEntity.setUpdateTime(nowDate);
        return liabilityMappingMapper.insertLiabilityMapping(liabilityMappingEntity);
    }

    private void checkLiabilityMapping(LiabilityMappingDTO liabilityMappingDTO) {
        LiabilityMappingQuery query = new LiabilityMappingQuery();
        query.setRiskCode(liabilityMappingDTO.getRiskCode());
        query.setRsLiabilityCode(liabilityMappingDTO.getRsLiabilityCode());
        query.setLisLiabilityCode(liabilityMappingDTO.getLisLiabilityCode());
        query.setStatus(BasicDataEnums.Status.STATUS_0.getCode());
        List<LiabilityMappingEntity> liabilityMappings = liabilityMappingMapper.selectLiabilityMappingList(query);
        Long id = StringUtils.isNull(liabilityMappingDTO.getId()) ? -1L : liabilityMappingDTO.getId();
        if (CollectionUtil.isNotEmpty(liabilityMappings) && liabilityMappings.get(0).getId().longValue() != id.longValue()) {
            throw new ServiceException("该险种编码 + 责任编码已有映射");
        }
    }

    /**
     * 修改再保责任映射
     * 
     * @param liabilityMappingDTO 再保责任映射
     * @return 结果
     */
    @Override
    public int updateLiabilityMapping(LiabilityMappingDTO liabilityMappingDTO)
    {
        //校验是否重复
        if (BasicDataEnums.Status.STATUS_0.getCode().equals(liabilityMappingDTO.getStatus())) {
            checkLiabilityMapping(liabilityMappingDTO);
        }
        LiabilityMappingEntity oldLiabilityMappingEntity = liabilityMappingMapper.selectLiabilityMappingById(liabilityMappingDTO.getId());
        if (ObjectUtil.isNull(oldLiabilityMappingEntity)) { throw new ServiceException("未找到再保责任映射数据，请刷新后重试"); }
        LiabilityMappingEntity liabilityMappingEntity = ReinsuObjectUtil.convertModel(liabilityMappingDTO, LiabilityMappingEntity.class);
        liabilityMappingEntity.setClLiabilityCode(liabilityMappingDTO.getLisLiabilityCode());
        liabilityMappingEntity.setClLiabilityName(liabilityMappingDTO.getLisLiabilityName());
        liabilityMappingEntity.setUpdateTime(DateUtils.getNowDate());
        liabilityMappingEntity.setUpdateBy(SecurityUtils.getUsername());
        liabilityMappingEntity.setVersion(oldLiabilityMappingEntity.getVersion() + 1);
        return liabilityMappingMapper.updateLiabilityMapping(liabilityMappingEntity);
    }

    /**
     * 批量删除再保责任映射
     * 
     * @param ids 需要删除的再保责任映射主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingByIds(Long[] ids)
    {
        return liabilityMappingMapper.deleteLiabilityMappingByIds(ids);
    }

    /**
     * 删除再保责任映射
     * 
     * @param id 再保责任映射主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingById(Long id)
    {
        return liabilityMappingMapper.deleteLiabilityMappingById(id);
    }
    
    /**
     * 查询再保责任映射申请
     * 
     * @param id 再保责任映射申请主键
     * @return 再保责任映射申请
     */
    @Override
    public LiabilityMappingApplyDTO selectLiabilityMappingApplyById(Long id)
    {
    	LiabilityMappingApplyEntity liabilityMappingApplyEntity = liabilityMappingApplyMapper.selectLiabilityMappingApplyById(id);
        return ReinsuObjectUtil.convertModel(liabilityMappingApplyEntity, LiabilityMappingApplyDTO.class);
    }

    /**
     * 查询再保责任映射申请列表
     * 
     * @param liabilityMappingApplyQuery 再保责任映射申请
     * @return 再保责任映射申请
     */
    @Override
    public List<LiabilityMappingApplyDTO> selectLiabilityMappingApplyList(LiabilityMappingApplyQuery liabilityMappingApplyQuery)
    {
    	List<LiabilityMappingApplyEntity> liabilityMappingApplyEntitys = liabilityMappingApplyMapper.selectLiabilityMappingApplyList(liabilityMappingApplyQuery);
        return ReinsuObjectUtil.convertList(liabilityMappingApplyEntitys, LiabilityMappingApplyDTO.class);
    }

    /**
     * 新增再保责任映射申请
     * 
     * @param liabilityMappingApplyDTO 再保责任映射申请
     * @return 结果
     */
    @Override
    public int insertLiabilityMappingApply(LiabilityMappingApplyDTO liabilityMappingApplyDTO)
    {
    	LiabilityMappingApplyEntity liabilityMappingApplyEntity = ReinsuObjectUtil.convertModel(liabilityMappingApplyDTO, LiabilityMappingApplyEntity.class);
    	if(liabilityMappingApplyEntity.getCreateTime() == null) {
    		liabilityMappingApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return liabilityMappingApplyMapper.insertLiabilityMappingApply(liabilityMappingApplyEntity);
    }

    /**
     * 修改再保责任映射申请
     * 
     * @param liabilityMappingApplyDTO 再保责任映射申请
     * @return 结果
     */
    @Override
    public int updateLiabilityMappingApply(LiabilityMappingApplyDTO liabilityMappingApplyDTO)
    {
    	LiabilityMappingApplyEntity liabilityMappingApplyEntity = ReinsuObjectUtil.convertModel(liabilityMappingApplyDTO, LiabilityMappingApplyEntity.class);
    	if(liabilityMappingApplyEntity.getUpdateTime() == null) {
    		liabilityMappingApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return liabilityMappingApplyMapper.updateLiabilityMappingApply(liabilityMappingApplyEntity);
    }

    /**
     * 批量删除再保责任映射申请
     * 
     * @param ids 需要删除的再保责任映射申请主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingApplyByIds(Long[] ids)
    {
        return liabilityMappingApplyMapper.deleteLiabilityMappingApplyByIds(ids);
    }

    /**
     * 删除再保责任映射申请
     * 
     * @param id 再保责任映射申请主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingApplyById(Long id)
    {
        return liabilityMappingApplyMapper.deleteLiabilityMappingApplyById(id);
    }
    
    /**
     * 查询再保责任映射轨迹
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 再保责任映射轨迹
     */
    @Override
    public LiabilityMappingTrackDTO selectLiabilityMappingTrackByTrackId(Long trackId)
    {
    	LiabilityMappingTrackEntity liabilityMappingTrackEntity = liabilityMappingTrackMapper.selectLiabilityMappingTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(liabilityMappingTrackEntity, LiabilityMappingTrackDTO.class);
    }

    /**
     * 查询再保责任映射轨迹列表
     * 
     * @param liabilityMappingTrackQuery 再保责任映射轨迹
     * @return 再保责任映射轨迹
     */
    @Override
    public List<LiabilityMappingTrackDTO> selectLiabilityMappingTrackList(LiabilityMappingTrackQuery liabilityMappingTrackQuery)
    {
    	List<LiabilityMappingTrackEntity> liabilityMappingTrackEntitys = liabilityMappingTrackMapper.selectLiabilityMappingTrackList(liabilityMappingTrackQuery);
        return ReinsuObjectUtil.convertList(liabilityMappingTrackEntitys, LiabilityMappingTrackDTO.class);
    }

    /**
     * 新增再保责任映射轨迹
     * 
     * @param liabilityMappingTrackDTO 再保责任映射轨迹
     * @return 结果
     */
    @Override
    public int insertLiabilityMappingTrack(LiabilityMappingTrackDTO liabilityMappingTrackDTO)
    {
    	LiabilityMappingTrackEntity liabilityMappingTrackEntity = ReinsuObjectUtil.convertModel(liabilityMappingTrackDTO, LiabilityMappingTrackEntity.class);
    	if(liabilityMappingTrackEntity.getCreateTime() == null) {
    		liabilityMappingTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return liabilityMappingTrackMapper.insertLiabilityMappingTrack(liabilityMappingTrackEntity);
    }

    /**
     * 修改再保责任映射轨迹
     * 
     * @param liabilityMappingTrackDTO 再保责任映射轨迹
     * @return 结果
     */
    @Override
    public int updateLiabilityMappingTrack(LiabilityMappingTrackDTO liabilityMappingTrackDTO)
    {
    	LiabilityMappingTrackEntity liabilityMappingTrackEntity = ReinsuObjectUtil.convertModel(liabilityMappingTrackDTO, LiabilityMappingTrackEntity.class);
    	if(liabilityMappingTrackEntity.getUpdateTime() == null) {
    		liabilityMappingTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return liabilityMappingTrackMapper.updateLiabilityMappingTrack(liabilityMappingTrackEntity);
    }

    /**
     * 批量删除再保责任映射轨迹
     * 
     * @param trackIds 需要删除的再保责任映射轨迹主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingTrackByTrackIds(Long[] trackIds)
    {
        return liabilityMappingTrackMapper.deleteLiabilityMappingTrackByTrackIds(trackIds);
    }

    /**
     * 删除再保责任映射轨迹信息
     * 
     * @param trackId 再保责任映射轨迹主键
     * @return 结果
     */
    @Override
    public int deleteLiabilityMappingTrackByTrackId(Long trackId)
    {
        return liabilityMappingTrackMapper.deleteLiabilityMappingTrackByTrackId(trackId);
    }
}
