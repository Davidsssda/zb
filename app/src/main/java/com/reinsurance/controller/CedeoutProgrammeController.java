package com.reinsurance.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.CedeoutProgrammeDTO;
import com.reinsurance.service.ICedeoutProgrammeService;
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

import com.reinsurance.query.CedeoutProgrammeQuery;

/**
 * 再保分出方案Controller
 * 
 * @author wuzichang
 * @date 2024-03-19
 */
@RestController
@RequestMapping("/reinsurance/programme")
public class CedeoutProgrammeController extends BaseController
{
    @Autowired
    private ICedeoutProgrammeService cedeoutProgrammeService;

    /**
     * 查询再保分出方案列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:list')")
    @GetMapping("/list")
    public TableDataInfo list(CedeoutProgrammeQuery cedeoutProgrammeQuery) {
        startPage();
        List<CedeoutProgrammeDTO> list = cedeoutProgrammeService.selectCedeoutProgrammeList(cedeoutProgrammeQuery);
        return getDataTable(list);
    }

    /**
     * 导出再保分出方案列表
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:export')")
    @Log(title = "再保分出方案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CedeoutProgrammeQuery cedeoutProgrammeQuery)
    {
        List<CedeoutProgrammeDTO> list = cedeoutProgrammeService.selectCedeoutProgrammeList(cedeoutProgrammeQuery);
        ExcelUtil<CedeoutProgrammeDTO> util = new ExcelUtil<CedeoutProgrammeDTO>(CedeoutProgrammeDTO.class);
        util.exportExcel(response, list, "再保分出方案数据");
    }

    /**
     * 获取再保分出方案详细信息
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:query')")
    @GetMapping(value = "/{id}")
    public Result getInfo(@PathVariable("id") Long id) {
        return Result.success(cedeoutProgrammeService.selectCedeoutProgrammeById(id));
    }

    /**
     * 新增再保分出方案
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:add')")
    @Log(title = "再保分出方案", businessType = BusinessType.INSERT)
    @PostMapping(value = "/add")
    public Result add(@RequestBody @Validated(CedeoutProgrammeDTO.Add.class) CedeoutProgrammeDTO cedeoutProgrammeDTO) {
        int n = cedeoutProgrammeService.insertCedeoutProgramme(cedeoutProgrammeDTO);
        if(n > 0){
            //返回方案编码
            return Result.success("操作成功", cedeoutProgrammeDTO.getProgrammeCode());
        }
        if(n == -1){
            return Result.error("溢额层次必填!");
        }
        if(n == -2){
            return Result.error("溢额层次为1或者2,不可选择其他值!");
        }
        if(n == -3){
            return Result.error("溢额层次数为1时, 溢额线类型必须为自留额且数值大于0!");
        }
        if(n == -4){
            return Result.error("自留额数组必须小于最大限额的值!");
        }
        if(n == -5){
            return Result.error("当分保方式选择成数分保时,分保比例设置为正整数且必填!");
        }
        if(n == -6){
            return Result.error("费率佣金率设置必填!");
        }
        if(n == -7){
            return Result.error("费率佣金率设置入参错误!");
        }
        if(n == -8){
            return Result.error("险种责任方案设置必填!");
        }
        if(n == -9){
            return Result.error("险种责任方案设置 没有匹配出原始合同编码!");
        }
        if(n == -10){
            return Result.error("险种责任方案设置 有效与失效时间不可相同且失效要大于有效时间!");
        }
        if(n == -11){
            return Result.error("险种责任方案设置 同一分出模式，缴费方式，险种，责任的有效起止期不可重叠!");
        }
        if(n == -12){
            return Result.error("险种责任方案设置 该险种责任的配置为不可分出!");
        }
        if(n == -13){
            return Result.error("方案编码已存在! 请重新操作!");
        }
        if(n == -14){
            return Result.error("若选则毛费分保，则分保方式只能为成数分保!");
        }
        if(n == -15){
            return Result.error("方案名称已存在! 请重新操作!");
        }
        if(n == -16){
            return Result.error("分出模式为净费分保, 则费率佣金率必填!");
        }
        if(n == -17){
            return Result.error("再保合约设置必填!");
        }
        if(n == -18){
            return Result.error("一款产品目前不支持月交和年交同时存在!");
        }
        if(n == -19){
            return Result.error("回溯方案业务发生区间字段必填!");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 修改再保分出方案
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:edit')")
    @Log(title = "再保分出方案", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/edit")
    public Result edit(@RequestBody @Validated(CedeoutProgrammeDTO.Update.class) CedeoutProgrammeDTO cedeoutProgrammeDTO) {
        int n = cedeoutProgrammeService.updateCedeoutProgramme(cedeoutProgrammeDTO);
        if(n > 0){
            return Result.success(n);
        }
        if(n == -1){
            return Result.error("溢额层次必填!");
        }
        if(n == -2){
            return Result.error("溢额层次为1或者2,不可选择其他值!");
        }
        if(n == -3){
            return Result.error("溢额层次数为1时, 溢额线类型必须为自留额且数值大于0!");
        }
        if(n == -4){
            return Result.error("自留额数组必须小于最大限额的值!");
        }
        if(n == -5){
            return Result.error("当分保方式选择成数分保时,分保比例设置为正整数且必填!");
        }
        if(n == -6){
            return Result.error("费率佣金率设置必填!");
        }
        if(n == -7){
            return Result.error("费率佣金率设置入参错误!");
        }
        if(n == -8){
            return Result.error("险种责任方案设置必填!");
        }
        if(n == -9){
            return Result.error("险种责任方案设置 没有匹配出原始合同编码!");
        }
        if(n == -10){
            return Result.error("险种责任方案设置 有效与失效时间不可相同且失效要大于有效时间!");
        }
        if(n == -11){
            return Result.error("险种责任方案设置 同一分出模式，缴费方式，险种，责任的有效起止期不可重叠");
        }
        if(n == -12){
            return Result.error("险种责任方案设置 该险种责任的配置为不可分出!");
        }
        if(n == -14){
            return Result.error("若选则毛费分保，则分保方式只能为成数分保!");
        }
        if(n == -15){
            return Result.error("方案名称已存在! 请重新操作!");
        }
        if(n == -16){
            return Result.error("分出模式为净费分保, 则费率佣金率必填!");
        }
        if(n == -17){
            return Result.error("再保合约设置必填!");
        }
        if(n == -18){
            return Result.error("一款产品目前不支持月交和年交同时存在!");
        }
        if(n == -19){
            return Result.error("回溯方案业务发生区间字段必填!");
        }
        if(n == -20){
            return Result.error("缺少参数id");
        }
        return Result.error("系统错误,请联系管理员!");
    }

    /**
     * 删除再保分出方案
     */
    @PreAuthorize("@ss.hasPermi('reinsurance:programme:remove')")
    @Log(title = "再保分出方案", businessType = BusinessType.DELETE)
	@DeleteMapping("/{id}")
    public Result remove(@PathVariable Long id) {
        int n = cedeoutProgrammeService.updateCedeoutProgrammeById(id);
        if(n == -1){
            return Result.error("已被绑定,无法删除");
        }
        return Result.success();
    }
}
