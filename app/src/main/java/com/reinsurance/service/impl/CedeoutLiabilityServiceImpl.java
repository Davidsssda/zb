package com.reinsurance.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.jd.lightning.common.utils.SecurityUtils;
import com.reinsurance.domain.CedeoutLiabilityApplyEntity;
import com.reinsurance.domain.CedeoutLiabilityEntity;
import com.reinsurance.domain.CedeoutLiabilityTrackEntity;
import com.reinsurance.domain.CedeoutProgrammeEntity;
import com.reinsurance.dto.CedeoutLiabilityDTO;
import com.reinsurance.dto.CedeoutLiabilityTrackDTO;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.mapper.CedeoutLiabilityApplyMapper;
import com.reinsurance.mapper.CedeoutLiabilityMapper;
import com.reinsurance.mapper.CedeoutLiabilityTrackMapper;
import com.reinsurance.mapper.CedeoutProgrammeMapper;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.query.CedeoutProgrammeQuery;
import com.reinsurance.service.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.reinsurance.query.CedeoutLiabilityApplyQuery;
import com.reinsurance.query.CedeoutLiabilityQuery;
import com.reinsurance.query.CedeoutLiabilityTrackQuery;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.reinsurance.dto.CedeoutLiabilityApplyDTO;
import com.reinsurance.service.ICedeoutLiabilityService;
import org.springframework.util.CollectionUtils;

/**
 * 分保责任Service业务层处理
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Service
public class CedeoutLiabilityServiceImpl implements ICedeoutLiabilityService 
{
    @Autowired
    private CedeoutLiabilityMapper cedeoutLiabilityMapper;
    
    @Autowired
    private CedeoutLiabilityApplyMapper cedeoutLiabilityApplyMapper;
    
    @Autowired
    private CedeoutLiabilityTrackMapper cedeoutLiabilityTrackMapper;

    @Autowired
    private CedeoutProgrammeMapper cedeoutProgrammeMapper;

    @Autowired
    private IRedisService redisService;

    /**
     * 查询分保责任
     * 
     * @param id 分保责任主键
     * @return 分保责任
     */
    @Override
    public CedeoutLiabilityDTO selectCedeoutLiabilityById(Long id)
    {
    	CedeoutLiabilityEntity cedeoutLiabilityEntity = cedeoutLiabilityMapper.selectCedeoutLiabilityById(id);
        return ReinsuObjectUtil.convertModel(cedeoutLiabilityEntity, CedeoutLiabilityDTO.class);
    }

    /**
     * 查询分保责任列表
     * 
     * @param cedeoutLiabilityQuery 分保责任
     * @return 分保责任
     */
    @Override
    public List<CedeoutLiabilityDTO> selectCedeoutLiabilityList(CedeoutLiabilityQuery cedeoutLiabilityQuery)
    {
    	List<CedeoutLiabilityEntity> cedeoutLiabilityEntitys = cedeoutLiabilityMapper.selectCedeoutLiabilityList(cedeoutLiabilityQuery);
        return ReinsuObjectUtil.convertList(cedeoutLiabilityEntitys, CedeoutLiabilityDTO.class);
    }
    
    /**
     * 查询分保责任列表
     * 
     * @param cedeoutLiabilityQuery 分保责任
     * @return 分保责任
     */
    @Override
    public Map<String, CedeoutLiabilityDTO> selectCedeoutLiabilityHash()
    {
    	Map<String, CedeoutLiabilityDTO> addupRiskAmountHash = null;
    	CedeoutLiabilityQuery cedeoutLiabilityQuery = new CedeoutLiabilityQuery();
		cedeoutLiabilityQuery.setStatus(CedeoutEnums.状态_有效.getValue());
    	List<CedeoutLiabilityEntity> cedeoutLiabilityList = cedeoutLiabilityMapper.selectCedeoutLiabilityList(cedeoutLiabilityQuery);
    	if(CollUtil.isNotEmpty(cedeoutLiabilityList)) {
    		List<CedeoutLiabilityDTO> list = ReinsuObjectUtil.convertList(cedeoutLiabilityList, CedeoutLiabilityDTO.class);
    		addupRiskAmountHash = list.stream().collect(Collectors.toMap(CedeoutLiabilityDTO::getAddupRiskCode, addupRiskAmount-> addupRiskAmount));
    	}
        return addupRiskAmountHash;
    }

    /**
     * 新增分保责任
     * 
     * @param cedeoutLiabilityDTO 分保责任
     * @return 结果
     */
    @Override
    public int insertCedeoutLiability(CedeoutLiabilityDTO cedeoutLiabilityDTO) {
        String addupRiskCode = redisService.getUniqueCode(BasicDataEnums.RedisKeyModule.CEDEOUT_LIABILITY);
        //校验分出责任是否存在
        List<CedeoutLiabilityEntity> entityList = cedeoutLiabilityMapper.selectCedeoutLiabilityByRiskCodeAndName(cedeoutLiabilityDTO);
        if(!CollectionUtils.isEmpty(entityList)){
            return -1;
        }
        if(cedeoutLiabilityDTO.getMaxSelfAmount() == null){
            cedeoutLiabilityDTO.setMaxSelfAmount(BigDecimal.valueOf(9999999));
        }
    	CedeoutLiabilityEntity cedeoutLiabilityEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityDTO, CedeoutLiabilityEntity.class);
    	cedeoutLiabilityEntity.setAddupRiskCode(addupRiskCode);
        String batchNo = DateUtil.format(new Date(), DatePattern.PURE_DATE_PATTERN) + RandomUtil.randomNumbers(5);
        cedeoutLiabilityEntity.setBatchNo(batchNo);
        cedeoutLiabilityEntity.setVersion(Long.valueOf(1));
        cedeoutLiabilityEntity.setIsDel(CedeoutEnums.未删除.getValue());
        cedeoutLiabilityEntity.setCreateBy(SecurityUtils.getUsername());
        cedeoutLiabilityEntity.setUpdateBy(SecurityUtils.getUsername());
        cedeoutLiabilityEntity.setCreateTime(DateUtils.getNowDate());
        return cedeoutLiabilityMapper.insertCedeoutLiability(cedeoutLiabilityEntity);
    }

    /**
     * 修改分保责任
     * 
     * @param cedeoutLiabilityDTO 分保责任
     * @return 结果
     */
    @Override
    public int updateCedeoutLiability(CedeoutLiabilityDTO cedeoutLiabilityDTO) {
        //校验分出责任是否存在
        CedeoutLiabilityEntity entity = cedeoutLiabilityMapper.selectCedeoutLiabilityById(cedeoutLiabilityDTO.getId());
        if(!entity.getAddupRiskCode().equals(cedeoutLiabilityDTO.getAddupRiskCode())){
            CedeoutLiabilityEntity entity1 = cedeoutLiabilityMapper.selectCedeoutLiabilityByRiskCode(cedeoutLiabilityDTO.getAddupRiskCode());
            if(entity1 != null){
                return -1;
            }
        }
        if(!entity.getAddupRiskName().equals(cedeoutLiabilityDTO.getAddupRiskName())){
            CedeoutLiabilityEntity entity1 = cedeoutLiabilityMapper.selectCedeoutLiabilityByRiskName(cedeoutLiabilityDTO.getAddupRiskName());
            if(entity1 != null){
                return -1;
            }
        }
        if(cedeoutLiabilityDTO.getStatus() == CedeoutEnums.状态_无效.getValue()){
            CedeoutProgrammeQuery query = new CedeoutProgrammeQuery();
            query.setAddupRiskCode(entity.getAddupRiskCode());
            List<CedeoutProgrammeEntity> programmeEntityList = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query);
            if(!CollectionUtils.isEmpty(programmeEntityList)){
                return -2;
            }
        }
    	CedeoutLiabilityEntity cedeoutLiabilityEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityDTO, CedeoutLiabilityEntity.class);
        cedeoutLiabilityEntity.setUpdateBy(SecurityUtils.getUsername());
    	cedeoutLiabilityEntity.setUpdateTime(DateUtils.getNowDate());
        return cedeoutLiabilityMapper.updateCedeoutLiability(cedeoutLiabilityEntity);
    }

    /**
     * 批量删除分保责任
     * 
     * @param ids 需要删除的分保责任主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityByIds(Long[] ids) {
        return cedeoutLiabilityMapper.deleteCedeoutLiabilityByIds(ids);
    }

    /**
     * 删除分保责任信息
     * 
     * @param id 分保责任主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityById(Long id) {
        //删除时需要校验分出责任是否已被方案使用
        CedeoutLiabilityEntity entity = cedeoutLiabilityMapper.selectCedeoutLiabilityById(id);
        CedeoutProgrammeQuery query = new CedeoutProgrammeQuery();
        query.setAddupRiskCode(entity.getAddupRiskCode());
        List<CedeoutProgrammeEntity> programmeEntityList = cedeoutProgrammeMapper.selectCedeoutProgrammeList(query);
        if(!CollectionUtils.isEmpty(programmeEntityList)){
            return -1;
        }
        return cedeoutLiabilityMapper.deleteCedeoutLiabilityById(id);
    }
    
    /**
     * 查询分保责任申请
     * 
     * @param id 分保责任申请主键
     * @return 分保责任申请
     */
    @Override
    public CedeoutLiabilityApplyDTO selectCedeoutLiabilityApplyById(Long id)
    {
    	CedeoutLiabilityApplyEntity cedeoutLiabilityApplyEntity = cedeoutLiabilityApplyMapper.selectCedeoutLiabilityApplyById(id);
        return ReinsuObjectUtil.convertModel(cedeoutLiabilityApplyEntity, CedeoutLiabilityApplyDTO.class);
    }

    /**
     * 查询分保责任申请列表
     * 
     * @param cedeoutLiabilityApplyQuery 分保责任申请
     * @return 分保责任申请
     */
    @Override
    public List<CedeoutLiabilityApplyDTO> selectCedeoutLiabilityApplyList(CedeoutLiabilityApplyQuery cedeoutLiabilityApplyQuery)
    {
    	List<CedeoutLiabilityApplyEntity> cedeoutLiabilityApplyEntitys = cedeoutLiabilityApplyMapper.selectCedeoutLiabilityApplyList(cedeoutLiabilityApplyQuery);
        return ReinsuObjectUtil.convertList(cedeoutLiabilityApplyEntitys, CedeoutLiabilityApplyDTO.class);
    }

    /**
     * 新增分保责任申请
     * 
     * @param cedeoutLiabilityApplyDTO 分保责任申请
     * @return 结果
     */
    @Override
    public int insertCedeoutLiabilityApply(CedeoutLiabilityApplyDTO cedeoutLiabilityApplyDTO)
    {
    	CedeoutLiabilityApplyEntity cedeoutLiabilityApplyEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityApplyDTO, CedeoutLiabilityApplyEntity.class);
    	if(cedeoutLiabilityApplyEntity.getCreateTime() == null) {
        	cedeoutLiabilityApplyEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutLiabilityApplyMapper.insertCedeoutLiabilityApply(cedeoutLiabilityApplyEntity);
    }

    /**
     * 修改分保责任申请
     * 
     * @param cedeoutLiabilityApplyDTO 分保责任申请
     * @return 结果
     */
    @Override
    public int updateCedeoutLiabilityApply(CedeoutLiabilityApplyDTO cedeoutLiabilityApplyDTO)
    {
    	CedeoutLiabilityApplyEntity cedeoutLiabilityApplyEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityApplyDTO, CedeoutLiabilityApplyEntity.class);
    	if(cedeoutLiabilityApplyEntity.getUpdateTime() == null) {
        	cedeoutLiabilityApplyEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutLiabilityApplyMapper.updateCedeoutLiabilityApply(cedeoutLiabilityApplyEntity);
    }

    /**
     * 批量删除分保责任申请
     * 
     * @param ids 需要删除的分保责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityApplyByIds(Long[] ids)
    {
        return cedeoutLiabilityApplyMapper.deleteCedeoutLiabilityApplyByIds(ids);
    }

    /**
     * 删除分保责任申请信息
     * 
     * @param id 分保责任申请主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityApplyById(Long id)
    {
        return cedeoutLiabilityApplyMapper.deleteCedeoutLiabilityApplyById(id);
    }
    
    /**
     * 查询分保责任轨迹
     * 
     * @param trackId 分保责任轨迹主键
     * @return 分保责任轨迹
     */
    @Override
    public CedeoutLiabilityTrackDTO selectCedeoutLiabilityTrackByTrackId(Long trackId)
    {
    	CedeoutLiabilityTrackEntity cedeoutLiabilityTrackEntity = cedeoutLiabilityTrackMapper.selectCedeoutLiabilityTrackByTrackId(trackId);
        return ReinsuObjectUtil.convertModel(cedeoutLiabilityTrackEntity, CedeoutLiabilityTrackDTO.class);
    }

    /**
     * 查询分保责任轨迹列表
     * 
     * @param cedeoutLiabilityTrackQuery 分保责任轨迹
     * @return 分保责任轨迹
     */
    @Override
    public List<CedeoutLiabilityTrackDTO> selectCedeoutLiabilityTrackList(CedeoutLiabilityTrackQuery cedeoutLiabilityTrackQuery)
    {
    	List<CedeoutLiabilityTrackEntity> cedeoutLiabilityTrackEntitys = cedeoutLiabilityTrackMapper.selectCedeoutLiabilityTrackList(cedeoutLiabilityTrackQuery);
        return ReinsuObjectUtil.convertList(cedeoutLiabilityTrackEntitys, CedeoutLiabilityTrackDTO.class);
    }

    /**
     * 新增分保责任轨迹
     * 
     * @param cedeoutLiabilityTrackDTO 分保责任轨迹
     * @return 结果
     */
    @Override
    public int insertCedeoutLiabilityTrack(CedeoutLiabilityTrackDTO cedeoutLiabilityTrackDTO)
    {
    	CedeoutLiabilityTrackEntity cedeoutLiabilityTrackEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityTrackDTO, CedeoutLiabilityTrackEntity.class);
    	if(cedeoutLiabilityTrackEntity.getCreateTime() == null) {
        	cedeoutLiabilityTrackEntity.setCreateTime(DateUtils.getNowDate());
    	}
        return cedeoutLiabilityTrackMapper.insertCedeoutLiabilityTrack(cedeoutLiabilityTrackEntity);
    }

    /**
     * 修改分保责任轨迹
     * 
     * @param cedeoutLiabilityTrackDTO 分保责任轨迹
     * @return 结果
     */
    @Override
    public int updateCedeoutLiabilityTrack(CedeoutLiabilityTrackDTO cedeoutLiabilityTrackDTO)
    {
    	CedeoutLiabilityTrackEntity cedeoutLiabilityTrackEntity = ReinsuObjectUtil.convertModel(cedeoutLiabilityTrackDTO, CedeoutLiabilityTrackEntity.class);
    	if(cedeoutLiabilityTrackEntity.getUpdateTime() == null) {
        	cedeoutLiabilityTrackEntity.setUpdateTime(DateUtils.getNowDate());
    	}
        return cedeoutLiabilityTrackMapper.updateCedeoutLiabilityTrack(cedeoutLiabilityTrackEntity);
    }

    /**
     * 批量删除分保责任轨迹
     * 
     * @param trackIds 需要删除的分保责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityTrackByTrackIds(Long[] trackIds)
    {
        return cedeoutLiabilityTrackMapper.deleteCedeoutLiabilityTrackByTrackIds(trackIds);
    }

    /**
     * 删除分保责任轨迹信息
     * 
     * @param trackId 分保责任轨迹主键
     * @return 结果
     */
    @Override
    public int deleteCedeoutLiabilityTrackByTrackId(Long trackId)
    {
        return cedeoutLiabilityTrackMapper.deleteCedeoutLiabilityTrackByTrackId(trackId);
    }
}
