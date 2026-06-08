package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpEventTypeConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("prp_event_type", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
