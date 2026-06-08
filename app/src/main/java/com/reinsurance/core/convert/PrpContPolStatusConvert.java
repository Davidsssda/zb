package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpContPolStatusConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("prp_cont_pol_duty_status", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
