package com.reinsurance.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.multipart.MultipartFile;

import com.reinsurance.query.DwsEastBlzbbdmxbQuery;
import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsEastBlzbbdmxbDTO;
import com.reinsurance.dto.DwsEastZbzdxxbDTO;

/**
 * East比例再保保单明细Service接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface IDwsEastBlzbbdmxbService {
    /**
     * 查询East比例再保保单明细
     *
     * @param id East比例再保保单明细主键
     * @return East比例再保保单明细DTO
     */
    public DwsEastBlzbbdmxbDTO selectDwsEastBlzbbdmxbById(Long id);

    /**
     * 查询East比例再保保单明细列表
     *
     * @param dwsEastBlzbbdmxbQuery East比例再保保单明细Query
     * @return East比例再保保单明细DTO 集合
     */
    List<DwsEastBlzbbdmxbDTO> selectDwsEastBlzbbdmxbList(DwsEastBlzbbdmxbQuery dwsEastBlzbbdmxbQuery);

    /**
     * 查询East比例再保保单明细流水号为空的数据
     * @param billLsh
     * @param limit 
     * @return East比例再保保单明细DTO 集合
     */
    List<Long> selectWaitSetLshBlzbbdmxbListByBillLsh(String billLsh, int limit);
    
    /**
     * 新增East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbDTO East比例再保保单明细DTO
     * @return 结果
     */
    int insertDwsEastBlzbbdmxb(DwsEastBlzbbdmxbDTO dwsEastBlzbbdmxbDTO);
    
    /**
     * 批量插入比例再保保单明细数据(insert into t_dws_east_blzbbdmxb select from t_dws_reinsu_trade where bill_no in (?))
     * @param zbzdxxb
     * @return
     */
    int insertDwsEastBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb);
    
    /**
     * 批量插入比例再保保单明细数据(insert into t_dws_east_blzbbdmxb select from t_dws_reinsu_trade where id in (?))
     * @param tradeIds
     * @param zbzdxxb
     * @return
     */
    int insertDwsEastPreBlzbbdmxbFormTrade(DwsEastZbzdxxbDTO zbzdxxb);

    /**
     * 修改East比例再保保单明细
     *
     * @param dwsEastBlzbbdmxbDTO East比例再保保单明细DTO
     * @return 结果
     */
    int updateDwsEastBlzbbdmxb(DwsEastBlzbbdmxbDTO dwsEastBlzbbdmxbDTO);
    
    /**
     * 更新East比例再保保单明细流水号
     *
     * @param blzbbdmxbList
     * @return 结果
     */
    int updateDwsEastBlzbbdmxbLsh(List<Map<String, Object>> blzbbdmxbList);

    /**
     * 批量删除East比例再保保单明细
     *
     * @param ids 需要删除的East比例再保保单明细主键集合
     * @return 结果
     */
    int deleteDwsEastBlzbbdmxbByIds(Long[] ids);

    /**
     * 删除East比例再保保单明细信息
     *
     * @param id East比例再保保单明细主键
     * @return 结果
     */
    int deleteDwsEastBlzbbdmxbById(Long id);
    
    /**
     * 导入East比例再保保单明细
     * @param zbzdxxbId	账单Id
     * @param file	
     */
    Result importDwsEastBlzbbdmxb(Long zbzdxxbId, MultipartFile file);
    
    /**
     * 导出East比例再保保单明细
     * @param response
     * @param ids	账单Id集合
     */
    void exportDwsEastBlzbbdmxb(HttpServletResponse response, Long [] ids);
}
