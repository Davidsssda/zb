package com.reinsurance.constant.converter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.reinsurance.enums.BasicDataEnums;
import java.util.Optional;

/**
 * 导入导出，期间单位转换，默认 年
 * Y=年,A=岁
 */
public class PayUnitConverter implements Converter<String> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    /**
     * 将excel对象转换为Java对象 - 读
     * @param context read converter context
     * @return
     * @throws Exception
     */
    @Override
    public String convertToJavaData(ReadConverterContext<?> context) throws Exception {
        String stringValue = context.getReadCellData().getStringValue();
        if (StrUtil.isBlank(stringValue)) {
            return null;
        }
        //检查导入的是否为编码
        if (StrUtil.isNotBlank(BasicDataEnums.PayUnit.getDescByCode(stringValue))) {
            //已经是编码，直接返回编码
            return stringValue;
        }
        //检查导入的是否为汉字
        String code = BasicDataEnums.PayUnit.getCodeByDesc(stringValue);
        if (StrUtil.isNotBlank(code)) {
            //如果能根据汉字转换为编码，说明导入的是汉字，返回编码
            return code;
        }
        return stringValue;
    }

    /**
     * 将Java对象转换为excel对象 - 写
     * @param context write context
     * @return
     * @throws Exception
     */
    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<String> context) throws Exception {
        String value = context.getValue();
        return new WriteCellData<>(Optional.ofNullable(BasicDataEnums.PayUnit.getDescByCode(value)).orElse(BasicDataEnums.PayUnit.YEAR.getDesc()));
    }

}
