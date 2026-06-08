package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.ReservesFactorEntity;
import com.reinsurance.query.ReservesFactorQuery;

/**
 * 准备金因子Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface ReservesFactorMapper 
{
    /**
     * 查询准备金因子
     * 
     * @param id 准备金因子主键
     * @return 准备金因子
     */
    public ReservesFactorEntity selectReservesFactorById(Long id);

    /**
     * 查询准备金因子列表
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子集合
     */
    public List<ReservesFactorEntity> selectReservesFactorList(ReservesFactorQuery reservesFactorQuery);
    
    /**
     * 查询准备金因子列表
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子集合
     */
    public List<ReservesFactorEntity> selectReservesFactorValueList(ReservesFactorQuery reservesFactorQuery);
    
    /**
     * 查询准备金因子总条数
     * 
     * @param reservesFactorQuery 准备金因子
     * @return 准备金因子总条数
     */
    public Integer selectReservesFactorCount(ReservesFactorQuery reservesFactorQuery);

    /**
     * 新增准备金因子
     * 
     * @param reservesFactor 准备金因子
     * @return 结果
     */
    public int insertReservesFactor(ReservesFactorEntity reservesFactor);

    /**
     * 修改准备金因子
     * 
     * @param reservesFactor 准备金因子
     * @return 结果
     */
    public int updateReservesFactor(ReservesFactorEntity reservesFactor);

    /**
     * 删除准备金因子
     * 
     * @param id 准备金因子主键
     * @return 结果
     */
    public int deleteReservesFactorById(Long id);

    /**
     * 批量删除准备金因子
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteReservesFactorByIds(Long[] ids);

    /**
     * 查询准备金因子列表
     *
     * @param riskCode 险种编码
     * @return 准备金因子集合
     */
    default List<ReservesFactorEntity> selectReservesFactorByRiskCode(String riskCode) {
        ReservesFactorQuery reservesFactorQuery = new ReservesFactorQuery();
        reservesFactorQuery.setRiskCode(riskCode);
        return selectReservesFactorList(reservesFactorQuery);
    }
    
    /**
     * 查询唯一条准备金因子
     * @param reservesFactorQuery
     * @return
     */
    public ReservesFactorEntity selectReservesFactor(ReservesFactorQuery reservesFactorQuery);
}
