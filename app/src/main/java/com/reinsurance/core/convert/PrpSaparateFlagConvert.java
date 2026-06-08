package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpSaparateFlagConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("prp_saparate_flag", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
