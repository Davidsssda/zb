package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.reinsurance.dto.ImportDataLogDetailDTO;
import com.reinsurance.query.ImportDataConfigExportQuery;
import com.reinsurance.query.ImportDataConfigQuery;
import com.reinsurance.query.ImportDataLogDetailQuery;
import com.reinsurance.query.ImportDataLogQuery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;

import com.reinsurance.dto.ImportDataConfigDTO;
import com.reinsurance.dto.ImportDataLogDTO;
import com.reinsurance.service.IImportDataService;
import org.springframework.web.multipart.MultipartFile;


/**
 * 导入导出数据配置Controller
 * 
 * @author wuzichang
 * @date 2024-03-21
 */
@Api(tags = "配置信息导入导出管理")
@RestController
@RequestMapping("/reinsurance/importData")
public class ImportDataController extends BaseController
{
    @Autowired
    private IImportDataService importDataService;

    @ApiOperation(value = "查询配置信息导入导出列表（分页）", response = ImportDataConfigDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:list')")
    @GetMapping("/config/list")
    public TableDataInfo listConfig(ImportDataConfigQuery importDataConfigQuery)
    {
        startPage();
        List<ImportDataConfigDTO> list = importDataService.selectImportDataConfigList(importDataConfigQuery);
        return getDataTable(list);
    }

    @ApiOperation(value = "导出数据配置")
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:export')")
    @Log(title = "导入导出数据配置", businessType = BusinessType.EXPORT)
    @PostMapping("/config/export")
    public void exportDataConfig(@Valid ImportDataConfigExportQuery importDataConfigQuery, HttpServletResponse response)
    {
        importDataService.exportDataConfig(importDataConfigQuery, response);
    }

    @ApiOperation(value = "导入数据配置")
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:import')")
    @PostMapping("/importDataConfig")
    public Result importDataConfig(@RequestParam("file") MultipartFile file) {
        return importDataService.importDataConfig(file);
    }

    /**
     * 获取导入导出数据配置详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:query')")
    @GetMapping(value = "/config/{id}")
    public Result getConfigInfo(@PathVariable("id") Long id)
    {
        return Result.success(importDataService.selectImportDataConfigById(id));
    }

    /**
     * 新增导入导出数据配置
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:add')")
    @Log(title = "导入导出数据配置", businessType = BusinessType.INSERT)
    @PostMapping("/config")
    public Result addConfig(@RequestBody ImportDataConfigDTO importDataConfigDTO)
    {
        return toAjax(importDataService.insertImportDataConfig(importDataConfigDTO));
    }

    /**
     * 修改导入导出数据配置
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:edit')")
    @Log(title = "导入导出数据配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public Result editConfig(@RequestBody ImportDataConfigDTO importDataConfigDTO)
    {
        return toAjax(importDataService.updateImportDataConfig(importDataConfigDTO));
    }

    /**
     * 删除导入导出数据配置
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:remove')")
    @Log(title = "导入导出数据配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/config/{ids}")
    public Result removeConfig(@PathVariable Long[] ids)
    {
        return toAjax(importDataService.deleteImportDataConfigByIds(ids));
    }
    
    /**
     * 查询导入配置数据操作日志列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:list')")
    @GetMapping("/log/list")
    public TableDataInfo listLog(ImportDataLogQuery importDataLogQuery)
    {
        startPage();
        List<ImportDataLogDTO> list = importDataService.selectImportDataLogList(importDataLogQuery);
        return getDataTable(list);
    }

    /**
     * 导出导入配置数据操作日志列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:export')")
    @Log(title = "导入配置数据操作日志", businessType = BusinessType.EXPORT)
    @PostMapping("/log/export")
    public void exportLog(HttpServletResponse response, ImportDataLogQuery importDataLogQuery)
    {
        List<ImportDataLogDTO> list = importDataService.exportImportDataLogList(importDataLogQuery);
        ExcelUtil<ImportDataLogDTO> util = new ExcelUtil<>(ImportDataLogDTO.class);
        util.exportExcel(response, list, "导入配置数据操作日志数据");
    }

    /**
     * 获取导入配置数据操作日志详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:query')")
    @GetMapping(value = "/log/{id}")
    public Result getLogInfo(@PathVariable("id") Long id)
    {
        return Result.success(importDataService.selectImportDataLogById(id));
    }

    /**
     * 新增导入配置数据操作日志
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:add')")
    @Log(title = "导入配置数据操作日志", businessType = BusinessType.INSERT)
    @PostMapping("/log")
    public Result addLog(@RequestBody ImportDataLogDTO importDataLogDTO)
    {
        return toAjax(importDataService.insertImportDataLog(importDataLogDTO));
    }

    /**
     * 修改导入配置数据操作日志
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:edit')")
    @Log(title = "导入配置数据操作日志", businessType = BusinessType.UPDATE)
    @PutMapping("/log")
    public Result editLog(@RequestBody ImportDataLogDTO importDataLogDTO)
    {
        return toAjax(importDataService.updateImportDataLog(importDataLogDTO));
    }

    /**
     * 删除导入配置数据操作日志
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:remove')")
    @Log(title = "导入配置数据操作日志", businessType = BusinessType.DELETE)
	@DeleteMapping("/log/{ids}")
    public Result removeLog(@PathVariable Long[] ids)
    {
        return toAjax(importDataService.deleteImportDataLogByIds(ids));
    }
    
    /**
     * 查询导入配置数据操作日志明细列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:list')")
    @GetMapping("/log/detail/list")
    public TableDataInfo listLogDetail(ImportDataLogDetailQuery importDataLogDetailQuery)
    {
        startPage();
        List<ImportDataLogDetailDTO> list = importDataService.selectImportDataLogDetailList(importDataLogDetailQuery);
        return getDataTable(list);
    }

    /**
     * 导出导入配置数据操作日志明细列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:export')")
    @Log(title = "导入配置数据操作日志明细", businessType = BusinessType.EXPORT)
    @PostMapping("/log/detail/export")
    public void exportLogDetail(HttpServletResponse response, ImportDataLogDetailQuery importDataLogDetailQuery)
    {
        List<ImportDataLogDetailDTO> list = importDataService.selectImportDataLogDetailList(importDataLogDetailQuery);
        ExcelUtil<ImportDataLogDetailDTO> util = new ExcelUtil<ImportDataLogDetailDTO>(ImportDataLogDetailDTO.class);
        util.exportExcel(response, list, "导入配置数据操作日志明细数据");
    }

    /**
     * 获取导入配置数据操作日志明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:query')")
    @GetMapping(value = "/log/detail/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(importDataService.selectImportDataLogDetailById(id));
    }

    /**
     * 新增导入配置数据操作日志明细
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:add')")
    @Log(title = "导入配置数据操作日志明细", businessType = BusinessType.INSERT)
    @PostMapping("/log/detail")
    public Result addLogDetail(@RequestBody ImportDataLogDetailDTO importDataLogDetailDTO)
    {
        return toAjax(importDataService.insertImportDataLogDetail(importDataLogDetailDTO));
    }

    /**
     * 修改导入配置数据操作日志明细
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:edit')")
    @Log(title = "导入配置数据操作日志明细", businessType = BusinessType.UPDATE)
    @PutMapping("/log/detail")
    public Result editLogDetail(@RequestBody ImportDataLogDetailDTO importDataLogDetailDTO)
    {
        return toAjax(importDataService.updateImportDataLogDetail(importDataLogDetailDTO));
    }

    /**
     * 删除导入配置数据操作日志明细
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:importData:remove')")
    @Log(title = "导入配置数据操作日志明细", businessType = BusinessType.DELETE)
	@DeleteMapping("/log/detail/{ids}")
    public Result removeLogDetail(@PathVariable Long[] ids)
    {
        return toAjax(importDataService.deleteImportDataLogDetailByIds(ids));
    }

    @ApiOperation(value = "（验证成功）配置信息导入导出", response = ImportDataConfigDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:import')")
    @GetMapping("/validateSuccess/{id}")
    public Result validateSuccess(@PathVariable Long id) {
        importDataService.validateSuccess(id);
        return Result.success();
    }

    @ApiOperation(value = "（版本回退）配置信息导入导出", response = ImportDataConfigDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:importDataConfig:import')")
    @GetMapping("/validateBack/{id}")
    public Result validateBack(@PathVariable Long id) {
        importDataService.validateBack(id);
        return Result.success();
    }

}
