package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.ReportTemplateDetailEntity;
import com.reinsurance.query.ReportTemplateDetailQuery;

/**
 * 报表模板详情Mapper接口
 *
 * @author admin
 * @date 2024-06-04
 */
public interface ReportTemplateDetailMapper {
	
    /**
     * 查询报表模板详情
     *
     * @param id 报表模板详情主键
     * @return 报表模板详情
     */
     ReportTemplateDetailEntity selectReportTemplateDetailById(Long id);

     
     
    /**
     * 查询报表模板详情列表
     *
     * @param reportTemplateDetailQuery 报表模板详情
     * @return 报表模板详情集合
     */
    List<ReportTemplateDetailEntity> selectReportTemplateDetailList(ReportTemplateDetailQuery reportTemplateDetailQuery);
     
     /**
      * 查询报表模板详情列表
      *
      * @param reportCode 报表模板编码
      * @return 报表模板详情集合
      */
     List<ReportTemplateDetailEntity> selectReportColumnsByReportCode(String reportCode);

    /**
     * 新增报表模板详情
     *
     * @param reportTemplateDetailEntity 报表模板详情
     * @return 结果
     */
    int insertReportTemplateDetail(ReportTemplateDetailEntity reportTemplateDetailEntity);
    
    
    /**
     * 批量插入报表模板明细
     * @param reportTemplateDetailList
     * @return
     */
    int batchInsertReportTemplateDetail(List<ReportTemplateDetailEntity> reportTemplateDetailList);

    /**
     * 修改报表模板详情
     *
     * @param reportTemplateDetailEntity 报表模板详情
     * @return 结果
     */
    int updateReportTemplateDetail(ReportTemplateDetailEntity reportTemplateDetailEntity);

    /**
     * 删除报表模板详情
     *
     * @param id 报表模板详情主键
     * @return 结果
     */
    int deleteReportTemplateDetailById(Long id);

    /**
     * 批量删除报表模板详情
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteReportTemplateDetailByIds(Long[] ids);
    
    /**
     * 删除报表模板详情
     *
     * @param reportCode 报表模板编码
     * @return 结果
     */
    int deleteReportTemplateDetailByReportCode(String reportCode);
    
    /**
     * 删除报表模板详情
     *
     * @param reportCodes 报表模板编码
     * @return 结果
     */
    int deleteReportTemplateDetailByReportCodes(String [] reportCodes);
}
