package com.reinsurance.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.reinsurance.dto.*;
import com.reinsurance.domain.DwsReinsuSettleBillEntity;
import com.reinsurance.domain.DwsReinsuTradeEntity;
import com.reinsurance.query.CedeoutBatchLogQuery;
import com.reinsurance.query.DwsReinsuSettleBillQuery;
import com.reinsurance.query.DwsReinsuTradeBillDetailQuery;
import com.reinsurance.query.DwsReinsuTradeQuery;
import com.reinsurance.query.ReInsuranceReportDataQuery;

/**
 * 再保分出摊回明细Mapper接口
 * 
 * @author admin
 * @date 2024-04-18
 */
public interface DwsReinsuTradeMapper 
{
    /**
     * 查询再保分出摊回明细
     * 
     * @param id 再保分出摊回明细主键
     * @return 再保分出摊回明细
     */
    DwsReinsuTradeEntity selectDwsReinsuTradeById(Long id);

    /**
     * 查询再保分出摊回明细列表
     * 
     * @param dwsReinsuTradeQuery 再保分出摊回明细
     * @return 再保分出摊回明细集合
     */
    List<DwsReinsuTradeEntity> selectDwsReinsuTradeList(DwsReinsuTradeQuery dwsReinsuTradeQuery);
    
    /**
     * 获取分出/未达溢额线的分出摊回明细
     * @param dwsReinsuTradeQuery
     * @return
     */
    List<AnomalousDataDTO> selectInsuredList(DwsReinsuTradeQuery dwsReinsuTradeQuery);

    /**
     * 新增再保分出摊回明细
     * 
     * @param dwsReinsuTradeEntity 再保分出摊回明细
     * @return 结果
     */
    int insertDwsReinsuTrade(DwsReinsuTradeEntity dwsReinsuTradeEntity);

    /**
     * 修改再保分出摊回明细
     * 
     * @param dwsReinsuTradeEntity 再保分出摊回明细
     * @return 结果
     */
    int updateDwsReinsuTrade(DwsReinsuTradeEntity dwsReinsuTradeEntity);
    
    /**
     * 修改再保分出摊回明细
     *
     * @param dwsReinsuTradeQuery 再保分出摊回明细
     * @return 结果
     */
    int updateReleasePreviousDwsReinsuTrade(DwsReinsuTradeQuery dwsReinsuTradeQuery);
    
    /**
     * 删除再保分出摊回明细
     * 
     * @param id 再保分出摊回明细主键
     * @return 结果
     */
    int deleteDwsReinsuTradeById(Long id);

    /**
     * 批量删除再保分出摊回明细
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteDwsReinsuTradeByIds(Long[] ids);
    
    /**
     * 修改复制分出记录的计算分出保费的字段（根据源数据修改）
     * @return
     */
    int updateCopyDwsReinsuTradeBySrcDwsReinsuTrade();
    
    /**
     * 查询待出分的记录（按指定规则排序）
     * @param dwsReinsuTradeQuery	查询条件
     * @return
     */
    List<DwsReinsuTradeEntity> selectWaitCedeoutDwsReinsuTrade(DwsReinsuTradeQuery dwsReinsuTradeQuery);
    
    /**
     * 获取被保险人已使用的风险保额
     * @param dwsReinsuTradeQuery
     * @return
     */
    BigDecimal selectOccupyRiskAmountByInsuredNo(DwsReinsuTradeQuery dwsReinsuTradeQuery);
    
    /**
     * 异常数据计算列表
     * @param cedeoutBatchLogQuery
     * @return
     */
    List<AnomalousDataDTO> selectAnomalousDataCalcList(CedeoutBatchLogQuery cedeoutBatchLogQuery);
    
    /**
     * 账单列表
     * @param cedeoutBillQuery
     * @return
     */
    List<DwsReinsuTradeBillDetailDTO> selectReinsuTradeBillList(DwsReinsuTradeBillDetailQuery cedeoutBillQuery);
    
    /**
     * 调整账单
     * 
     * @param cedeoutBillDTO 再保账单
     * @return 结果
     */
    int updateAdjustReinsuTradeBill(DwsReinsuTradeBillDetailDTO cedeoutBillDTO);
    
    /**
     * 获取再保报表数据总条数
     * @param reInsuranceReportDataQuery
     * @return
     */
    Integer selectReportDataCount(ReInsuranceReportDataQuery reInsuranceReportDataQuery);
    
    /**
     * 获取再保报表数据
     * @param reInsuranceReportDataQuery
     * @return
     */
    List<Map<String, Object>> selectReportDataList(ReInsuranceReportDataQuery reInsuranceReportDataQuery);
    
    /**
     * 获取再保报表汇总数据
     * @param reInsuranceReportDataQuery
     * @return
     */
    List<Map<String, Object>> selectSummaryReportData(ReInsuranceReportDataQuery reInsuranceReportDataQuery);
    
    /**
     * 查询待摊回（详见Mapper层sql）的分出数据集合
     * @param dwsReinsuTradeQuery
     * @return
     */
    List<DwsReinsuTradeEntity> selectWaitReturnOnCedeoutReinsuTrade(DwsReinsuTradeQuery dwsReinsuTradeQuery);
    
    /**
     * 批量新增再保分出摊回
     * @param dwsReinsuTradeList 再保分出摊回集合
     * @return 结果
     */
    int insertBatchDwsReinsuTrade(@Param("dwsReinsuTradeList") List<DwsReinsuTradeEntity> dwsReinsuTradeList);
    
    /**
     * 修改分出数据的摊回状态（释放风险保额）适用于未达溢额线的分出记录
     * @param cedeoutReinsuTrade
     * @return
     */
    int updateCedeoutTradeReturnStatus(DwsReinsuTradeEntity cedeoutReinsuTrade);
    
    /**
     * 根据再保公司、账期查询涉及到的再保合同
     * @param dwsReinsuSettleBillQuery
     * @return
     */
    List<Map<String, Object>> selectIncludedContractByCommpanyCode(DwsReinsuSettleBillQuery dwsReinsuSettleBillQuery);
    
    /**
     * 根据再保结算账单-更新分出/摊回记录的账单号
     * @param dwsReinsuSettleBillEntity
     * @return
     */
    int updateDwsReinsuTradeBillNo(DwsReinsuSettleBillEntity dwsReinsuSettleBillEntity);
    
    /**
     * 根据账单号更新分出摊回的确认状态
     * @param dwsReinsuSettleBillEntity
     * @return
     */
    int updateDwsReinsuTradeConfirmStatus(DwsReinsuSettleBillEntity dwsReinsuSettleBillEntity);
    
    /**
     * 根据账单编号查询分出摊回明细数据总条数
     * @param billNo
     * @return
     */
    int selectDwsReinsuTradeCountByBillNo(@Param("billNo") String billNo);
    
    /**
     * 根据账单编号查询分出摊回明细数据
     * @param outColumns
     * @param billNo
     * @param pageSize
     * @param startRows
     * @return
     */
    List<Map<String, Object>> selectDwsReinsuTradeListByBillNo(@Param("outColumns")List<String> outColumns, @Param("billNo") String billNo, @Param("pageSize") int pageSize, @Param("startRows")int startRows);
    
    /**
     * 根据账单号汇总账单对应的分保费、分保佣金、退回分保费、退回分保佣金、摊回理赔款、摊回满期金、摊回生存金
     * @param billNos
     * @return
     */
    List<DwsEastZbzdxxbDTO> selectDwsReinsuTradeMoneyByBillNos(@Param("billNos") List<String> billNos);
    
    /**
     * 分组汇总分出摊回记录转换为East预提账单
     * @param dwsReinsuTradeQuery
     * @return
     */
    List<DwsEastZbzdxxbDTO> selectDwsReinsuTradeGroupSummaryAsZbzdxxb(DwsReinsuTradeQuery dwsReinsuTradeQuery);

    /**
     * 根据账单号汇总账单对应的分保费、分保佣金、退回分保费、退回分保佣金、摊回理赔款、摊回满期金、摊回生存金
     * @param billNos
     * @return
     */
    List<DwsPrpAccountDTO> selectDwsReinsuTradeSummaryMoneyAsPrpAccount(@Param("billNos") List<String> billNos);

    /**
     * 分组汇总分出摊回记录转换为保单登记未结算账单
     * @param dwsReinsuTradeQuery
     * @return
     */
    List<DwsPrpAccountDTO> selectDwsReinsuTradeGroupSummaryAsPrpAccount(DwsReinsuTradeQuery dwsReinsuTradeQuery);
}