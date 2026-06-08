package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.DwsEastBlzbbdmxbEntity;
import com.reinsurance.dto.DwsEastZbzdxxbDTO;
import com.reinsurance.query.DwsEastBlzbbdmxbQuery;

/**
 * East比例再保保单明细Mapper接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface DwsEastBlzbbdmxbMapper {
    /**
     * 查询East比例再保保单明细
     *
     * @param id East比例再保保单明细主键
     * @return East比例再保保单明细
     */
    DwsEastBlzbbdmxbEntity selectDwsEastBlzbbdmxbById(Long id);

    /**
     * 查询East比例再保保单明细列表
     *
     * @param dwsEastBlzbbdmxbQuery East比例再保保单明细
     * @return East比例再保保单明细集合
     */
    List<DwsEastBlzbbdmxbEntity> selectDwsEastBlzbbdmxbList(DwsEastBlzbbdmxbQuery dwsEastBlzbbdmxbQuery);
    
    /**
     * 查询East比例再保保单明细总数
     * @param billLsh East再保账单流水号
     * @return East比例再保保单明细集合
     */
    int selectBlzbbdmxbCounttByBillLsh(String billLsh);
    
    /**
     * 查询East比例再保保单明细列表
     * @param billLsh East再保账单流水号
     * @param pageSize
     * @param startRows
     * @return East比例再保保单明细集合
     */
    List<DwsEastBlzbbdmxbEntity> selectBlzbbdmxbByBillLsh(@Param("billLsh")String billLsh, @Param("pageSize")int pageSize, @Param("startRows")int startRows);

    /**
     * 查询East比例再保保单明细流水号为空的ID集合
     * @param billLsh
     * @param limit 
     * @return 
     */
    List<Long> selectWaitSetLshBlzbbdmxbListByBillLsh(@Param("billLsh")String billLsh, @Param("limit")int limit);
    
    /**
     * 推送前查询所有非空字段实际值为空的流水号
     * @param ids
     * @return
     */
    List<String> selectPushBeforeCheckEmptyByBillLshs(@Param("billLshs")List<String> billLshs);
    
    /**
     * 新增East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbEntity East比例再保保单明细
     * @return 结果
     */
    int insertDwsEastBlzbbdmxb(DwsEastBlzbbdmxbEntity dwsEastBlzbbdmxbEntity);
    
    /**
     * 批量插入比例再保保单明细数据(insert into t_dws_east_blzbbdmxb select from t_dws_reinsu_trade where bill_no in (?))
     * @param zbzdxxb
     * @return
     */
    int insertDwsEastBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb);
    
    /**
     * 批量插入比例再保保单明细数据(insert into t_dws_east_blzbbdmxb select from t_dws_reinsu_trade where id in (?))
     * @param tradeIds
     * @param zbzdxxb
     * @return
     */
    int insertDwsEastPreBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb);
    
    /**
     * 修改East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbEntity East比例再保保单明细
     * @return 结果
     */
    int updateDwsEastBlzbbdmxb(DwsEastBlzbbdmxbEntity dwsEastBlzbbdmxbEntity);
    
    /**
     * 推送East比例再保保单明细
     * @param pushStatus
     * @param pushBy
     * @param billLshs
     * @return 结果
     */
    int updateDwsEastZbzdxxbPushStatus(@Param("pushStatus")Integer pushStatus, @Param("pushBy")String pushBy, @Param("billLshs")List<String> billLshs);

    /**
     * 删除East比例再保保单明细
     *
     * @param id East比例再保保单明细主键
     * @return 结果
     */
    int deleteDwsEastBlzbbdmxbById(Long id);

    /**
     * 批量删除East比例再保保单明细
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteDwsEastBlzbbdmxbByIds(Long[] ids);
    
    /**
     * 删除East比例再保保单明细
     *
     * @param billLsh 账单流水号
     * @return 结果
     */
    int deleteDwsEastBlzbbdmxbByBillLsh(String billLsh);
}
