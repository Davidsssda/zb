package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpPayStatusCodeConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("prp_pay_status_code", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
