package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpInsuredSexConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("sys_user_sex", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
