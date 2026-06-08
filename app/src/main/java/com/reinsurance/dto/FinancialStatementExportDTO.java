package com.reinsurance.dto;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import java.math.BigDecimal;
import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 财务报表导出实体
 */
@Data
public class FinancialStatementExportDTO {

    @ColumnWidth(25)
    @ExcelProperty("机构")
    private String orgName;

    @ColumnWidth(15)
    @ExcelProperty("产品代码")
    private String riskCode;

    @ColumnWidth(30)
    @ExcelProperty("产品名称")
    private String riskName;

    @ColumnWidth(20)
    @ExcelProperty("应付再保费")
    private BigDecimal repremiumPayable;

    @ColumnWidth(20)
    @ExcelProperty("再保佣金")
    private BigDecimal cedeoutCommission;

    @ColumnWidth(20)
    @ExcelProperty("摊回赔款支出")
    private BigDecimal returnClaim1;

    @ColumnWidth(20)
    @ExcelProperty("摊回年金给付")
    private BigDecimal returnAnnuity = BigDecimal.ZERO;

    @ColumnWidth(20)
    @ExcelProperty("摊回满期给付")
    private BigDecimal returnExpiredGold;

    @ColumnWidth(20)
    @ExcelProperty("摊回死亡给付")
    private BigDecimal returnClaim2;

    @ColumnWidth(20)
    @ExcelProperty("摊回伤残给付")
    private BigDecimal returnMaim = BigDecimal.ZERO;

    @ColumnWidth(20)
    @ExcelProperty("摊回医疗给付")
    private BigDecimal returnClaim3;

    @ColumnWidth(15)
    @ExcelProperty("数据标识")
    private String dataIdentification;

}
