package com.reinsurance.mapper;

import java.util.List;
import com.reinsurance.domain.ReservesFactorApplyEntity;
import com.reinsurance.query.ReservesFactorApplyQuery;

/**
 * 准备金因子申请Mapper接口
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
public interface ReservesFactorApplyMapper 
{
    /**
     * 查询准备金因子申请
     * 
     * @param id 准备金因子申请主键
     * @return 准备金因子申请
     */
    public ReservesFactorApplyEntity selectReservesFactorApplyById(Long id);

    /**
     * 查询准备金因子申请列表
     * 
     * @param reservesFactorApplyQuery 准备金因子申请
     * @return 准备金因子申请集合
     */
    public List<ReservesFactorApplyEntity> selectReservesFactorApplyList(ReservesFactorApplyQuery reservesFactorApplyQuery);

    /**
     * 新增准备金因子申请
     * 
     * @param reservesFactorApply 准备金因子申请
     * @return 结果
     */
    public int insertReservesFactorApply(ReservesFactorApplyEntity reservesFactorApply);

    /**
     * 修改准备金因子申请
     * 
     * @param reservesFactorApply 准备金因子申请
     * @return 结果
     */
    public int updateReservesFactorApply(ReservesFactorApplyEntity reservesFactorApply);

    /**
     * 删除准备金因子申请
     * 
     * @param id 准备金因子申请主键
     * @return 结果
     */
    public int deleteReservesFactorApplyById(Long id);

    /**
     * 批量删除准备金因子申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteReservesFactorApplyByIds(Long[] ids);
}
