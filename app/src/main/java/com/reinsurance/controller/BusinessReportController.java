package com.reinsurance.controller;

import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.reinsurance.query.BusinessReportQuery;
import com.reinsurance.service.IBusinessReportService;
import com.reinsurance.dto.ReportDataDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/reinsurance/businessReport")
public class BusinessReportController extends BaseController {

    @Autowired
    private IBusinessReportService businessReportService;

    /**
     * 报表统计生成
     */
    @GetMapping("/reportStatistics")
    @PreAuthorize("@ss.hasPermi('reinsurance:businessReport:reportStatistics')")
    public void reportStatistics(BusinessReportQuery query) {
        businessReportService.reportStatistics(query);
    }

    /**
     * 查询业务报表统计记录
     */
    @GetMapping("/reportList")
    @PreAuthorize("@ss.hasPermi('reinsurance:businessReport:reportList')")
    public TableDataInfo businessReportList(BusinessReportQuery query) {
        startPage();
        List<ReportDataDTO> resultList =  businessReportService.reportList(query);
        return getDataTable(resultList);
    }

    /**
     * 导出业务报表统计记录
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:businessReport:export')")
    @Log(title = "再保公司", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void exportBusinessReportList(BusinessReportQuery query, HttpServletResponse response) {
        List<ReportDataDTO> resultList =  businessReportService.reportList(query);
        ExcelUtil<ReportDataDTO> util = new ExcelUtil<>(ReportDataDTO.class);
        util.exportExcel(response, resultList, "业务报表统计记录");
    }

    /**
     * 删除记录
     * @param id
     * @return
     */
    @DeleteMapping("/reportDelete/{id}")
    public Result businessReportDelete(@PathVariable Long id) {
        businessReportService.reportDelete(id);
        return Result.success();
    }

}
