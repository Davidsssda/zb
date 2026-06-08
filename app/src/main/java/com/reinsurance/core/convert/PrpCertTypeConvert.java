package com.reinsurance.core.convert;

import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.StringUtils;

public class PrpCertTypeConvert{

	public static String convert(String srcValue){
		String dictValue = DictUtils.getDictValue("appnt_insured_id_type", srcValue);
		if(StringUtils.isBlank(dictValue)){
			return srcValue;
		}
		return dictValue;
	}

}
