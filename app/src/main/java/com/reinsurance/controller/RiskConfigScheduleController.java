package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.RiskConfigScheduleDTO;
import com.reinsurance.query.RiskConfigScheduleQuery;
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

import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;

import com.reinsurance.service.IRiskConfigScheduleService;


/**
 * 险种配置进度Controller
 * @author wuzichang
 * @date 2024-03-21
 */
@RestController
@RequestMapping("/reinsurance/riskConfigSchedule")
public class RiskConfigScheduleController extends BaseController
{
    @Autowired
    private IRiskConfigScheduleService riskConfigScheduleService;

    /**
     * 查询险种配置进度列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:list')")
    @GetMapping("/list")
    public Result list(RiskConfigScheduleQuery riskConfigScheduleQuery) {
        List<RiskConfigScheduleDTO> list = riskConfigScheduleService.selectRiskConfigScheduleList(riskConfigScheduleQuery);
        return Result.success(list);
    }

    /**
     * 导出险种配置进度列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:export')")
    @Log(title = "险种配置进度", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, RiskConfigScheduleQuery riskConfigScheduleQuery)
    {
        List<RiskConfigScheduleDTO> list = riskConfigScheduleService.selectRiskConfigScheduleList(riskConfigScheduleQuery);
        ExcelUtil<RiskConfigScheduleDTO> util = new ExcelUtil<RiskConfigScheduleDTO>(RiskConfigScheduleDTO.class);
        util.exportExcel(response, list, "险种配置进度数据");
    }

    /**
     * 获取险种配置进度详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(riskConfigScheduleService.selectRiskConfigScheduleById(id));
    }

    /**
     * 新增险种配置进度
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:add')")
    @Log(title = "险种配置进度", businessType = BusinessType.INSERT)
    @PostMapping
    public Result add(@RequestBody RiskConfigScheduleDTO riskConfigScheduleDTO)
    {
        return toAjax(riskConfigScheduleService.insertRiskConfigSchedule(riskConfigScheduleDTO));
    }

    /**
     * 修改险种配置进度
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:edit')")
    @Log(title = "险种配置进度", businessType = BusinessType.UPDATE)
    @PutMapping
    public Result edit(@RequestBody RiskConfigScheduleDTO riskConfigScheduleDTO)
    {
        return toAjax(riskConfigScheduleService.updateRiskConfigSchedule(riskConfigScheduleDTO));
    }

    /**
     * 删除险种配置进度
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:riskConfigSchedule:remove')")
    @Log(title = "险种配置进度", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids)
    {
        return toAjax(riskConfigScheduleService.deleteRiskConfigScheduleByIds(ids));
    }
}
