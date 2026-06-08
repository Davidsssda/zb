package com.reinsurance.constant.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.reinsurance.enums.BasicDataEnums;
import java.util.Optional;

/**
 * 导入导出，交费频率转换，默认 年交
 * 0=趸交,1=月交,12=年交
 */
public class PayIntvConverter implements Converter<Integer> {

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
        return Optional.ofNullable(BasicDataEnums.PayIntv.getCodeByDesc(stringValue)).orElse(BasicDataEnums.PayIntv.PI_2.getCode());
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
        return new WriteCellData<>(Optional.ofNullable(BasicDataEnums.PayIntv.getDescByCode(value)).orElse(BasicDataEnums.PayIntv.PI_2.getDesc()));
    }

}
