package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.reinsurance.query.DwsReinsuSettleBillQuery;
import com.reinsurance.dto.DwsReinsuSettleBillDTO;
import com.reinsurance.service.IDwsReinsuSettleBillService;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.jd.lightning.common.core.page.TableDataInfo;

/**
 * 再保结算账单Controller
 *
 * @author admin
 * @date 2025-03-05
 */
@RestController
@RequestMapping("/settle/bill")
public class DwsReinsuSettleBillController extends BaseController {
	
    @Autowired
    private IDwsReinsuSettleBillService dwsReinsuSettleBillService;

	/**
	 * 查询再保结算账单列表
	 */
	@PreAuthorize("@ss.hasPermi('settle:bill:list')")
	@GetMapping("/list")
    public TableDataInfo list(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery) {
        startPage();
        List<DwsReinsuSettleBillDTO> list = dwsReinsuSettleBillService.selectDwsReinsuSettleBillList(dwsReinsuSettleBillQuery);
        return getDataTable(list);
    }

    /**
     * 导出再保结算账单列表
     */
    @PreAuthorize("@ss.hasPermi('settle:bill:export')")
    @Log(title = "再保结算账单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery) {
        List<DwsReinsuSettleBillDTO> list = dwsReinsuSettleBillService.selectDwsReinsuSettleBillList(dwsReinsuSettleBillQuery);
        ExcelUtil<DwsReinsuSettleBillDTO> util = new ExcelUtil<DwsReinsuSettleBillDTO>(DwsReinsuSettleBillDTO.class);
        util.exportExcel(response, list, "再保结算账单数据");
    }

    /**
     * 获取再保结算账单详细信息
     */
    @PreAuthorize("@ss.hasPermi('settle:bill:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id) {
        return Result.success(dwsReinsuSettleBillService.selectDwsReinsuSettleBillById(id));
    }

    /**
     * 新增再保结算账单
     */
    @PreAuthorize("@ss.hasPermi('settle:bill:add')")
    @Log(title = "再保结算账单", businessType = BusinessType.INSERT)
    @PostMapping
    public Result add(@RequestBody DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery) {
    	return dwsReinsuSettleBillService.insertBatchReinsuSettleBill(dwsReinsuSettleBillQuery);
    }

    /**
     * 修改再保结算账单
     */
    @PreAuthorize("@ss.hasPermi('settle:bill:edit')")
    @Log(title = "再保结算账单", businessType = BusinessType.UPDATE)
    @PutMapping
    public Result edit(@RequestBody @Validated(DwsReinsuSettleBillDTO.Update.class) DwsReinsuSettleBillDTO dwsReinsuSettleBillDTO) {
        return toAjax(dwsReinsuSettleBillService.updateDwsReinsuSettleBill(dwsReinsuSettleBillDTO));
    }
    
    /**
     * 导出再保结算账单明细数据
     */
    @PreAuthorize("@ss.hasPermi('settle:bill:export')")
    @Log(title = "再保结算账单", businessType = BusinessType.EXPORT)
    @GetMapping("/export/detail/{ids}")
    public void export(HttpServletResponse response, @PathVariable Long[] ids) {
    	dwsReinsuSettleBillService.exportDwsReinsuTradeListByBillIds(response, ids);
    }

}
