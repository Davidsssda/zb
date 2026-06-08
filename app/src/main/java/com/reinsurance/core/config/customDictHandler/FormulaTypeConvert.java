package com.reinsurance.core.config.customDictHandler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.core.text.Convert;
import com.jd.lightning.common.utils.DictUtils;
import com.jd.lightning.common.utils.poi.ExcelHandlerAdapter;

public class FormulaTypeConvert  implements ExcelHandlerAdapter {

    @Override
    public Object format(Object val, String[] strings) {
        if (ObjectUtil.isNull(val)) {
            return null;
        }
        String result = DictUtils.getDictLabel("formula_type", Convert.toStr(val), ",");
        if (StrUtil.isNotBlank(result)) {
            return result;
        }
        return DictUtils.getDictLabel("formula_type_other", Convert.toStr(val), ",");
    }

}
