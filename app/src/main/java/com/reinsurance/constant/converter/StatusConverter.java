package com.reinsurance.constant.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.reinsurance.enums.BasicDataEnums;

import java.util.Optional;

/**
 * 导入导出，状态转换，默认 有效
 * 0=有效,1=无效
 */
public class StatusConverter implements Converter<Integer> {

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
    public Integer convertToJavaData(ReadConverterContext<?> context) throws Exception {
        String stringValue = context.getReadCellData().getStringValue();
        return Optional.ofNullable(BasicDataEnums.Status.getCodeByDesc(stringValue)).orElse(BasicDataEnums.Status.STATUS_0.getCode());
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
        return new WriteCellData<>(Optional.ofNullable(BasicDataEnums.Status.getDescByCode(value)).orElse(BasicDataEnums.Status.STATUS_0.getDesc()));
    }

}
