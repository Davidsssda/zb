package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.CedeoutCompanyBankDTO;
import com.reinsurance.dto.CedeoutCompanyDTO;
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

import com.reinsurance.query.CedeoutCompanyBankQuery;
import com.reinsurance.query.CedeoutCompanyQuery;
import com.reinsurance.service.ICedeoutCompanyService;

/**
 * 再保公司信息维护 Controller
 * 
 * @author wuzichang
 * @date 2024-03-18
 */
@Validated
@RestController
@RequestMapping("/reinsurance/company")
public class CedeoutCompanyController extends BaseController
{
    @Autowired
    private ICedeoutCompanyService cedeoutCompanyService;

    /**
     * 查询再保公司列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutCompanyQuery cedeoutCompanyQuery)
    {
        startPage();
        List<CedeoutCompanyDTO> list = cedeoutCompanyService.selectCedeoutCompanyList(cedeoutCompanyQuery);
        return getDataTable(list);
    }
    /**
     * 查询再保公司列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:list')")
    @GetMapping("/getCompanyCodeList")
    public Result getCompanyCodeList() {
        CedeoutCompanyQuery cedeoutCompanyQuery = new CedeoutCompanyQuery();
        List<CedeoutCompanyDTO> list = cedeoutCompanyService.selectCedeoutCompanyList(cedeoutCompanyQuery);
        return Result.success(list);
    }

    /**
     * 导出再保公司列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:export')")
    @Log(title = "再保公司", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutCompanyQuery cedeoutCompanyQuery)
    {
        List<CedeoutCompanyDTO> list = cedeoutCompanyService.selectCedeoutCompanyList(cedeoutCompanyQuery);
        ExcelUtil<CedeoutCompanyDTO> util = new ExcelUtil<CedeoutCompanyDTO>(CedeoutCompanyDTO.class);
        util.exportExcel(response, list, "再保公司数据");
    }

    /**
     * 获取再保公司详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(cedeoutCompanyService.selectCedeoutCompanyById(id));
    }

    /**
     * 新增再保公司
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:add')")
    @Log(title = "再保公司", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public Result add(@RequestBody  @Validated(CedeoutCompanyDTO.Add.class)  CedeoutCompanyDTO cedeoutCompanyDTO) {
        int n = cedeoutCompanyService.insertCedeoutCompany(cedeoutCompanyDTO);
        if(n > 0){
            return Result.success(n);
        }
        if(n == -1){
            return Result.error("再保公司编码已存在!");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 修改再保公司
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:edit')")
    @Log(title = "再保公司", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/edit")
    public Result edit(@RequestBody @Validated(CedeoutCompanyDTO.Update.class)  CedeoutCompanyDTO cedeoutCompanyDTO) {
        int n = cedeoutCompanyService.updateCedeoutCompany(cedeoutCompanyDTO);
        if(n > 0){
            return Result.success(n);
        }
        if(n == -1){
            return Result.error("再保公司编码已存在!");
        }
        if(n == -2){
            return Result.error("再保合同关联使用该编码,不可删除!");
        }
        if(n == -3){
            return Result.error("再保虚拟合约已关联使用该编码,不可删除!");
        }
        if(n == -4){
            return Result.error("再保方案中已关联使用该编码,无法修改!");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 删除再保公司
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:company:remove')")
    @Log(title = "再保公司", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public Result remove(@PathVariable Long[] ids) {
        int n = cedeoutCompanyService.deleteCedeoutCompanyById(ids[0]);
        if(n == -1){
            return Result.error("再保合同关联使用该编码,不可删除!");
        }
        if(n == -2){
            return Result.error("再保虚拟合约已关联使用该编码,不可删除!");
        }
        if(n == -3){
            return Result.error("再保方案中已关联使用该编码,不可删除!");
        }
        return toAjax(n);
    }
    
    /**
     * 查询再保公司银行信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:list')")
    @GetMapping("/bank/list")
    public TableDataInfo listBank(CedeoutCompanyBankQuery cedeoutCompanyBankQuery)
    {
        startPage();
        List<CedeoutCompanyBankDTO> list = cedeoutCompanyService.selectCedeoutCompanyBankList(cedeoutCompanyBankQuery);
        return getDataTable(list);
    }

    /**
     * 查询再保公司银行信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:list')")
    @GetMapping("/bank/list/{companyCode}")
    public Result bankListByCompanyCode(@PathVariable("companyCode") String companyCode) {
        List<CedeoutCompanyBankDTO> list = cedeoutCompanyService.selectCedeoutCompanyBankListByCompanyCode(companyCode);
        return Result.success(list);
    }

    /**
     * 导出再保公司银行信息列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:export')")
    @Log(title = "再保公司银行信息", businessType = BusinessType.EXPORT)
    @PostMapping("/bank/export")
    public void exportBank(HttpServletResponse response, CedeoutCompanyBankQuery cedeoutCompanyBankQuery)
    {
        List<CedeoutCompanyBankDTO> list = cedeoutCompanyService.selectCedeoutCompanyBankList(cedeoutCompanyBankQuery);
        ExcelUtil<CedeoutCompanyBankDTO> util = new ExcelUtil<CedeoutCompanyBankDTO>(CedeoutCompanyBankDTO.class);
        util.exportExcel(response, list, "再保公司银行信息数据");
    }

    /**
     * 获取再保公司银行信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:query')")
    @GetMapping(value = "/bank/{companyCode}")
    public Result getBankInfoByCompanyCode(@PathVariable("companyCode") String companyCode)
    {
        return Result.success(cedeoutCompanyService.selectCedeoutCompanyBankByCompanyCode(companyCode));
    }
    /**
     * 获取再保公司银行信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:query')")
    @GetMapping(value = "/bankInfo/{id}")
    public Result getBankInfo(@PathVariable("id") Long id) {
        return Result.success(cedeoutCompanyService.selectCedeoutCompanyBankById(id));
    }

    /**
     * 新增再保公司银行信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:add')")
    @Log(title = "再保公司银行信息", businessType = BusinessType.INSERT)
    @PostMapping("/bank/add")
    public Result addBank(@RequestBody @Validated(CedeoutCompanyBankDTO.Add.class)  CedeoutCompanyBankDTO cedeoutCompanyBankDTO) {
        int n = cedeoutCompanyService.insertCedeoutCompanyBank(cedeoutCompanyBankDTO);
        if(n == -1){
            return Result.error("再保公司已绑定银行信息!");
        }
        return Result.success(n);
    }

    /**
     * 修改再保公司银行信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:edit')")
    @Log(title = "再保公司银行信息", businessType = BusinessType.UPDATE)
    @PutMapping("/bank/edit")
    public Result editBank(@RequestBody @Validated(CedeoutCompanyBankDTO.Update.class)  CedeoutCompanyBankDTO cedeoutCompanyBankDTO)
    {
        return toAjax(cedeoutCompanyService.updateCedeoutCompanyBank(cedeoutCompanyBankDTO));
    }

    /**
     * 删除再保公司银行信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:companyBank:remove')")
    @Log(title = "再保公司银行信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/bank/{ids}")
    public Result removeBank(@PathVariable Long[] ids) {
        int n = cedeoutCompanyService.deleteCedeoutCompanyBankById(ids[0]);
        if(n == -1){
            return Result.error("不可删除!");
        }
        return Result.success();
    }
}
