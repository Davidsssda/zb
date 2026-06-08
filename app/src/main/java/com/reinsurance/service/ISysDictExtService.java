package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import com.jd.lightning.common.core.domain.entity.SysDictData;

public interface ISysDictExtService {
	
	public List<SysDictData> selectDictDataList(String dictType);
	
	public Map<String, String> selectDictDataMap(String dictType);
	
	public String selectDictLabel(String dictType, String dictValue);
	
	public Map<String, Map<String, String>> getColumnMappingDict();
}
