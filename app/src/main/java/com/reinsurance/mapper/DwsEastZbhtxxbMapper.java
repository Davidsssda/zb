package com.reinsurance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.domain.DwsEastZbhtxxbEntity;
import com.reinsurance.query.DwsEastZbhtxxbQuery;

/**
 * East再保合同信息Mapper接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface DwsEastZbhtxxbMapper {
    /**
     * 查询East再保合同信息
     *
     * @param id East再保合同信息主键
     * @return East再保合同信息
     */
    DwsEastZbhtxxbEntity selectDwsEastZbhtxxbById(Long id);

    /**
     * 查询East再保合同信息列表
     *
     * @param dwsEastZbhtxxbQuery East再保合同信息
     * @return East再保合同信息集合
     */
    List<DwsEastZbhtxxbEntity> selectDwsEastZbhtxxbList(DwsEastZbhtxxbQuery dwsEastZbhtxxbQuery);
    
    /**
     * 查询East再保合同信息
     *
     * @param ids East再保合同信息主键
     * @return East再保合同信息
     */
    List<DwsEastZbhtxxbEntity> selectDwsEastZbhtxxbListByIds(Long [] ids);

    /**
     * East再保产品信息是不是存在
     * @param dwsEastZbcpxxbQuery
     * @return
     */
    int selectDwsEastZbhtxxbExists(DwsEastZbhtxxbQuery dwsEastZbhtxxbQuery);
    
    /**
     * 获取监管报表应该赋值的推送状态
     * @param reportYear	报表年份
     * @return
     */
    Integer selectAnnualReportShouldPushStatus(@Param("reportYear")int reportYear);
    
    /**
     * 推送前查询所有非空字段实际值为空的流水号
     * @param ids
     * @return
     */
    List<String> selectPushBeforeCheckEmpty(Long [] ids);
    
    /**
     * 新增East再保合同信息
     *
     * @param dwsEastZbhtxxbEntity East再保合同信息
     * @return 结果
     */
    int insertDwsEastZbhtxxb(DwsEastZbhtxxbEntity dwsEastZbhtxxbEntity);
    
    /**
     * 批量新增East再保合同信息
     *
     * @param dwsEastZbhtxxbList East再保合同信息
     * @return 结果
     */
    int insertBatchDwsEastZbhtxxb(List<DwsEastZbhtxxbEntity> dwsEastZbhtxxbList);

    /**
     * 修改East再保合同信息
     *
     * @param dwsEastZbhtxxbEntity East再保合同信息
     * @return 结果
     */
    int updateDwsEastZbhtxxb(DwsEastZbhtxxbEntity dwsEastZbhtxxbEntity);
    
    /**
     * 推送East再保合同信息
     * @param pushStatus
     * @param pushBy
     * @param ids
     * @return 结果
     */
    int updateDwsEastZbhtxxbPushStatus(@Param("pushStatus")Integer pushStatus, @Param("pushBy")String pushBy, @Param("ids")Long [] ids);

    /**
     * 删除East再保合同信息
     *
     * @param id East再保合同信息主键
     * @return 结果
     */
    int deleteDwsEastZbhtxxbById(Long id);

    /**
     * 批量删除East再保合同信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteDwsEastZbhtxxbByIds(Long[] ids);
}
