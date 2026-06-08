package com.reinsurance.mapper;

import com.reinsurance.domain.ReportDataEntity;
import com.reinsurance.query.ReportDataQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReportDataMapper {

    /**
     * 查询报表
     *
     * @param id 报表ID
     * @return 报表
     */
    ReportDataEntity selectReportDataById(Long id);

    /**
     * 查询报表列表
     *
     * @param query 报表
     * @return 报表集合
     */
    List<ReportDataEntity> selectReportDataList(ReportDataQuery query);

    /**
     * 新增
     * @param reportDataEntity
     * @return
     */
    int insertReportData(ReportDataEntity reportDataEntity);

    /**
     * 修改
     * @param reportDataEntity
     * @return
     */
    int updateReportData(ReportDataEntity reportDataEntity);

    /**
     * 删除单条
     * @param id
     * @return
     */
    int deleteReportDataById(Long id);

    /**
     * 批量删除
     * @param ids
     * @return
     */
    int deleteReportDataByIds(Long [] ids);

    /**
     * 根据报表编码查询报表
     * @param reportCodes
     * @return
     */
    List<ReportDataEntity> selectReportDataListByReportCodes(@Param("reportCodes") List<String> reportCodes);

    /**
     * 根据报表编码查询报表
     * @param reportCodes
     * @return
     */
    ReportDataEntity selectReportDataListByReportCode(@Param("reportCode") String reportCodes);

}
