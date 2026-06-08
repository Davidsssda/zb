package com.reinsurance.service;

import java.util.List;

import com.reinsurance.query.ReportDataQuery;
import com.reinsurance.query.ReportTemplateQuery;
import com.reinsurance.dto.ReportDataDTO;
import com.reinsurance.dto.ReportTemplateDTO;
import com.reinsurance.dto.ReportTemplateDetailDTO;

/**
 * 报表模板Service接口
 *
 * @author admin
 * @date 2024-06-04
 */
public interface IReportService {
    /**
     * 查询报表模板
     *
     * @param id 报表模板主键
     * @return 报表模板DTO
     */
    public ReportTemplateDTO selectReportTemplateById(Long id);

    /**
     * 查询报表模板列表
     *
     * @param reportTemplateQuery 报表模板Query
     * @return 报表模板DTO 集合
     */
    List<ReportTemplateDTO> selectReportTemplateList(ReportTemplateQuery reportTemplateQuery);

    /**
     * 新增报表模板
     *
     * @param reportTemplateDTO 报表模板DTO
     * @return 结果
     */
    int insertReportTemplate(ReportTemplateDTO reportTemplateDTO);

    /**
     * 修改报表模板
     *
     * @param reportTemplateDTO 报表模板DTO
     * @return 结果
     */
    int updateReportTemplate(ReportTemplateDTO reportTemplateDTO);

    /**
     * 批量删除报表模板
     *
     * @param ids 需要删除的报表模板主键集合
     * @return 结果
     */
    int deleteReportTemplateByIds(Long[] ids);

    /**
     * 删除报表模板信息
     *
     * @param id 报表模板主键
     * @return 结果
     */
    int deleteReportTemplateById(Long id);
    
    /**
     * 查询报表模板详情列表
     *
     * @param reportCode 报表模板编码
     * @return 报表模板详情DTO 集合
     */
    List<ReportTemplateDetailDTO> selectReportCheckedColumn(String reportCode);
    
    
    /**
     * 查询报表
     *
     * @param id 报表ID
     * @return 报表
     */
    ReportDataDTO selectReportDataById(Long id);

    /**
     * 查询报表列表
     *
     * @param query 报表
     * @return 报表集合
     */
    List<ReportDataDTO> selectReportDataList(ReportDataQuery query);

    /**
     * 新增
     * @param reportDataDTO
     * @return
     */
    int insertReportData(ReportDataDTO reportDataDTO);

    /**
     * 修改
     * @param reportDataDTO
     * @return
     */
    int updateReportData(ReportDataDTO reportDataDTO);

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
	 * 获取再保报表的模板可选列
	 * @return
	 */
    List<ReportTemplateDetailDTO> getReInsuranceReportColumn();
    
    /**
     * 统计报表
     * @param reportDataDTO
     */
    int reInsuranceReportStatistics(ReportDataDTO reportDataDTO);
    
}
