package com.reinsurance.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpStatus;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.service.IRedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.poi.ExcelUtil;
import com.jd.lightning.common.utils.StringUtils;

import com.reinsurance.mapper.DwsPrpInsureContMapper;
import com.reinsurance.dto.DwsPrpInsureContDTO;
import com.reinsurance.query.DwsPrpInsureContQuery;
import com.reinsurance.domain.DwsPrpInsureContEntity;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.reinsurance.service.IDwsPrpInsureContService;
import com.reinsurance.service.IDwsRegulatoryReportService;
import com.reinsurance.enums.BasicDataEnums.*;

import lombok.extern.slf4j.Slf4j;

/**
 * 保单登记再保合同信息Service业务层处理
 *
 * @author admin
 * @date 2025-06-30
 */
@Slf4j
@Service
@DataSource(DataSourceType.SLAVE)
public class DwsPrpInsureContServiceImpl implements IDwsPrpInsureContService {

    @Autowired
    private IRedisService redisService;

    @Autowired
    private DwsPrpInsureContMapper dwsPrpInsureContMapper;

    @Autowired
    private IDwsRegulatoryReportService dwsRegulatoryReportService;

    /**
     * 查询保单登记再保合同信息
     *
     * @param Id 保单登记再保合同信息主键
     * @return 保单登记再保合同信息
     */
    @Override
    public DwsPrpInsureContDTO selectDwsPrpInsureContById(Long Id) {
        DwsPrpInsureContEntity entity = dwsPrpInsureContMapper.selectDwsPrpInsureContById(Id);
        return ReinsuObjectUtil.convertModel(entity, DwsPrpInsureContDTO.class);
    }

    /**
     * 查询保单登记再保合同信息列表
     *
     * @param dwsPrpInsureContQuery 保单登记再保合同信息
     * @return 保单登记再保合同信息
     */
    @Override
    public List<DwsPrpInsureContDTO> selectDwsPrpInsureContList(DwsPrpInsureContQuery dwsPrpInsureContQuery) {
        List<DwsPrpInsureContEntity> entityList = dwsPrpInsureContMapper.selectDwsPrpInsureContList(dwsPrpInsureContQuery);
        return ReinsuObjectUtil.convertList(entityList, DwsPrpInsureContDTO.class);
    }

    /**
     * 新增保单登记再保合同信息
     *
     * @param dwsPrpInsureContDTO 保单登记再保合同信息
     * @return 结果
     */
    @Override
    public int insertDwsPrpInsureCont(DwsPrpInsureContDTO dwsPrpInsureContDTO) {
        DwsPrpInsureContEntity dwsPrpInsureContEntity = ReinsuObjectUtil.convertModel(dwsPrpInsureContDTO, DwsPrpInsureContEntity.class);
        dwsPrpInsureContEntity.setCreateTime(DateUtils.getNowDate());
        return dwsPrpInsureContMapper.insertDwsPrpInsureCont(dwsPrpInsureContEntity);
    }

    /**
     * 批量新增保单登记再保合同信息
     *
     * @param dwsPrpInsureContList 保单登记再保合同信息列表
     * @return 结果
     */
    @Override
    public int insertBatchDwsPrpInsureCont(List<DwsPrpInsureContDTO> dwsPrpInsureContList) {
        List<DwsPrpInsureContEntity> entitys = ReinsuObjectUtil.convertList(dwsPrpInsureContList, DwsPrpInsureContEntity.class);
        return dwsPrpInsureContMapper.insertBatchDwsPrpInsureCont(entitys);
    }

    /**
     * 修改保单登记再保合同信息
     *
     * @param dwsPrpInsureContDTO 保单登记再保合同信息
     * @return 结果
     */
    @Override
    public int updateDwsPrpInsureCont(DwsPrpInsureContDTO dwsPrpInsureContDTO) {
        DwsPrpInsureContEntity dwsPrpInsureContEntity = ReinsuObjectUtil.convertModel(dwsPrpInsureContDTO, DwsPrpInsureContEntity.class);
        dwsPrpInsureContEntity.setUpdateTime(DateUtils.getNowDate());
        return dwsPrpInsureContMapper.updateDwsPrpInsureCont(dwsPrpInsureContEntity);
    }

    /**
     * 批量删除保单登记再保合同信息
     *
     * @param Ids 需要删除的保单登记再保合同信息主键
     * @return 结果
     */
    @Override
    public int deleteDwsPrpInsureContByIds(Long[] Ids) {
        return dwsPrpInsureContMapper.deleteDwsPrpInsureContByIds(Ids);
    }

    /**
     * 删除保单登记再保合同信息信息
     *
     * @param Id 保单登记再保合同信息主键
     * @return 结果
     */
    @Override
    public int deleteDwsPrpInsureContById(Long Id) {
        DwsPrpInsureContEntity entity = dwsPrpInsureContMapper.selectDwsPrpInsureContById(Id);
        if(entity == null) {
            return 0;
        }
        if(ReportDataSource.系统.getCode() == entity.getDataSource()) {
            return -1;
        }
        if(ReportPushStatus.已推送.getCode() == entity.getPushStatus()) {
            return -2;
        }
        int deleteRows = dwsPrpInsureContMapper.deleteDwsPrpInsureContById(Id);
        if(deleteRows > 0) {
            dwsRegulatoryReportService.insertOrUpdateRegulatoryReport(BusinessType.DELETE, RegulatorReport.保单登记数据报送, PrpReport.LRInsureCont.getCode(), Arrays.asList(entity.getReportYear()));
        }
        return deleteRows;
    }

    /**
     * 导入保单登记再保合同信息
     *
     * @param companyCode 保险机构代码
     * @param file 导入文件
     * @return 结果
     */
    @Override
    public Result importDwsPrpInsureCont(String companyCode, MultipartFile file) {
        try {
            // 1. 解析Excel文件
            ExcelUtil<DwsPrpInsureContDTO> util = new ExcelUtil<>(DwsPrpInsureContDTO.class);
            List<DwsPrpInsureContDTO> insureContList = util.importExcel(file.getInputStream());
            if(CollUtil.isEmpty(insureContList)) {
                return Result.error("导入数据不能为空！");
            }
            // 2. 信息校验
            String error = this.checkImportData(companyCode, insureContList);
            if(StringUtils.isNotBlank(error)) {
                return Result.error(error);
            }
            // 3. 生成流水号
            List<String> serialNos = redisService.getUniqueCodes(BasicDataEnums.RedisKeyModule.PRP, companyCode, insureContList.size());
            if(CollUtil.isEmpty(serialNos) || insureContList.size() != serialNos.size()) {
                return Result.error("生成流水号失败，请联系管理员。");
            }
            // 4.设置系统字段
            int index = 0;
            for (DwsPrpInsureContDTO insureCont : insureContList) {
                insureCont.setTransactionNo(serialNos.get(index));
                insureCont.setCreateTime(DateUtils.getNowDate());
                insureCont.setUpdateTime(DateUtils.getNowDate());
                insureCont.setCreateBy(SecurityUtils.getUsername());
                insureCont.setUpdateBy(SecurityUtils.getUsername());
                insureCont.setDataSource(ReportDataSource.人工.getCode());
                insureCont.setPushStatus(ReportPushStatus.未推送.getCode());
                insureCont.setAccountPeriod(insureCont.getReportYear() + String.format("%02d", insureCont.getReportMonth()));
                index++;
            }
            
            // 5. 批量入库
            List<DwsPrpInsureContEntity> dwsPrpInsureContList = ReinsuObjectUtil.convertList(insureContList, DwsPrpInsureContEntity.class);
            int insertRows = dwsPrpInsureContMapper.insertBatchDwsPrpInsureCont(dwsPrpInsureContList);
            if(insertRows > 0) {
                // 4. 更新监管报表推送状态
                List<Integer> reportYears = insureContList.stream().map(DwsPrpInsureContDTO::getReportYear).distinct().collect(Collectors.toList());
                dwsRegulatoryReportService.insertOrUpdateRegulatoryReport(BusinessType.IMPORT, RegulatorReport.保单登记数据报送, PrpReport.LRInsureCont.getCode(), reportYears);
            }
            return Result.success("成功导入" + insertRows + "行", HttpStatus.HTTP_OK);
        }catch(Exception e) {
            log.error("再保导入保单登记合同信息出错, 错误原因:", e);
            return Result.error("导入" + PrpReport.LRInsureCont.getDesc() + "表出错，请联系管理员。");
        }
    }

    /**
     * 导出保单登记再保合同信息
     *
     * @param response 响应对象
     * @param dwsPrpInsureContQuery 查询条件
     */
    @Override
    public void exportDwsPrpInsureCont(HttpServletResponse response, DwsPrpInsureContQuery dwsPrpInsureContQuery) {
        List<DwsPrpInsureContDTO> list = selectDwsPrpInsureContList(dwsPrpInsureContQuery);
        ExcelUtil<DwsPrpInsureContDTO> util = new ExcelUtil<>(DwsPrpInsureContDTO.class);
        util.exportExcel(response, list, "保单登记" + PrpReport.LRInsureCont.getDesc() + "表");
    }

    /**
     * 检查保单登记再保合同信息是否存在
     *
     * @param dwsPrpInsureContQuery 查询条件
     * @return 结果
     */
    @Override
    public int selectDwsPrpInsureContExists(DwsPrpInsureContQuery dwsPrpInsureContQuery) {
        return dwsPrpInsureContMapper.selectDwsPrpInsureContExists(dwsPrpInsureContQuery);
    }

    /**
     * 更新推送状态
     *
     * @param Ids 主键数组
     * @return 结果
     */
    @Override
    public Result updateDwsPrpInsureContPushStatus(Long[] Ids) {
        List<DwsPrpInsureContEntity> insureContList = dwsPrpInsureContMapper.selectDwsPrpInsureContByIds(Ids);
        if(CollUtil.isEmpty(insureContList)) {
            return Result.error("要推送的" + PrpReport.LRInsureCont.getDesc() + "不存在。");
        }
        long alreadyPushedCount = insureContList.stream().filter(cp -> ReportPushStatus.已推送.getCode() == cp.getPushStatus()).count();
        if(alreadyPushedCount > 0) {//包含已推送的数据
            return Result.error("要推送的" + PrpReport.LRInsureCont.getDesc() + "包含已推送的数据，不允许重复推送。");
        }
        int updateRows = dwsPrpInsureContMapper.updateDwsPrpInsureContPushStatus(ReportPushStatus.已推送.getCode(), SecurityUtils.getUsername(), Ids);
        if(updateRows > 0) {
            List<Integer> reportYears = insureContList.stream().map(DwsPrpInsureContEntity::getReportYear).distinct().collect(Collectors.toList());
            dwsRegulatoryReportService.insertOrUpdateRegulatoryReport(BusinessType.UPDATE, RegulatorReport.保单登记数据报送, PrpReport.LRInsureCont.getCode(), reportYears);
        }
        return Result.success("推送成功", updateRows);
    }

    /**
     * 查询年度报表推送状态
     *
     * @param reportYear 报表年份
     * @return 结果
     */
    @Override
    public Integer selectAnnualReportShouldPushStatus(int reportYear) {
        return dwsPrpInsureContMapper.selectAnnualReportShouldPushStatus(reportYear);
    }

    private String checkImportData(String companyCode, List<DwsPrpInsureContDTO> insureContList) {
        int index = 0;
        StringBuffer result = new StringBuffer();
        for(DwsPrpInsureContDTO insureCont : insureContList) {
            List<String> emptys = new ArrayList<>();
            List<String> errors = new ArrayList<>();
            if(StringUtils.isBlank(insureCont.getCompanyCode())) {
                emptys.add("保险机构代码");
            }else {
                if(!insureCont.getCompanyCode().equals(companyCode)) {
                    errors.add("保险机构代码");
                }
            }
            if(StringUtils.isBlank(insureCont.getReInsuranceContNo())) {
                emptys.add("再保险合同号码");
            }
            if(StringUtils.isBlank(insureCont.getReInsuranceContName())) {
                emptys.add("再保险合同名称");
            }
            if(StringUtils.isBlank(insureCont.getReInsuranceContTitle())) {
                emptys.add("再保险合同简称");
            }
            if(StringUtils.isBlank(insureCont.getMainReInsuranceContNo())) {
                emptys.add("再保险附约主合同号");
            }

            if(StringUtils.isBlank(insureCont.getContOrAmendmentType())) {
                emptys.add("合同附约类型");
            }else{
                if(StringUtils.isBlank(PrpContractAmendmentType.getDescByCode(insureCont.getContOrAmendmentType()))){
                    errors.add("合同附约类型");
                }
            }
            if(StringUtils.isBlank(insureCont.getContAttribute())) {
                emptys.add("合同属性");
            }else{
                if(StringUtils.isBlank(PrpContAttribute.getDescByCode(insureCont.getContAttribute()))){
                    errors.add("合同属性");
                }
            }
            if(StringUtils.isBlank(insureCont.getContStatus())) {
                emptys.add("合同状态");
            }else{
                if(StringUtils.isBlank(PrpContStatus.getDescByCode(insureCont.getContStatus()))){
                    errors.add("合同状态");
                }
            }
            if(StringUtils.isBlank(insureCont.getTreatyOrFacultativeFlag())) {
                emptys.add("合同/临分标志");
            }else{
                if(StringUtils.isBlank(PrpFacultativeFlag.getDescByCode(insureCont.getTreatyOrFacultativeFlag()))){
                    errors.add("合同/临分标志");
                }
            }
            if(insureCont.getContSigndate() == null) {
                emptys.add("合同签署日期");
            }
            if(insureCont.getPeriodFrom() == null) {
                emptys.add("合同生效起期");
            }
            if(insureCont.getPeriodTo() == null) {
                emptys.add("合同生效止期");
            }
            if(StringUtils.isBlank(insureCont.getContType())) {
                emptys.add("合同类型");
            }else{
                if(StringUtils.isBlank(PrpContType.getDescByCode(insureCont.getContType()))){
                    errors.add("合同类型");
                }
            }
            if(StringUtils.isBlank(insureCont.getReinsurerCode())) {
                emptys.add("再保险公司代码");
            }
            if(StringUtils.isBlank(insureCont.getReinsurerName())) {
                emptys.add("再保险公司名称");
            }
            if(StringUtils.isBlank(insureCont.getChargeType())) {
                emptys.add("佣金核算方式");
            }else{
                if(StringUtils.isBlank(PrpChargeType.getDescByCode(insureCont.getChargeType()))){
                    errors.add("佣金核算方式");
                }
            }
            if(insureCont.getReportYear() == null) {
                emptys.add("所属年份");
            }
            if(insureCont.getReportMonth() == null) {
                emptys.add("所属月份");
            }
            index++;
            if(emptys.size() > 0) {
                result.append("第" + index + "行：" + String.join("、", emptys) + "为空。<br/>");
            }
            if(errors.size() > 0) {
                result.append("第" + index + "行：" + String.join("、", errors) + "有误。<br/>");
            }
        }
        return result.toString();
    }
}
