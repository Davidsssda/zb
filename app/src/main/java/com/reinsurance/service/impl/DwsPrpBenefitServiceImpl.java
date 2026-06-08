package com.reinsurance.service.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.http.HttpStatus;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.jd.finance.common.util.StarRocksConnector;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.reinsurance.domain.DwsPrpAccountEntity;
import com.reinsurance.dto.excel.DwsPrpBenefitImportXlsDTO;
import com.reinsurance.enums.BasicDataEnums.PrpReport;
import com.reinsurance.enums.BasicDataEnums.ReportPushStatus;
import com.reinsurance.enums.BasicDataEnums.FileSuffix;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.listener.DwsPrpBenefitReadListener;
import com.reinsurance.mapper.DwsPrpAccountMapper;
import com.reinsurance.service.IFileService;
import com.reinsurance.service.IRedisService;
import com.reinsurance.utils.FileUploadUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.DateUtils;

import com.reinsurance.domain.DwsPrpBenefitEntity;
import com.reinsurance.dto.DwsPrpBenefitDTO;
import com.reinsurance.mapper.DwsPrpBenefitMapper;
import com.reinsurance.query.DwsPrpBenefitQuery;
import com.reinsurance.service.IDwsPrpBenefitService;
import com.reinsurance.utils.ReinsuObjectUtil;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * 再保生存金信息Service业务层处理
 *
 * @author admin
 * @date 2025-07-07
 */
@Slf4j
@Service
@DataSource(DataSourceType.SLAVE)
public class DwsPrpBenefitServiceImpl implements IDwsPrpBenefitService {

    @Autowired
    private IFileService fileService;

    @Autowired
    private IRedisService redisService;

    @Autowired
    private StarRocksConnector starRocksConnector;

    @Autowired
    private DwsPrpAccountMapper dwsPrpAccountMapper;

    @Autowired
    private DwsPrpBenefitMapper dwsPrpBenefitMapper;

    /**
     * 查询再保生存金信息
     *
     * @param Id 再保生存金信息主键
     * @return 再保生存金信息
     */
    @Override
    public DwsPrpBenefitEntity selectDwsPrpBenefitById(Long Id) {
        return dwsPrpBenefitMapper.selectDwsPrpBenefitById(Id);
    }

    /**
     * 查询再保生存金信息列表
     *
     * @param dwsPrpBenefitQuery 再保生存金信息
     * @return 再保生存金信息
     */
    @Override
    public List<DwsPrpBenefitEntity> selectDwsPrpBenefitList(DwsPrpBenefitQuery dwsPrpBenefitQuery) {
        return dwsPrpBenefitMapper.selectDwsPrpBenefitList(dwsPrpBenefitQuery);
    }

    /**
     * 根据主键数组查询再保生存金信息列表
     *
     * @param Ids 主键数组
     * @return 再保生存金信息集合
     */
    @Override
    public List<DwsPrpBenefitEntity> selectDwsPrpBenefitByIds(Long[] Ids) {
        return dwsPrpBenefitMapper.selectDwsPrpBenefitByIds(Ids);
    }

    /**
     * 新增再保生存金信息
     *
     * @param dwsPrpBenefitDTO 再保生存金信息
     * @return 结果
     */
    @Override
    public int insertDwsPrpBenefit(DwsPrpBenefitDTO dwsPrpBenefitDTO) {
        DwsPrpBenefitEntity dwsPrpBenefitEntity = ReinsuObjectUtil.convertModel(dwsPrpBenefitDTO, DwsPrpBenefitEntity.class);
        dwsPrpBenefitEntity.setCreateTime(DateUtils.getNowDate());
        return dwsPrpBenefitMapper.insertDwsPrpBenefit(dwsPrpBenefitEntity);
    }

    /**
     * 批量新增再保生存金信息
     *
     * @param dwsPrpBenefitList 再保生存金信息列表
     * @return 结果
     */
    @Override
    public int insertBatchDwsPrpBenefit(List<DwsPrpBenefitEntity> dwsPrpBenefitList) {
        return dwsPrpBenefitMapper.insertBatchDwsPrpBenefit(dwsPrpBenefitList);
    }

    /**
     * 修改再保生存金信息
     *
     * @param dwsPrpBenefitDTO 再保生存金信息
     * @return 结果
     */
    @Override
    public int updateDwsPrpBenefit(DwsPrpBenefitDTO dwsPrpBenefitDTO) {
        DwsPrpBenefitEntity dwsPrpBenefitEntity = ReinsuObjectUtil.convertModel(dwsPrpBenefitDTO, DwsPrpBenefitEntity.class);
        dwsPrpBenefitEntity.setUpdateTime(DateUtils.getNowDate());
        return dwsPrpBenefitMapper.updateDwsPrpBenefit(dwsPrpBenefitEntity);
    }

    /**
     * 批量删除再保生存金信息
     *
     * @param Ids 需要删除的再保生存金信息主键
     * @return 结果
     */
    @Override
    public int deleteDwsPrpBenefitByIds(Long[] Ids) {
        return dwsPrpBenefitMapper.deleteDwsPrpBenefitByIds(Ids);
    }

    /**
     * 删除再保生存金信息信息
     *
     * @param Id 再保生存金信息主键
     * @return 结果
     */
    @Override
    public int deleteDwsPrpBenefitById(Long Id) {
        return dwsPrpBenefitMapper.deleteDwsPrpBenefitById(Id);
    }

    /**
     * 查询再保生存金信息总数
     * @param accTransNo 账单交易编码
     * @return
     */
    @Override
    public int selectDwsPrpBenefitCountByAccTransNo(String accTransNo) {
        return dwsPrpBenefitMapper.selectDwsPrpBenefitCountByAccTransNo(accTransNo);
    }

    /**
     * 查询再保生存金信息列表
     * @param accTransNo 账单交易编码
     * @param pageSize
     * @param startRows
     * @return 再保生存金信息列表
     */
    @Override
    public List<DwsPrpBenefitEntity> selectDwsPrpBenefitListByAccTransNo(String accTransNo, int pageSize, int startRows) {
        return dwsPrpBenefitMapper.selectDwsPrpBenefitListByAccTransNo(accTransNo, pageSize, startRows);
    }

    /**
     * 删除再保生存金信息
     * @param accTransNo 账单交易编码
     * @return 结果
     */
    @Override
    public int deleteDwsPrpBenefitByAccTransNo(String accTransNo) {
        return dwsPrpBenefitMapper.deleteDwsPrpBenefitByAccTransNo(accTransNo);
    }


    /**
     * 导入再保生存金信息
     *
     * @param accountId 所属账单Id
     * @param file 导入文件
     * @return 结果
     */
    @Override
    public Result importDwsPrpBenefit(Long accountId, MultipartFile file){
        try {
            DwsPrpAccountEntity account = dwsPrpAccountMapper.selectDwsPrpAccountById(accountId);
            if(account == null) {
                return Result.error("账单信息不存在");
            }
            if(CedeoutEnums.导入状态_已导入.getValue() == account.getBenefitImportStatus()) {
                return Result.error("账单已导入生存金信息明细，不允许重复导入。");
            }
            if(CedeoutEnums.导入状态_无须导入.getValue() == account.getBenefitImportStatus()) {
                return Result.error("账单无须导入生存金信息明细，不允许导入。");
            }
            if(ReportPushStatus.已推送.getCode() == account.getPushStatus()) {
                return Result.error("账单已推送至报送平台，不允许导入生存金信息明细。");
            }
            String executor = SecurityUtils.getUsername();
            String fileName = FileUploadUtils.upload(fileService.getStoragePath() + "prp/benefit/", file);
            CompletableFuture.runAsync(() -> {
                log.info("再保导入保单登记生存金信息明细异步处理开始, accountId:{}", accountId);
                try{
                    DwsPrpBenefitReadListener readListener = new DwsPrpBenefitReadListener(executor, account, redisService, starRocksConnector);
                    EasyExcel.read(FileUtil.getInputStream(fileName), DwsPrpBenefitImportXlsDTO.class, readListener).sheet().doRead();
                    log.info("再保导入保单登记生存金信息明细异步处理完成, accountId:{}", accountId);
                }catch (Exception e){
                    log.error("再保导入保单登记生存金信息明细异步处理出错, accountId:{}, 错误原因:", accountId, e);
                }
            });
            return Result.success("文件上传成功, 数据后台导入中, 请稍后查询导入结果。", HttpStatus.HTTP_OK);
        }catch(Exception e) {
            log.error("再保导入保单登记生存金信息明细出错, accountId:{}, 错误原因:", accountId, e);
            return Result.error("导入生存金信息明细失败（系统异常），请联系管理员");
        }
    }

    /**
     * 导出再保生存金信息
     *
     * @param response 响应对象
     * @param accountIds 所属账单Id集合
     */
    @Override
    public void exportDwsPrpBenefit(HttpServletResponse response, Long[] accountIds){
        OutputStream os = null;
        final int pageSize = 10000;
        ExcelWriter excelWriter = null;
        try {
            if(accountIds == null || accountIds.length <= 0) {
                return;
            }
            List<DwsPrpAccountEntity> accountList = dwsPrpAccountMapper.selectDwsPrpAccountByIds(accountIds);
            if(CollUtil.isEmpty(accountList)) {
                log.info("再保导出保单登记生存金信息结束, 要导出的账单不存在, ids:{}", accountIds.toString());
                return;
            }
            Map<String, Object> headers = this.getHeaders();
            List<String> fieldList = (List<String>)headers.get("fieldList");
            List<List<String>> headerList = (List<List<String>>)headers.get("titleList");
            Map<String, Map<String, String>> fieldMapping = (Map<String, Map<String, String>>)headers.get("fieldMapping");
            String fileName = URLEncoder.encode("保单登记" + PrpReport.LRBenefit.getDesc() + "表" + FileSuffix.EXCEL.getSuffix(), "utf-8");

            os = response.getOutputStream();
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            excelWriter = EasyExcel.write(os).registerWriteHandler(this.getCellStyle()).head(headerList).build();
            for(DwsPrpAccountEntity account : accountList) {
                int totalRows = dwsPrpBenefitMapper.selectDwsPrpBenefitCountByAccTransNo(account.getTransactionNo());
                if(totalRows <= 0) {
                    continue;
                }
                WriteSheet writeSheet = EasyExcel.writerSheet(account.getTransactionNo()).build();

                int totalPage = (totalRows+pageSize-1)/pageSize;
                for(int pageNo=1; pageNo<=totalPage; pageNo++) {
                    int startRows = (pageNo - 1) * pageSize;
                    List<DwsPrpBenefitEntity> benefitList = dwsPrpBenefitMapper.selectDwsPrpBenefitListByAccTransNo(account.getTransactionNo(), pageSize, startRows);
                    if(CollUtil.isNotEmpty(benefitList)) {
                        excelWriter.write(this.getDatas(fieldList, fieldMapping, benefitList), writeSheet);
                    }
                }
            }
        }catch(Exception e) {
            log.error("再保导出保单登记生存金信息出错, accountIds:{}, 错误原因:", accountIds.toString(), e);
        }finally {
            if(excelWriter != null) {
                excelWriter.finish();
            }
            if(os != null) {
                try {
                    os.flush();
                    os.close();
                } catch (IOException e) {}
            }
        }
    }


    private HorizontalCellStyleStrategy getCellStyle(){
        HorizontalCellStyleStrategy handlerFontStyleStrategy = new HorizontalCellStyleStrategy();
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        WriteFont writeFont = new WriteFont();
        writeFont.setFontHeightInPoints((short)12);
        headWriteCellStyle.setWriteFont(writeFont);
        handlerFontStyleStrategy.setHeadWriteCellStyle(headWriteCellStyle);
        return handlerFontStyleStrategy;
    }

    private Map<String, Object> getHeaders(){
        List<String> fieldList = new ArrayList<String>();
        List<List<String>> titleList = new ArrayList<List<String>>();
        Map<String, Map<String, String>> fieldMapping = MapUtil.newHashMap();
        Field[] fields = ReflectUtil.getFields(DwsPrpBenefitDTO.class);
        for(Field field : fields) {
            Excel excel = field.getAnnotation(Excel.class);
            if(excel != null && (Excel.Type.ALL == excel.type() || Excel.Type.EXPORT == excel.type())) {
                fieldList.add(field.getName());
                titleList.add(Arrays.asList(excel.name()));
                if(StringUtils.isNotBlank(excel.readConverterExp())) {
                    fieldMapping.put(field.getName(),
                            Stream.of(excel.readConverterExp().split(",")).map(pair -> pair.split("="))
                                    .collect(Collectors.toMap(data -> StringUtils.trim(data[0]),
                                            data -> StringUtils.trim(data[1]))));
                }
                if(StringUtils.isNotBlank(excel.dictType())) {
                    List<SysDictData> dictList = DictUtils.getDictCache(excel.dictType());
                    if(CollUtil.isNotEmpty(dictList)) {
                        fieldMapping.put(field.getName(), dictList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel)));
                    }
                }
            }
        }
        return ImmutableMap.of("titleList", titleList, "fieldList", fieldList, "fieldMapping", fieldMapping);
    }

    private List<List<Object>> getDatas(List<String> fieldList, Map<String, Map<String, String>> fieldMapping, List<DwsPrpBenefitEntity> benefitList) {
        List<List<Object>> datas = new ArrayList<List<Object>>();
        for(DwsPrpBenefitEntity benefit : benefitList) {
            List<Object> rowDatas = Lists.newArrayList();
            for(String field : fieldList) {
                Object dataValue = BeanUtil.getFieldValue(benefit, field);
                if(dataValue != null && dataValue instanceof Date) {
                    rowDatas.add(DateUtil.formatDate((Date)dataValue));
                }else {
                    if(fieldMapping.containsKey(field)) {
                        String dataLabel = fieldMapping.get(field).get(String.valueOf(dataValue));
                        rowDatas.add(StringUtils.isNotEmpty(dataLabel) ? dataLabel : dataValue);
                    }else {
                        rowDatas.add(dataValue);
                    }
                }
            }
            datas.add(rowDatas);
        }
        return datas;
    }

}
