package com.reinsurance.constant.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.reinsurance.enums.BasicDataEnums;

import java.util.Optional;

/**
 * 导入导出，是否优选体转换，默认标准体
 * 0=次标体,1=标准体,2=优选体
 */
public class InusredMrtclstConverter implements Converter<Integer> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Integer.class;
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
    public Integer convertToJavaData(ReadConverterContext<?> context) throws Exception {
        String stringValue = context.getReadCellData().getStringValue();
        return BasicDataEnums.InusredMrtclst.getCodeByDesc(stringValue);
    }

    /**
     * 将Java对象转换为excel对象 - 写
     * @param context write context
     * @return
     * @throws Exception
     */
    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<Integer> context) throws Exception {
        Integer value = context.getValue();
        return new WriteCellData<>(Optional.ofNullable(BasicDataEnums.InusredMrtclst.getDescByCode(value)).orElse(""));
    }

}
