package com.reinsurance.controller;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.reinsurance.dto.CedeoutFacultativeCedeoutTypeDTO;
import com.reinsurance.dto.CedeoutFacultativeDTO;
import com.reinsurance.query.CedeoutFacultativeQuery;
import com.reinsurance.service.ICedeoutFacultativeService;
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
import com.jd.lightning.common.core.page.TableDataInfo;
import java.util.List;

/**
 * 临分数据Controller
 *
 * @author admin
 * @date 2024-05-31
 */
@RestController
@RequestMapping("/lightning/facultative")
public class CedeoutFacultativeController extends BaseController {

    @Autowired
    private ICedeoutFacultativeService cedeoutFacultativeService;

    /**
     * 查询临分数据列表
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutFacultativeQuery cedeoutFacultativeQuery) {
        startPage();
        List<CedeoutFacultativeDTO> list = cedeoutFacultativeService.selectCedeoutFacultativeList(cedeoutFacultativeQuery);
        return getDataTable(list);
    }

    /**
     * 导出临分数据列表
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:export')")
    @Log(title = "临分数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutFacultativeQuery CedeoutFacultativeQuery) {
        List<CedeoutFacultativeDTO> list = cedeoutFacultativeService.selectCedeoutFacultativeList(CedeoutFacultativeQuery);
        ExcelUtil<CedeoutFacultativeDTO> util = new ExcelUtil<>(CedeoutFacultativeDTO.class);
        util.exportExcel(response, list, "临分数据数据");
    }

    /**
     * 获取临分数据详细信息
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id) {
        return Result.success(cedeoutFacultativeService.selectCedeoutFacultativeById(id));
    }

    /**
     * 新增临分数据
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:add')")
    @Log(title = "临分数据", businessType = BusinessType.INSERT)
    @PostMapping
    public Result add(@RequestBody CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        return toAjax(cedeoutFacultativeService.insertCedeoutFacultative(cedeoutFacultativeDTO));
    }

    /**
     * 修改临分数据
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:edit')")
    @Log(title = "临分数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public Result edit(@RequestBody CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        return toAjax(cedeoutFacultativeService.updateCedeoutFacultative(cedeoutFacultativeDTO));
    }

    /**
     * 删除临分数据
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:remove')")
    @Log(title = "临分数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids) {
        return toAjax(cedeoutFacultativeService.deleteCedeoutFacultativeByIds(ids));
    }

    /**
     * 自留分保/合同分保/自定义方案
     */
    @PostMapping("/cedeoutType")
    public Result cedeoutType(@Valid @RequestBody CedeoutFacultativeCedeoutTypeDTO cedeoutTypeDTO) {
        cedeoutFacultativeService.cedeoutType(cedeoutTypeDTO);
        return Result.success();
    }

    /**
     * 录入完毕
     */
    @GetMapping("/inputCompleted/{ids}")
    public Result inputCompleted(@PathVariable Long[] ids) {
        cedeoutFacultativeService.inputCompleted(ids);
        return Result.success();
    }

    /**
     * 调整
     */
    @PreAuthorize("@ss.hasPermi('lightning:facultative:edit')")
    @Log(title = "临分数据", businessType = BusinessType.UPDATE)
    @PutMapping("/adjustment")
    public Result adjustment(@RequestBody CedeoutFacultativeDTO cedeoutFacultativeDTO) {
        return toAjax(cedeoutFacultativeService.adjustment(cedeoutFacultativeDTO));
    }

}
