package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import com.reinsurance.dto.CedeoutContractLiabilityDTO;
import com.reinsurance.service.ICedeoutContractService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.reinsurance.dto.CedeoutContractDTO;
import com.reinsurance.query.CedeoutContractLiabilityQuery;
import com.reinsurance.query.CedeoutContractQuery;

/**
 * 再保合同信息维护 Controller
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
@Validated
@RestController
@RequestMapping("/reinsurance/contract")
public class CedeoutContractController extends BaseController {
    @Autowired
    private ICedeoutContractService cedeoutContractService;

    /**
     * 查询主合同再保合同列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:list')")
    @GetMapping("/mainContractCodelist")
    public Result getMainContractCodeList() {
        List<CedeoutContractDTO> list = cedeoutContractService.selectCedeoutContractCodeList();
        return Result.success(list);
    }


    /**
     * 查询再保合同列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:list')")
    @GetMapping("/getContractCodeList")
    public Result getContractCodeList() {
        CedeoutContractQuery cedeoutContractQuery = new CedeoutContractQuery();
        List<CedeoutContractDTO> list = cedeoutContractService.selectCedeoutContractList(cedeoutContractQuery);
        return Result.success(list);
    }

    /**
     * 查询再保合同列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutContractQuery cedeoutContractQuery)
    {
        startPage();
        List<CedeoutContractDTO> list = cedeoutContractService.selectCedeoutContractList(cedeoutContractQuery);
        return getDataTable(list);
    }

    /**
     * 导出再保合同列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:export')")
    @Log(title = "再保合同", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutContractQuery cedeoutContractQuery)
    {
        List<CedeoutContractDTO> list = cedeoutContractService.selectCedeoutContractList(cedeoutContractQuery);
        ExcelUtil<CedeoutContractDTO> util = new ExcelUtil<CedeoutContractDTO>(CedeoutContractDTO.class);
        util.exportExcel(response, list, "再保合同数据");
    }

    /**
     * 获取再保合同详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id) {
        return Result.success(cedeoutContractService.selectCedeoutContractById(id));
    }

    /**
     * 新增再保合同
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:add')")
    @Log(title = "再保合同", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public Result add(@RequestBody @Validated(CedeoutContractDTO.Add.class) CedeoutContractDTO cedeoutContractDTO)
    {
        int n = cedeoutContractService.insertCedeoutContract(cedeoutContractDTO);
        if(n > 0){
            return Result.success(n);
        }
        if(n == -1){
            return Result.error("再保合同编码已存在!");
        }
        if(n == -2){
            return Result.error("该再保合同已被其他合同为主约合同, 不可修改变更主附约标识!");
        }
        if(n == -3){
            return Result.error("不可绑定自己合同为主合约!");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 修改再保合同
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:edit')")
    @Log(title = "再保合同", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/edit")
    public Result edit(@RequestBody @Validated(CedeoutContractDTO.Update.class) CedeoutContractDTO cedeoutContractDTO) {
        int n = cedeoutContractService.updateCedeoutContract(cedeoutContractDTO);
        if(n > 0){
            return Result.success(n);
        }
        if(n == -1){
            return Result.error("再保合同编码已存在!");
        }
        if(n == -2){
            return Result.error("该再保合同已被其他合同为主约合同, 不可修改变更主附约标识!");
        }
        if(n == -3){
            return Result.error("不可绑定自己合同为主合约!");
        }
        if(n == -4){
            return Result.error("修改失败! 该再保合同已绑定险种责任!");
        }
        if(n == -5){
            return Result.error("删除失败! 该再保合同已绑定再保方案!");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 删除再保合同
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contract:remove')")
    @Log(title = "再保合同", businessType = BusinessType.DELETE)
	@DeleteMapping("/{id}")
    public Result remove(@PathVariable Long id)
    {
        int n = cedeoutContractService.deleteCedeoutContractById(id);
        if(n == -1){
            return Result.error("删除失败! 该再保合同已被其他合同为主约合同");
        }
        if(n == -2){
            return Result.error("删除失败! 该再保合同已绑定险种责任!");
        }
        if(n == -3){
            return Result.error("删除失败! 该再保合同已绑定再保方案!");
        }
        return Result.success(n);
    }

    /**
     * 查询再保合同责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:list')")
    @GetMapping("/liability/list")
    public TableDataInfo listLiability(CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery)
    {
        startPage();
        List<CedeoutContractLiabilityDTO> list = cedeoutContractService.selectCedeoutContractLiabilityList(cedeoutContractLiabilityQuery);
        return getDataTable(list);
    }

    /**
     * 查询再保合同责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:list')")
    @GetMapping("/getLiabilityContractlist")
    public Result getLiabilityContractlist(CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery) {
        CedeoutContractLiabilityQuery query = new CedeoutContractLiabilityQuery();
        query.setRiskCode(cedeoutContractLiabilityQuery.getRiskCode());
        query.setLiabilityCode(cedeoutContractLiabilityQuery.getLiabilityCode());
        List<CedeoutContractLiabilityDTO> list = cedeoutContractService.selectCedeoutContractLiabilityList(query);
        return Result.success(list);
    }


    /**
     * 再保方案配置 险种责任方案设置 自动带出原始合同编码
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:list')")
    @GetMapping("/liability/getContractCodeList")
    public Result getContractCodeList(CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery) {
        StringBuilder sb = new StringBuilder();
        List<CedeoutContractLiabilityDTO> list = cedeoutContractService.selectCedeoutContractLiabilityList(cedeoutContractLiabilityQuery);
        if(CollectionUtils.isEmpty(list)){
            return Result.error("原始合同编码未自动带出，请确认是否录入原始合同!");
        }
        for (CedeoutContractLiabilityDTO dto : list) {
            sb.append(dto.getContractCode()).append(",");
        }
        String str = sb.substring(0, sb.length() - 1);
        return Result.success(str);
    }

    /**
     * 导出再保合同责任列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:export')")
    @Log(title = "再保合同责任", businessType = BusinessType.EXPORT)
    @PostMapping("/liability/export")
    public void exportLiability(HttpServletResponse response, CedeoutContractLiabilityQuery cedeoutContractLiabilityQuery)
    {
        List<CedeoutContractLiabilityDTO> list = cedeoutContractService.selectCedeoutContractLiabilityList(cedeoutContractLiabilityQuery);
        ExcelUtil<CedeoutContractLiabilityDTO> util = new ExcelUtil<CedeoutContractLiabilityDTO>(CedeoutContractLiabilityDTO.class);
        util.exportExcel(response, list, "再保合同责任数据");
    }

    /**
     * 获取再保合同责任详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:query')")
    @GetMapping(value = "/liability/{id}")
    public Result getLiabilityInfo(@PathVariable("id") Long id)
    {
        return Result.success(cedeoutContractService.selectCedeoutContractLiabilityById(id));
    }

    /**
     * 新增再保合同责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:add')")
    @Log(title = "再保合同责任", businessType = BusinessType.INSERT)
    @PostMapping("/liability/add")
    public Result addLiability(@RequestBody CedeoutContractLiabilityDTO cedeoutContractLiabilityDTO) {
        int n = cedeoutContractService.insertCedeoutContractLiability(cedeoutContractLiabilityDTO);
        if(n == -1){
            return Result.error("新增失败!");
        }
        return Result.success(n);
    }

    /**
     * 修改再保合同责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:edit')")
    @Log(title = "再保合同责任", businessType = BusinessType.UPDATE)
    @PutMapping("/liability/edit")
    public Result editLiability(@RequestBody CedeoutContractLiabilityDTO cedeoutContractLiabilityDTO) {
        int n = cedeoutContractService.updateCedeoutContractLiability(cedeoutContractLiabilityDTO);
        if(n == -1){
            return Result.error("修改失败!");
        }
        if(n == -2){
            return Result.error("再保方案已关联该险种责任,不可修改!");
        }
        return Result.success(n);
    }

    /**
     * 删除再保合同责任
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:contractLiability:remove')")
    @Log(title = "再保合同责任", businessType = BusinessType.DELETE)
	@DeleteMapping("/liability/{id}")
    public Result removeLiability(@PathVariable Long id) {
        int n  = cedeoutContractService.deleteCedeoutContractLiabilityById(id);
        if(n == -2){
            return Result.error("再保方案已关联该险种责任,不可删除!");
        }
        return Result.success(n);
    }
}
