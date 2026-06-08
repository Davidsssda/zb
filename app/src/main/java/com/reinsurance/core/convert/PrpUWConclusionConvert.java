package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpUWConclusionConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("prp_uw_conclusion", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
