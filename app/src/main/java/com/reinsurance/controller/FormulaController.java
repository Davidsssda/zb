package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.FormulaDTO;
import com.reinsurance.dto.FormulaItemDTO;
import com.reinsurance.dto.LiabilityFormulaDTO;
import com.reinsurance.query.FormulaItemQuery;
import com.reinsurance.query.FormulaQuery;
import com.reinsurance.query.LiabilityFormulaQuery;
import com.reinsurance.service.IFormulaService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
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
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;

/**
 * 计算公式Controller
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@Api(tags = "计算公式管理")
@Validated
@RestController
@RequestMapping("/reinsurance/formula")
public class FormulaController extends BaseController
{
    @Autowired
    private IFormulaService formulaService;

    @ApiOperation(value = "查询公式配置列表（分页）", response = FormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:list')")
    @GetMapping("/list")
    public TableDataInfo list(FormulaQuery formulaQuery)
    {
        startPage();
        List<FormulaDTO> list = formulaService.selectFormulaList(formulaQuery);
        return getDataTable(list);
    }

    @ApiOperation(value = "导出公式配置列表", response = FormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:export')")
    @Log(title = "公式配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FormulaQuery formulaQuery)
    {
        List<FormulaDTO> list = formulaService.selectFormulaList(formulaQuery);
        ExcelUtil<FormulaDTO> util = new ExcelUtil<>(FormulaDTO.class);
        util.exportExcel(response, list, "计算公式数据");
    }

    @ApiOperation(value = "获取公式配置详细信息", response = FormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(formulaService.selectFormulaById(id));
    }

    @ApiOperation(value = "新增公式配置", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:add')")
    @Log(title = "公式配置", businessType = BusinessType.INSERT)
    @PostMapping
    public Result add(@RequestBody FormulaDTO formulaDTO)
    {
        return toAjax(formulaService.insertFormula(formulaDTO));
    }

    @ApiOperation(value = "修改公式配置", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:update')")
    @Log(title = "公式配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public Result edit(@RequestBody FormulaDTO formulaDTO)
    {
        return toAjax(formulaService.updateFormula(formulaDTO));
    }

    @ApiOperation(value = "删除公式配置（批量删除）", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:remove')")
    @Log(title = "公式配置", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids)
    {
        return toAjax(formulaService.deleteFormulaByIds(ids));
    }
    
    @ApiOperation(value = "查询计算项列表（分页）", response = FormulaItemDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:list')")
    @GetMapping("/item/list")
    public TableDataInfo listItem(FormulaItemQuery formulaItemQuery)
    {
        startPage();
        List<FormulaItemDTO> list = formulaService.selectFormulaItemList(formulaItemQuery);
        return getDataTable(list);
    }

    @ApiOperation(value = "导出计算项列表", response = FormulaItemDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:export')")
    @Log(title = "计算项", businessType = BusinessType.EXPORT)
    @PostMapping("/item/export")
    public void exportItem(HttpServletResponse response, FormulaItemQuery formulaItemQuery)
    {
        List<FormulaItemDTO> list = formulaService.selectFormulaItemList(formulaItemQuery);
        ExcelUtil<FormulaItemDTO> util = new ExcelUtil<FormulaItemDTO>(FormulaItemDTO.class);
        util.exportExcel(response, list, "公式项数据");
    }

    @ApiOperation(value = "获取计算项详细信息", response = FormulaItemDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:query')")
    @GetMapping(value = "/item/{id}")
    public Result getItemInfo(@PathVariable("id") Long id)
    {
        return Result.success(formulaService.selectFormulaItemById(id));
    }

    @ApiOperation(value = "新增计算项", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:add')")
    @Log(title = "计算项", businessType = BusinessType.INSERT)
    @PostMapping("/item")
    public Result addItem(@RequestBody FormulaItemDTO formulaItemDTO)
    {
        return toAjax(formulaService.insertFormulaItem(formulaItemDTO));
    }

    @ApiOperation(value = "修改计算项", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:update')")
    @Log(title = "计算项", businessType = BusinessType.UPDATE)
    @PutMapping("/item")
    public Result editItem(@RequestBody FormulaItemDTO formulaItemDTO)
    {
        return toAjax(formulaService.updateFormulaItem(formulaItemDTO));
    }

    @ApiOperation(value = "删除计算项", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaItem:remove')")
    @Log(title = "计算项", businessType = BusinessType.DELETE)
	@DeleteMapping("/item/{ids}")
    public Result removeItem(@PathVariable Long[] ids)
    {
        return toAjax(formulaService.deleteFormulaItemByIds(ids));
    }
    
    @ApiOperation(value = "查询险种公式列表（分页）", response = LiabilityFormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formula:list')")
    @GetMapping("/liability/list")
    public TableDataInfo listLiability(LiabilityFormulaQuery liabilityFormulaQuery)
    {
        startPage();
        List<LiabilityFormulaDTO> list = formulaService.selectLiabilityFormulaList(liabilityFormulaQuery);
        return getDataTable(list);
    }

    @ApiOperation(value = "导出险种公式列表", response = LiabilityFormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaLiability:export')")
    @Log(title = "险种公式", businessType = BusinessType.EXPORT)
    @PostMapping("/liability/export")
    public void exportLiability(HttpServletResponse response, LiabilityFormulaQuery liabilityFormulaQuery)
    {
        List<LiabilityFormulaDTO> list = formulaService.selectLiabilityFormulaList(liabilityFormulaQuery);
        ExcelUtil<LiabilityFormulaDTO> util = new ExcelUtil<LiabilityFormulaDTO>(LiabilityFormulaDTO.class);
        util.exportExcel(response, list, "险种公式数据");
    }

    @ApiOperation(value = "获取险种公式详细信息", response = LiabilityFormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaLiability:query')")
    @GetMapping(value = "/liability/{id}")
    public Result getLiabilityInfo(@PathVariable("id") Long id)
    {
        return Result.success(formulaService.selectLiabilityFormulaById(id));
    }

    @ApiOperation(value = "新增险种公式", response = LiabilityFormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaLiability:add')")
    @Log(title = "险种公式", businessType = BusinessType.INSERT)
    @PostMapping("/liability")
    public Result addLiability(@RequestBody LiabilityFormulaDTO liabilityFormulaDTO)
    {
        return toAjax(formulaService.insertLiabilityFormula(liabilityFormulaDTO));
    }

    @ApiOperation(value = "修改险种公式", response = LiabilityFormulaDTO.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaLiability:update')")
    @Log(title = "险种公式", businessType = BusinessType.UPDATE)
    @PutMapping("/liability")
    public Result editLiability(@RequestBody LiabilityFormulaDTO liabilityFormulaDTO)
    {
        return toAjax(formulaService.updateLiabilityFormula(liabilityFormulaDTO));
    }

    @ApiOperation(value = "删除险种公式", response = Integer.class)
    @PreAuthorize("@ss.hasPermi('reinsurance:formulaLiability:remove')")
    @Log(title = "险种公式", businessType = BusinessType.DELETE)
	@DeleteMapping("/liability/{ids}")
    public Result removeLiability(@PathVariable Long[] ids)
    {
        return toAjax(formulaService.deleteLiabilityFormulaByIds(ids));
    }
}
