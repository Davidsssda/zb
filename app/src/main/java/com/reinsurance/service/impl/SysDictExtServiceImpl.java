package com.reinsurance.service.impl;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.system.service.ISysDictDataService;
import com.jd.lightning.system.service.ISysDictTypeService;
import com.reinsurance.constant.RsConstant;
import com.reinsurance.service.ISysDictExtService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;

@Service
@DataSource(DataSourceType.MASTER)
public class SysDictExtServiceImpl implements ISysDictExtService {
	
	@Autowired
    private ISysDictDataService sysDictDataService;
	
	@Autowired
    private ISysDictTypeService sysDictTypeService;
	
	@Override
	public List<SysDictData> selectDictDataList(String dictType) {
		List<SysDictData> sysDictDataList = sysDictTypeService.selectDictDataByType(dictType);
		if(CollUtil.isEmpty(sysDictDataList)) {
			return null;
		}
		if(CollUtil.isNotEmpty(sysDictDataList)) {
    		Collections.sort(sysDictDataList, (column1, column2) -> column1.getDictSort().compareTo(column1.getDictSort()));
    	}
		return sysDictDataList;
	}
	
	@Override
	public Map<String, String> selectDictDataMap(String dictType) {
		List<SysDictData> sysDictDataList = sysDictTypeService.selectDictDataByType(dictType);
		if(CollUtil.isEmpty(sysDictDataList)) {
			return MapUtil.newHashMap();
		}
		return sysDictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
	}

	@Override
	public String selectDictLabel(String dictType, String dictValue) {
		return sysDictDataService.selectDictLabel(dictType, dictValue);
	}

	@Override
	public Map<String, Map<String, String>> getColumnMappingDict(){
    	//获取所有需要映射字段的字典信息
		Map<String, Map<String, String>> columnMappingDictMap = new HashMap<String, Map<String, String>>();
		List<SysDictData> tradeColumnMappingDict = sysDictTypeService.selectDictDataByType(RsConstant.tradeColumnMappingDict);
		for(SysDictData mapping : tradeColumnMappingDict) {
			List<SysDictData> dictDataList = sysDictTypeService.selectDictDataByType(mapping.getDictLabel());
			Map<String, String> dictDataListHash = new HashMap<String, String>();
			if(CollUtil.isNotEmpty(dictDataList)) {
				dictDataListHash = dictDataList.stream().collect(Collectors.toMap(dict -> dict.getDictValue(), dict -> dict.getDictLabel()));
			}
			columnMappingDictMap.put(mapping.getDictValue(), dictDataListHash);
		}
		return columnMappingDictMap;
    }

}
