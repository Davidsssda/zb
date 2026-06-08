package com.reinsurance.track.factory;

import java.util.Map;

import com.reinsurance.track.ContTrackAdapter;

import cn.hutool.core.map.MapUtil;

public class ContTrackAdapterFactory {
	
	private static Map<Integer, ContTrackAdapter> contTrackAdapterMap;
	
	public static void init(Map<String, ContTrackAdapter> adapterClassMap) {
		if(MapUtil.isNotEmpty(adapterClassMap)) {
			contTrackAdapterMap = MapUtil.newHashMap(adapterClassMap.size());
			for(String className : adapterClassMap.keySet()) {
				ContTrackAdapter contTrackAdapter = adapterClassMap.get(className);
				contTrackAdapterMap.put(contTrackAdapter.getBusiType(), contTrackAdapter);
			}
		}
	}
	
	public static ContTrackAdapter getAdapter(Integer busiType) {
		return contTrackAdapterMap.get(busiType);
	}
}
