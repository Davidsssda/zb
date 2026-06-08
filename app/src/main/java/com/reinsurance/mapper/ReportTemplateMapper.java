package com.reinsurance.mapper;

import java.util.List;

import com.reinsurance.domain.ReportTemplateEntity;
import com.reinsurance.query.ReportTemplateQuery;

/**
 * 报表模板Mapper接口
 *
 * @author admin
 * @date 2024-06-04
 */
public interface ReportTemplateMapper {
    /**
     * 查询报表模板
     *
     * @param id 报表模板主键
     * @return 报表模板
     */
    ReportTemplateEntity selectReportTemplateById(Long id);
    
    /**
     * 查询报表模板
     *
     * @param ids 报表模板主键
     * @return 报表模板
     */
    List<ReportTemplateEntity> selectReportTemplateByIds(Long [] ids);
    
    
    /**
     * 查询报表模板
     * @param reportCode 报表模板编码
     * @return 报表模板
     */
    ReportTemplateEntity selectReportTemplateByReportCode(String reportCode);
    
    /**
     * 查询报表模板列表
     *
     * @param reportTemplateQuery 报表模板
     * @return 报表模板集合
     */
    List<ReportTemplateEntity> selectReportTemplateList(ReportTemplateQuery reportTemplateQuery);

    /**
     * 新增报表模板
     *
     * @param reportTemplateEntity 报表模板
     * @return 结果
     */
    int insertReportTemplate(ReportTemplateEntity reportTemplateEntity);

    /**
     * 修改报表模板
     *
     * @param reportTemplateEntity 报表模板
     * @return 结果
     */
    int updateReportTemplate(ReportTemplateEntity reportTemplateEntity);

    /**
     * 删除报表模板
     *
     * @param id 报表模板主键
     * @return 结果
     */
    int deleteReportTemplateById(Long id);

    /**
     * 批量删除报表模板
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteReportTemplateByIds(Long[] ids);
}
