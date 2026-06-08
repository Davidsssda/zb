package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.AnomalousDataDTO;
import com.reinsurance.service.IDwsReinsuTradeService;
import com.reinsurance.domain.DwsPolicyEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.reinsurance.dto.DwsReinsuTradeBillDetailDTO;
import com.reinsurance.dto.DwsReinsuTradeDTO;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.query.DwsReinsuTradeBillDetailQuery;
import com.reinsurance.query.DwsReinsuTradeQuery;
import cn.hutool.core.collection.CollUtil;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.jd.lightning.common.core.page.TableDataInfo;

/**
 * 再保分出摊回明细Controller
 * 
 * @author admin
 * @date 2024-04-18
 */
@RestController
@RequestMapping("/reinsurance/policy")
public class DwsReinsuTradeController extends BaseController
{
    @Autowired
    private IDwsReinsuTradeService dwsReinsuTradeService;

    /**
     * 查询再保分出摊回明细列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:list')")
    @GetMapping("/list")
    public TableDataInfo list(DwsReinsuTradeQuery dwsReinsuTradeQuery)
    {
        startPage();
        List<DwsReinsuTradeDTO> list = dwsReinsuTradeService.selectDwsReinsuTradeList(dwsReinsuTradeQuery);
        return getDataTable(list);
    }

    /**
     * 导出再保分出摊回明细列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:export')")
    @Log(title = "再保分出摊回明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DwsReinsuTradeQuery dwsReinsuTradeQuery)
    {
        List<DwsReinsuTradeDTO> list = dwsReinsuTradeService.selectDwsReinsuTradeList(dwsReinsuTradeQuery);
        ExcelUtil<DwsReinsuTradeDTO> util = new ExcelUtil<DwsReinsuTradeDTO>(DwsReinsuTradeDTO.class);
        util.exportExcel(response, list, "再保分出摊回明细数据");
    }

    /**
     * 获取再保分出摊回明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id)
    {
        return Result.success(dwsReinsuTradeService.selectDwsReinsuTradeById(id));
    }


    /**
     * 被保人保单列表 分出和未达溢额线保单 业务宽表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:list')")
    @GetMapping("/insuredList")
    public TableDataInfo insuredList(DwsReinsuTradeQuery dwsReinsuTradeQuery) {
        startPage();
        List<AnomalousDataDTO> list = dwsReinsuTradeService.selectInsuredList(dwsReinsuTradeQuery);
        return getDataTable(list);
    }

    /**
     * 被保人保单列表 未分出 核心视图
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:list')")
    @GetMapping("/insuredUnCedeoutList")
    public TableDataInfo insuredUnCedeoutList(DwsReinsuTradeQuery dwsReinsuTradeQuery) {
        startPage();
        List<DwsPolicyEntity> list = dwsReinsuTradeService.insuredUnCedeoutList(dwsReinsuTradeQuery);
        return getDataTable(list);
    }
    
    
    /**
     * 账单调整/确认列表
     * @param dwsReinsuTradeBillDetailQuery
     * @return
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:bill:list')")
    @GetMapping("/bill/list")
    public TableDataInfo billList(DwsReinsuTradeBillDetailQuery dwsReinsuTradeBillDetailQuery)
    {
        startPage();
        List<DwsReinsuTradeBillDetailDTO> list = dwsReinsuTradeService.selectReinsuTradeBillList(dwsReinsuTradeBillDetailQuery);
        return getDataTable(list);
    }
    
    /**
     * 导出账单数据列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:bill:export')")
    @Log(title = "账单调整", businessType = BusinessType.EXPORT)
    @PostMapping("/bill/export")
    public void billExport(HttpServletResponse response, DwsReinsuTradeBillDetailQuery dwsReinsuTradeBillDetailQuery)
    {
        List<DwsReinsuTradeBillDetailDTO> list = dwsReinsuTradeService.selectReinsuTradeBillList(dwsReinsuTradeBillDetailQuery);
        ExcelUtil<DwsReinsuTradeBillDetailDTO> util = new ExcelUtil<DwsReinsuTradeBillDetailDTO>(DwsReinsuTradeBillDetailDTO.class);
        util.exportExcel(response, list, "账单数据列表");
    }
    
    /**
     * 手工调整
     * @param reinsuTradeBillDetail
     * @return
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:bill:adjust')")
    @Log(title = "账单调整", businessType = BusinessType.UPDATE)
    @PostMapping(value = "/bill/adjust")
    public Result adjustBill(@RequestBody DwsReinsuTradeBillDetailDTO reinsuTradeBillDetail) {
    	reinsuTradeBillDetail.setUpdateBy(this.getUsername());
    	reinsuTradeBillDetail.setAdjuster(this.getUsername());
    	reinsuTradeBillDetail.setAdjustDate(DateUtils.getNowDate());
    	reinsuTradeBillDetail.setAdjustStatus(CedeoutEnums.是.getValue());
    	return dwsReinsuTradeService.updateAdjustReinsuTradeBill(reinsuTradeBillDetail);
    }
    
    /**
     * 批量调整账单
     * @param file
     * @return
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:bill:adjust')")
    @PostMapping("/bill/batchAdjust")
    public Result batchAdjust(@RequestParam("file") MultipartFile file) {
        try {
            List<DwsReinsuTradeBillDetailDTO> reinsuTradeBillDetailList = new ExcelUtil<>(DwsReinsuTradeBillDetailDTO.class).importExcel(file.getInputStream());
            if(CollUtil.isEmpty(reinsuTradeBillDetailList)) {
            	return Result.error("账单数据为空");
            }
            return dwsReinsuTradeService.updateBatchAdjustReinsuTradeBill(reinsuTradeBillDetailList);
        }catch (Exception e){
        	return Result.error("批量调整账单失败");
        }
    }
    
    /**
     * 导入历史数据
     * @param files
     * @return
     */
    @PostMapping("/importHistoryData")
    @PreAuthorize("@ss.hasPermi('reinsurance:policy:import')")
    public Result importHistoryData(@RequestParam("files") MultipartFile [] files) {
        return dwsReinsuTradeService.importHistoryData(this.getUsername(), files);
    }
}
