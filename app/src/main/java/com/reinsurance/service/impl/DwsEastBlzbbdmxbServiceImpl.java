package com.reinsurance.service.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.servlet.http.HttpServletResponse;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.jd.finance.common.dto.StarRocksOperationResult;
import com.jd.finance.common.util.StarRocksConnector;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.annotation.Excel.Type;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.reinsurance.mapper.DwsEastBlzbbdmxbMapper;
import com.reinsurance.mapper.DwsEastZbzdxxbMapper;
import com.reinsurance.dto.DwsEastBlzbbdmxbDTO;
import com.reinsurance.dto.DwsEastZbzdxxbDTO;
import com.reinsurance.dto.ImportEastBlzbbdmxbDTO;
import com.reinsurance.enums.BasicDataEnums.FileSuffix;
import com.reinsurance.enums.BasicDataEnums.ReportPushStatus;
import com.reinsurance.enums.CedeoutEnums;
import com.reinsurance.listener.EastBlzbbdmxbReadListener;
import com.reinsurance.query.DwsEastBlzbbdmxbQuery;
import com.reinsurance.domain.DwsEastBlzbbdmxbEntity;
import com.reinsurance.domain.DwsEastZbzdxxbEntity;
import com.reinsurance.service.IDwsEastBlzbbdmxbService;
import com.reinsurance.service.IFileService;
import com.reinsurance.service.IRedisService;
import com.reinsurance.utils.FileUploadUtils;
import com.reinsurance.utils.ReinsuJsonUtil;
import com.reinsurance.utils.ReinsuObjectUtil;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * East比例再保保单明细Service业务层处理
 *
 * @author admin
 * @date 2025-03-05
 */
@Slf4j
@Service
@DataSource(DataSourceType.SLAVE)
public class DwsEastBlzbbdmxbServiceImpl implements IDwsEastBlzbbdmxbService {
	
	@Autowired
	private IFileService fileService;
	
	@Autowired
	private IRedisService redisService;
	
	@Autowired
    private StarRocksConnector starRocksConnector;
	
    @Autowired
    private DwsEastZbzdxxbMapper dwsEastZbzdxxbMapper;
	
    @Autowired
    private DwsEastBlzbbdmxbMapper dwsEastBlzbbdmxbMapper;

    /**
     * 查询East比例再保保单明细
     *
     * @param id East比例再保保单明细主键
     * @return East比例再保保单明细
     */
    @Override
    public DwsEastBlzbbdmxbDTO selectDwsEastBlzbbdmxbById(Long id) {
        DwsEastBlzbbdmxbEntity dwsEastBlzbbdmxbEntity = dwsEastBlzbbdmxbMapper.selectDwsEastBlzbbdmxbById(id);
        return ReinsuObjectUtil.convertModel(dwsEastBlzbbdmxbEntity, DwsEastBlzbbdmxbDTO.class);
    }

    /**
     * 查询East比例再保保单明细列表
     *
     * @param dwsEastBlzbbdmxbQuery East比例再保保单明细
     * @return East比例再保保单明细
     */
    @Override
    public List<DwsEastBlzbbdmxbDTO> selectDwsEastBlzbbdmxbList(DwsEastBlzbbdmxbQuery dwsEastBlzbbdmxbQuery) {
        List<DwsEastBlzbbdmxbEntity> list = dwsEastBlzbbdmxbMapper.selectDwsEastBlzbbdmxbList(dwsEastBlzbbdmxbQuery);
        return ReinsuObjectUtil.convertList(list, DwsEastBlzbbdmxbDTO.class);
    }

    @Override
	public List<Long> selectWaitSetLshBlzbbdmxbListByBillLsh(String billLsh, int limit) {
    	return dwsEastBlzbbdmxbMapper.selectWaitSetLshBlzbbdmxbListByBillLsh(billLsh, limit);
	}

	/**
     * 新增East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbDTO East比例再保保单明细
     * @return 结果
     */
    @Override
    public int insertDwsEastBlzbbdmxb(DwsEastBlzbbdmxbDTO dwsEastBlzbbdmxbDTO) {
        DwsEastBlzbbdmxbEntity dwsEastBlzbbdmxbEntity = ReinsuObjectUtil.convertModel(dwsEastBlzbbdmxbDTO, DwsEastBlzbbdmxbEntity.class);
        dwsEastBlzbbdmxbEntity.setCreateTime(DateUtils.getNowDate());
        return dwsEastBlzbbdmxbMapper.insertDwsEastBlzbbdmxb(dwsEastBlzbbdmxbEntity);
    }

    @Override
	public int insertDwsEastBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb) {
		return dwsEastBlzbbdmxbMapper.insertDwsEastBlzbbdmxbFormTrade(zbzdxxb);
	}

	@Override
	public int insertDwsEastPreBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb) {
		return dwsEastBlzbbdmxbMapper.insertDwsEastPreBlzbbdmxbFormTrade(zbzdxxb);
	}

	/**
     * 修改East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbDTO East比例再保保单明细
     * @return 结果
     */
    @Override
    public int updateDwsEastBlzbbdmxb(DwsEastBlzbbdmxbDTO dwsEastBlzbbdmxbDTO) {
        DwsEastBlzbbdmxbEntity dwsEastBlzbbdmxbEntity = ReinsuObjectUtil.convertModel(dwsEastBlzbbdmxbDTO, DwsEastBlzbbdmxbEntity.class);
        return dwsEastBlzbbdmxbMapper.updateDwsEastBlzbbdmxb(dwsEastBlzbbdmxbEntity);
    }

    @Override
	public int updateDwsEastBlzbbdmxbLsh(List<Map<String, Object>> blzbbdmxbList) {
    	int result = 0;
		try {
			String columnNames = "ID,LSH,UPDATE_BY,UPDATE_TIME";
			StarRocksOperationResult starRocksResult = starRocksConnector.update("T_DWS_EAST_BLZBBDMXB", ReinsuJsonUtil.toJsonString(blzbbdmxbList), columnNames);
			String status = StringUtils.trimToEmpty(starRocksResult.getStatus());
			if(!("success").equalsIgnoreCase(status)) {//操作失败
				log.error("再保批量更新East比例再保保单明细流水号失败, starRocksResult:{}", ReinsuJsonUtil.toJsonString(starRocksResult));
			}else {
				result = blzbbdmxbList.size();
			}
			return result;
		} catch (Exception e) {
			log.error("再保批量更新East比例再保保单明细流水号出错, 错误原因", e);
			return 0;
		}
	}

	/**
     * 批量删除East比例再保保单明细
     *
     * @param ids 需要删除的East比例再保保单明细主键
     * @return 结果
     */
    @Override
    public int deleteDwsEastBlzbbdmxbByIds(Long[] ids) {
        return dwsEastBlzbbdmxbMapper.deleteDwsEastBlzbbdmxbByIds(ids);
    }

    /**
     * 删除East比例再保保单明细信息
     *
     * @param id East比例再保保单明细主键
     * @return 结果
     */
    @Override
    public int deleteDwsEastBlzbbdmxbById(Long id) {
        return dwsEastBlzbbdmxbMapper.deleteDwsEastBlzbbdmxbById(id);
    }

	@Override
	public Result importDwsEastBlzbbdmxb(Long zbzdxxbId, MultipartFile file) {
		try {
			DwsEastZbzdxxbEntity zbzdxxb = dwsEastZbzdxxbMapper.selectDwsEastZbzdxxbById(zbzdxxbId);
			if(zbzdxxb == null) {
				return Result.error("账单信息不存在");
			}
			if(CedeoutEnums.导入状态_已导入.getValue() == zbzdxxb.getImportStatus()) {
				return Result.error("账单已导入比例再保保单明细，不允许重复导入。");
			}
			if(ReportPushStatus.已推送.getCode() == zbzdxxb.getPushStatus()) {
				return Result.error("账单已推送至报送平台，不允许导入比例再保保单明细。");
			}
        	String fileName = FileUploadUtils.upload(fileService.getStoragePath() + "east/blzbbdmxb/", file);
        	CompletableFuture.runAsync(() -> {
        		EastBlzbbdmxbReadListener readListener = new EastBlzbbdmxbReadListener(zbzdxxb, redisService, starRocksConnector);
    			EasyExcel.read(FileUtil.getInputStream(fileName), ImportEastBlzbbdmxbDTO.class, readListener).sheet().doRead();
        	});
			return Result.success("文件上传成功, 数据后台导入中, 请稍后查询导入结果。", HttpStatus.HTTP_OK);
		}catch(Exception e) {
			log.error("再保导入East比例再保保单明细出错, zbzdxxbId:{}, 错误原因:", zbzdxxbId, e);
			return Result.error("导入失败（系统异常），请联系管理员");
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public void exportDwsEastBlzbbdmxb(HttpServletResponse response, Long[] ids) {
		OutputStream os = null;
		final int pageSize = 10000;
		ExcelWriter excelWriter = null;
		try {
			if(ids == null || ids.length <= 0) {
				return;
			}
			List<DwsEastZbzdxxbEntity> zbzdxxbList = dwsEastZbzdxxbMapper.selectDwsEastZbzdxxbListByIds(ids);
			if(CollUtil.isEmpty(zbzdxxbList)) {
				log.info("导出East比例再保保单明细结束, 要导出的账单不存在, ids:{}", ids.toString());
				return;
			}
			Map<String, Object> headers = this.getHeaders();
			List<String> fieldList = (List<String>)headers.get("fieldList");
			List<List<String>> headerList = (List<List<String>>)headers.get("titleList");
			Map<String, Map<String, String>> fieldMapping = (Map<String, Map<String, String>>)headers.get("fieldMapping");
			String fileName = URLEncoder.encode("再保East比例再保保单明细" + FileSuffix.EXCEL.getSuffix(), "utf-8");
			
			os = response.getOutputStream();
    		response.setCharacterEncoding("utf-8");
    		response.setHeader("Content-disposition", "attachment;filename=" + fileName);
    		response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    		excelWriter = EasyExcel.write(os).registerWriteHandler(this.getCellStyle()).head(headerList).build();
			for(DwsEastZbzdxxbEntity zbzdxxb : zbzdxxbList) {
				int totalRows = dwsEastBlzbbdmxbMapper.selectBlzbbdmxbCounttByBillLsh(zbzdxxb.getLsh());
				if(totalRows <= 0) {
					continue;
				}
				WriteSheet writeSheet = EasyExcel.writerSheet(zbzdxxb.getLsh()).build();
				
				int totalPage = (totalRows+pageSize-1)/pageSize;
				for(int pageNo=1; pageNo<=totalPage; pageNo++) {
					int startRows = (pageNo - 1) * pageSize;
					List<DwsEastBlzbbdmxbEntity> blzbbdmxbList = dwsEastBlzbbdmxbMapper.selectBlzbbdmxbByBillLsh(zbzdxxb.getLsh(), pageSize, startRows);
					if(CollUtil.isNotEmpty(blzbbdmxbList)) {
            			excelWriter.write(this.getDatas(fieldList, fieldMapping, blzbbdmxbList), writeSheet);
					}
				}
			}
		}catch(Exception e) {
			log.error("再保导出East比例再保保单明细出错, ids:{}, 错误原因:", ids.toString(), e);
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
		Field [] fields = ReflectUtil.getFields(DwsEastBlzbbdmxbDTO.class);
		for(Field field : fields) {
			Excel excel = field.getAnnotation(Excel.class);
			if(excel != null && (Type.ALL == excel.type() || Type.EXPORT == excel.type())) {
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
	
	private List<List<Object>> getDatas(List<String> fieldList, Map<String, Map<String, String>> fieldMapping, List<DwsEastBlzbbdmxbEntity> blzbbdmxbList) {
		List<List<Object>> datas = new ArrayList<List<Object>>();
		for(DwsEastBlzbbdmxbEntity blzbbdmxb : blzbbdmxbList) {
			List<Object> rowDatas = Lists.newArrayList();
			for(String field : fieldList) {
				Object dataValue = BeanUtil.getFieldValue(blzbbdmxb, field);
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
