package com.reinsurance.service;

import java.util.List;

import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.DwsPrpAccountDTO;
import com.reinsurance.query.DwsReinsuSettleBillQuery;
import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsEastZbzdxxbDTO;
import com.reinsurance.dto.DwsReinsuSettleBillDTO;

/**
 * 再保结算账单Service接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface IDwsReinsuSettleBillService {
    /**
     * 查询再保结算账单
     *
     * @param id 再保结算账单主键
     * @return 再保结算账单DTO
     */
    public DwsReinsuSettleBillDTO selectDwsReinsuSettleBillById(Long id);
    
    /**
     * 查询再保结算账单
     *
     * @param billNo 账单号
     * @return 再保结算账单
     */
    public DwsReinsuSettleBillDTO selectDwsReinsuSettleBillByBillNo(String billNo);
    
    /**
     * 查询再保结算账单列表
     *
     * @param dwsReinsuSettleBillQuery 再保结算账单Query
     * @return 再保结算账单DTO 集合
     */
    List<DwsReinsuSettleBillDTO> selectDwsReinsuSettleBillList(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery);
    
    /**
     * 导出账单对应的分出摊回明细数据
     * @param response
     * @param ids
     */
    void exportDwsReinsuTradeListByBillIds(HttpServletResponse response, Long[] ids);
    
    /**
     * 批量生成账单（只传入companyCode、accountPeriod、accountStartDate、accountEndDate）
     * @param dwsReinsuSettleBillQuery
     * @return
     */
    Result insertBatchReinsuSettleBill(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery);

    /**
     * 修改再保结算账单
     *
     * @param dwsReinsuSettleBillDTO 再保结算账单DTO
     * @return 结果
     */
    int updateDwsReinsuSettleBill(DwsReinsuSettleBillDTO dwsReinsuSettleBillDTO);

    /**
     * 批量删除再保结算账单
     *
     * @param ids 需要删除的再保结算账单主键集合
     * @return 结果
     */
    int deleteDwsReinsuSettleBillByIds(Long[] ids);

    /**
     * 删除再保结算账单信息
     *
     * @param id 再保结算账单主键
     * @return 结果
     */
    int deleteDwsReinsuSettleBillById(Long id);
    
    /**
     * 查询再保结算账单转换为East账单
     *
     * @param dwsReinsuSettleBillQuery 再保结算账单Query
     * @return East账单DTO集合
     */
    List<DwsEastZbzdxxbDTO> selectSettleBillAsZbzdxxb(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery);

    /**
     * 查询再保结算账单转换为保单登记账单
     *
     * @param dwsReinsuSettleBillQuery 再保结算账单Query
     * @return 保单登记账单DTO集合
     */
    List<DwsPrpAccountDTO> selectSettleBillAsPrpAccount(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery);
}
