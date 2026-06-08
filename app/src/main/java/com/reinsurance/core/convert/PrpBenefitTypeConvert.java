package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpBenefitTypeConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("rlm_supervise_liability", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
