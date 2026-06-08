package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.CedeoutRateInfoEntity;
import com.reinsurance.query.CedeoutRateInfoQuery;

/**
 * 费率信息Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface CedeoutRateInfoMapper 
{
    /**
     * 查询费率信息
     * 
     * @param id 费率信息主键
     * @return 费率信息
     */
    CedeoutRateInfoEntity selectCedeoutRateInfoById(Long id);
    /**
     * 查询费率信息
     *
     * @param rateCode 费率信息主键
     * @return 费率信息
     */
    CedeoutRateInfoEntity selectCedeoutRateInfoByRateCode(String rateCode);
    /**
     * 查询费率信息列表
     * 
     * @param cedeoutRateInfoQuery 费率信息
     * @return 费率信息集合
     */
    List<CedeoutRateInfoEntity> selectCedeoutRateInfoList(CedeoutRateInfoQuery cedeoutRateInfoQuery);

    /**
     * 新增费率信息
     * 
     * @param cedeoutRateInfo 费率信息
     * @return 结果
     */
    int insertCedeoutRateInfo(CedeoutRateInfoEntity cedeoutRateInfo);

    /**
     * 修改费率信息
     * 
     * @param cedeoutRateInfo 费率信息
     * @return 结果
     */
    int updateCedeoutRateInfo(CedeoutRateInfoEntity cedeoutRateInfo);

    /**
     * 删除费率信息
     * 
     * @param id 费率信息主键
     * @return 结果
     */
    int deleteCedeoutRateInfoById(Long id);

    /**
     * 批量删除费率信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutRateInfoByIds(Long[] ids);
}
