package com.reinsurance.constant.converter;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.reinsurance.enums.BasicDataEnums;

import java.math.BigDecimal;

/**
 * 导入导出，性别转换
 */
public class SexConverter implements Converter<Integer> {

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
        BigDecimal numberValue = context.getReadCellData().getNumberValue();
        //按数字获取
        if (ObjectUtil.isNotNull(numberValue)) {
            //若导入的是编码，直接返回
            return numberValue.intValue();
        }
        //导入的可能是汉字
        String stringValue = context.getReadCellData().getStringValue();
        if ("男".equals(stringValue) || "0".equals(stringValue)) {
            return 0;
        }
        if ("女".equals(stringValue) || "1".equals(stringValue)) {
            return 1;
        }
        return null;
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
        return new WriteCellData<>(0 == value ? "男" : "女");
    }

}
