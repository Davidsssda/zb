package com.reinsurance.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jd.lightning.common.annotation.Anonymous;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.reinsurance.query.ReportDataQuery;
import com.reinsurance.query.ReportTemplateQuery;
import com.reinsurance.dto.ReportDataDTO;
import com.reinsurance.dto.ReportTemplateDTO;
import com.reinsurance.service.IReportService;
import com.jd.lightning.common.core.page.TableDataInfo;

/**
 * 报表模板Controller
 *
 * @author admin
 * @date 2024-06-04
 */
@RestController
@RequestMapping("/reinsurance/report")
public class ReportController extends BaseController {
	
    @Autowired
    private IReportService reportService;

	/**
	 * 查询报表模板列表
	 */
	@PreAuthorize("@ss.hasPermi('reinsurance:reportTemplate:list')")
	@GetMapping("/template/list")
    public TableDataInfo list(ReportTemplateQuery reportTemplateQuery) {
        startPage();
        List<ReportTemplateDTO> list = reportService.selectReportTemplateList(reportTemplateQuery);
        return getDataTable(list);
    }

    /**
     * 获取报表模板详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:reportTemplate:query')")
    @GetMapping(value = "/template/{id}")
    public Result getInfo(@PathVariable("id") Long id) {
        ReportTemplateDTO reportTemplateDTO = reportService.selectReportTemplateById(id);
    	if(reportTemplateDTO != null) {
    		reportTemplateDTO.setCheckedColumnList(reportService.selectReportCheckedColumn(reportTemplateDTO.getReportCode()));
    	}
        return Result.success(reportTemplateDTO);
    }
    
    /**
     * 获取再保报表的模板可选列
     */
    @Anonymous
    @GetMapping(value = "/template/column")
    public Result getColumn() {
        return Result.success(reportService.getReInsuranceReportColumn());
    }

    /**
     * 新增报表模板
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:reportTemplate:add')")
    @Log(title = "报表模板", businessType = BusinessType.INSERT)
    @PostMapping("/template")
    public Result add(@RequestBody ReportTemplateDTO reportTemplateDTO) {
    	reportTemplateDTO.setCreateBy(this.getUsername());
        return toAjax(reportService.insertReportTemplate(reportTemplateDTO));
    }

    /**
     * 修改报表模板
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:reportTemplate:edit')")
    @Log(title = "报表模板", businessType = BusinessType.UPDATE)
    @PutMapping("/template")
    public Result edit(@RequestBody ReportTemplateDTO reportTemplateDTO) {
    	reportTemplateDTO.setUpdateBy(this.getUsername());
        return toAjax(reportService.updateReportTemplate(reportTemplateDTO));
    }
    

    /**
     * 删除报表模板
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:reportTemplate:remove')")
    @Log(title = "报表模板", businessType = BusinessType.DELETE)
    @DeleteMapping("/template/{ids}")
    public Result remove(@PathVariable Long[] ids) {
        return toAjax(reportService.deleteReportTemplateByIds(ids));
    }
    
    /**
     * 新增报表统计
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:report:add')")
    @Log(title = "报表统计", businessType = BusinessType.INSERT)
    @PostMapping("/statistics")
    public Result statistics(@RequestBody ReportDataDTO reportDataDTO) {
    	reportDataDTO.setCreateBy(this.getUsername());
        return toAjax(reportService.reInsuranceReportStatistics(reportDataDTO));
    }
    
    /**
     * 新增报表统计
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:report:list')")
    @GetMapping("/list")
    public TableDataInfo list(ReportDataQuery reportDataQuery) {
    	startPage();
    	List<ReportDataDTO> list = reportService.selectReportDataList(reportDataQuery);
        return getDataTable(list);
    }
    
}
