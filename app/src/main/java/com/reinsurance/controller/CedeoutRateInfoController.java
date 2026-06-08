package com.reinsurance.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.CedeoutRateDataImportDTO;
import com.reinsurance.dto.CedeoutRateInfoDTO;
import com.reinsurance.enums.CedeoutEnums;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.reinsurance.dto.CedeoutRateDataDTO;
import com.reinsurance.query.CedeoutRateInfoQuery;
import com.reinsurance.service.ICedeoutRateInfoService;
import org.springframework.web.multipart.MultipartFile;

/**
 * 费率维护 Controller
 * 
 * @author wuzichang
 * @date 2024-03-20
 */
@Validated
@RestController
@RequestMapping("/reinsurance/rate")
public class CedeoutRateInfoController extends BaseController
{
    @Autowired
    private ICedeoutRateInfoService cedeoutRateInfoService;

    /**
     * 查询费率信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutRateInfoQuery cedeoutRateInfoQuery)
    {
        startPage();
        List<CedeoutRateInfoDTO> list = cedeoutRateInfoService.selectCedeoutRateInfoList(cedeoutRateInfoQuery);
        return getDataTable(list);
    }

    /**
     * 查询费率信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:list')")
    @GetMapping("/getRateCodeList")
    public Result getRateCodeList()
    {
        CedeoutRateInfoQuery cedeoutRateInfoQuery = new CedeoutRateInfoQuery();
        List<CedeoutRateInfoDTO> list = cedeoutRateInfoService.selectCedeoutRateInfoList(cedeoutRateInfoQuery);
        return Result.success(list);
    }

    /**
     * 查询费率信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:list')")
    @GetMapping("/getRateCodeListByType")
    public Result getRateCodeListByType() {
        CedeoutRateInfoQuery cedeoutRateInfoQuery = new CedeoutRateInfoQuery();
        cedeoutRateInfoQuery.setIsDel(CedeoutEnums.否.getValue());
        cedeoutRateInfoQuery.setStatus(CedeoutEnums.状态_有效.getValue());
        List<CedeoutRateInfoDTO> list = cedeoutRateInfoService.selectCedeoutRateInfoList(cedeoutRateInfoQuery);
        Map<Integer, List<CedeoutRateInfoDTO>> listMap = list.stream().collect(Collectors.groupingBy(x -> x.getRateType()));
        return Result.success(listMap);
    }

    /**
     * 查询费率信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:list')")
    @GetMapping("/updateRateStatus/{id}")
    public Result updateRateStatus(@PathVariable("id") Long id) {
        CedeoutRateInfoDTO dto = new CedeoutRateInfoDTO();
        dto.setId(id);
        dto.setStatus(CedeoutEnums.状态_有效.getValue());
        cedeoutRateInfoService.updateCedeoutRateInfo(dto);
        return Result.success();
    }

    /**
     * 导出费率信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:export')")
    @Log(title = "费率信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutRateInfoQuery cedeoutRateInfoQuery)
    {
        List<CedeoutRateInfoDTO> list = cedeoutRateInfoService.selectCedeoutRateInfoList(cedeoutRateInfoQuery);
        ExcelUtil<CedeoutRateInfoDTO> util = new ExcelUtil<CedeoutRateInfoDTO>(CedeoutRateInfoDTO.class);
        util.exportExcel(response, list, "费率信息数据");
    }

    /**
     * 获取费率信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(cedeoutRateInfoService.selectCedeoutRateInfoById(id));
    }

    /**
     * 获取费率信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:query')")
    @GetMapping(value = "/updateRateCode/{id}")
    public Result updateRateCode(@PathVariable("id") Long id) {
        return Result.success(cedeoutRateInfoService.selectCedeoutRateInfoById(id));
    }

    /**
     * 获取费率信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:list')")
    @GetMapping(value = "/data/list")
    public TableDataInfo getDataInfoList(CedeoutRateInfoQuery cedeoutRateInfoQuery)
    {
        startPage();
        List<CedeoutRateDataDTO> list = cedeoutRateInfoService.selectCedeoutRateDataByRateId(cedeoutRateInfoQuery);
        return getDataTable(list);
    }

    /**
     * 导入费率数据列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:import')")
    @PostMapping("/data/import")
    public Result importData(@RequestParam("file") MultipartFile file, @RequestParam("rateCode") String rateCode) {
        try {
            ExcelUtil<CedeoutRateDataDTO> util = new ExcelUtil<>(CedeoutRateDataDTO.class);
            List<CedeoutRateDataDTO> cedeoutRateExcelDTOList = util.importExcel(file.getInputStream());
            cedeoutRateInfoService.insertCedeoutRateDataBatch(cedeoutRateExcelDTOList,rateCode);
        }catch (Exception e){
            e.printStackTrace();
        }
        return Result.success();
    }

    /**
     * 导出费率数据列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:export')")
    @Log(title = "费率数据", businessType = BusinessType.EXPORT)
    @PostMapping("/data/export")
    public void exportData(HttpServletResponse response, CedeoutRateInfoQuery cedeoutRateInfoQuery)
    {
        List<CedeoutRateDataDTO> list = cedeoutRateInfoService.selectCedeoutRateDataByRateId(cedeoutRateInfoQuery);
        ExcelUtil<CedeoutRateDataDTO> util = new ExcelUtil<>(CedeoutRateDataDTO.class);
        util.exportExcel(response, list, "费率数据数据");
    }

    /**
     * 新增费率信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:add')")
    @Log(title = "费率信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public Result add(@RequestBody @Validated(CedeoutRateInfoDTO.Add.class) CedeoutRateInfoDTO cedeoutRateInfoDTO)
    {
        return toAjax(cedeoutRateInfoService.insertCedeoutRateInfo(cedeoutRateInfoDTO));
    }

    /**
     * 修改费率信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:edit')")
    @Log(title = "费率信息", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    public Result edit(@RequestBody @Validated(CedeoutRateInfoDTO.Update.class) CedeoutRateInfoDTO cedeoutRateInfoDTO) {
        int n = cedeoutRateInfoService.updateCedeoutRateInfo(cedeoutRateInfoDTO);
        if(n == -1){
            return Result.error("已被再保方案绑定,不可删除!");
        }
        return Result.success();
    }

    /**
     * 删除费率信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:remove')")
    @Log(title = "费率信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids) {
        int n = cedeoutRateInfoService.deleteCedeoutRateInfoById(ids[0]);
        if(n == -1){
            return Result.error("已被再保方案绑定,不可删除!");
        }
        return Result.success();
    }


    /**
     * 新增费率数据
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:add')")
    @Log(title = "费率数据", businessType = BusinessType.INSERT)
    @PostMapping("/data/add")
    public Result addData(@RequestBody CedeoutRateDataDTO cedeoutRateDataDTO)
    {
        return toAjax(cedeoutRateInfoService.insertCedeoutRateData(cedeoutRateDataDTO));
    }

    /**
     * 修改费率数据
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:edit')")
    @Log(title = "费率数据", businessType = BusinessType.UPDATE)
    @PutMapping("/data/edit")
    public Result editData(@RequestBody CedeoutRateDataDTO cedeoutRateDataDTO)
    {
        return toAjax(cedeoutRateInfoService.updateCedeoutRateData(cedeoutRateDataDTO));
    }

    /**
     * 删除费率数据
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:rate:remove')")
    @Log(title = "费率数据", businessType = BusinessType.DELETE)
	@DeleteMapping("/data/{ids}")
    public Result removeData(@PathVariable Long[] ids)
    {
        return toAjax(cedeoutRateInfoService.deleteCedeoutRateDataByIds(ids));
    }

    /**
     * 导入费率数据
     */
    @PostMapping({"/data/importTemplate"})
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<CedeoutRateDataImportDTO> util = new ExcelUtil<CedeoutRateDataImportDTO>(CedeoutRateDataImportDTO.class);
        util.importTemplateExcel(response, "费率数据模板");
    }

}
