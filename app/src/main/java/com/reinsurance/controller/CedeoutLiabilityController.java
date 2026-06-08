package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.CedeoutLiabilityDTO;
import com.reinsurance.query.CedeoutLiabilityQuery;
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

import com.reinsurance.service.ICedeoutLiabilityService;

/**
 * 累计风险保额 Controller
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Validated
@RestController
@RequestMapping("/reinsurance/cedeoutLiability")
public class CedeoutLiabilityController extends BaseController
{
    @Autowired
    private ICedeoutLiabilityService cedeoutLiabilityService;

    /**
     * 查询分保责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutLiabilityQuery cedeoutLiabilityQuery)
    {
        startPage();
        List<CedeoutLiabilityDTO> list = cedeoutLiabilityService.selectCedeoutLiabilityList(cedeoutLiabilityQuery);
        return getDataTable(list);
    }

    /**
     * 查询分保责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:list')")
    @GetMapping("/getLiabilityCodeList")
    public Result getLiabilityCodeList()
    {
        CedeoutLiabilityQuery cedeoutLiabilityQuery = new CedeoutLiabilityQuery();
        List<CedeoutLiabilityDTO> list = cedeoutLiabilityService.selectCedeoutLiabilityList(cedeoutLiabilityQuery);
        return Result.success(list);
    }

    /**
     * 导出分保责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:export')")
    @Log(title = "分保责任", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutLiabilityQuery cedeoutLiabilityQuery)
    {
        List<CedeoutLiabilityDTO> list = cedeoutLiabilityService.selectCedeoutLiabilityList(cedeoutLiabilityQuery);
        ExcelUtil<CedeoutLiabilityDTO> util = new ExcelUtil<>(CedeoutLiabilityDTO.class);
        util.exportExcel(response, list, "分保责任数据");
    }

    /**
     * 获取分保责任详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(cedeoutLiabilityService.selectCedeoutLiabilityById(id));
    }

    /**
     * 新增分保责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:add')")
    @Log(title = "分保责任", businessType = BusinessType.INSERT)
    @PostMapping
    public Result add(@RequestBody @Validated(CedeoutLiabilityDTO.Add.class) CedeoutLiabilityDTO cedeoutLiabilityDTO) {
        int n = cedeoutLiabilityService.insertCedeoutLiability(cedeoutLiabilityDTO);
        if(n == -1){
            return Result.error("累计风险名称或编码已存在!");
        }
        return Result.success(n);
    }

    /**
     * 修改分保责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:edit')")
    @Log(title = "分保责任", businessType = BusinessType.UPDATE)
    @PutMapping
    public Result edit(@RequestBody @Validated(CedeoutLiabilityDTO.Update.class) CedeoutLiabilityDTO cedeoutLiabilityDTO)
    {
        int n = cedeoutLiabilityService.updateCedeoutLiability(cedeoutLiabilityDTO);
        if(n == -1){
            return Result.error("累计风险编码已存在!");
        }
        if(n == -2){
            return Result.error("已被再保方案绑定,不可删除!");
        }
        return Result.success(n);
    }

    /**
     * 删除分保责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:cedeoutLiability:remove')")
    @Log(title = "分保责任", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids) {
        int n = cedeoutLiabilityService.deleteCedeoutLiabilityById(ids[0]);
        if(n == -1){
            return Result.error("已被再保方案绑定,不可删除!");
        }
        return Result.success();
    }
}
