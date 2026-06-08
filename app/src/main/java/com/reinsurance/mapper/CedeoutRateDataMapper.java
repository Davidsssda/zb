package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.CedeoutRateDataEntity;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.query.CedeoutRateDataQuery;
import org.apache.ibatis.annotations.Param;

/**
 * 费率数据Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface CedeoutRateDataMapper 
{
    /**
     * 查询费率数据
     * 
     * @param id 费率数据主键
     * @return 费率数据
     */
    CedeoutRateDataEntity selectCedeoutRateDataById(Long id);

    /**
     * 查询费率数据列表
     * 
     * @param cedeoutRateDataQuery 费率数据
     * @return 费率数据集合
     */
    List<CedeoutRateDataEntity> selectCedeoutRateDataList(CedeoutRateDataQuery cedeoutRateDataQuery);
    
    /**
     * 查询费率数据列表
     * 
     * @param cedeoutRateDataQuery 费率数据
     * @return 费率数据集合
     */
    List<CedeoutRateDataEntity> selectCedeoutRateDataValueList(CedeoutRateDataQuery cedeoutRateDataQuery);
    
    /**
     * 根据费率编码查询费率列表
     * @param rateCode
     * @return
     */
    List<CedeoutRateDataEntity> selectCedeoutRateDataListByRateCode(String rateCode);

    /**
     * 批量新增数据
     * @param entities List<CedeoutRateDataDTO> 实例对象列表
     * @return 影响行数
     */
    int insertCedeoutRateDataBatch(@Param("entities") List<CedeoutRateDataDTO> entities);
    /**
     * 新增费率数据
     * 
     * @param cedeoutRateData 费率数据
     * @return 结果
     */
    int insertCedeoutRateData(CedeoutRateDataEntity cedeoutRateData);

    /**
     * 修改费率数据
     * 
     * @param cedeoutRateData 费率数据
     * @return 结果
     */
    int updateCedeoutRateData(CedeoutRateDataEntity cedeoutRateData);

    /**
     * 删除费率数据
     * 
     * @param id 费率数据主键
     * @return 结果
     */
    int deleteCedeoutRateDataById(Long id);

    /**
     * 批量删除费率数据
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteCedeoutRateDataByIds(Long[] ids);
    
    /**
     * 查询一条费率数据
     * @param cedeoutRateDataQuery 费率信息
     * @return 费率数据集合
     */
    CedeoutRateDataEntity selectCedeoutRateData(CedeoutRateDataQuery cedeoutRateDataQuery);
}
