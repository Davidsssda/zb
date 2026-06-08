package com.reinsurance.service;

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import com.reinsurance.dto.DwsPrpAccountDTO;
import org.springframework.web.multipart.MultipartFile;

import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsPrpContDTO;
import com.reinsurance.query.DwsPrpContQuery;

/**
 * 再保首续期险种明细Service接口
 *
 * @author admin
 * @date 2025-06-30
 */
public interface IDwsPrpContService {
    
    /**
     * 查询再保首续期险种明细
     *
     * @param Id 再保首续期险种明细主键
     * @return 再保首续期险种明细
     */
    public DwsPrpContDTO selectDwsPrpContById(Long Id);

    /**
     * 查询再保首续期险种明细列表
     *
     * @param dwsPrpContQuery 再保首续期险种明细
     * @return 再保首续期险种明细集合
     */
    public List<DwsPrpContDTO> selectDwsPrpContList(DwsPrpContQuery dwsPrpContQuery);

    /**
     * 新增再保首续期险种明细
     *
     * @param dwsPrpContDTO 再保首续期险种明细
     * @return 结果
     */
    public int insertDwsPrpCont(DwsPrpContDTO dwsPrpContDTO);

    /**
     * 批量新增再保首续期险种明细
     *
     * @param dwsPrpContList 再保首续期险种明细列表
     * @return 结果
     */
    public int insertBatchDwsPrpCont(List<DwsPrpContDTO> dwsPrpContList);

    /**
     * 修改再保首续期险种明细
     *
     * @param dwsPrpContDTO 再保首续期险种明细
     * @return 结果
     */
    public int updateDwsPrpCont(DwsPrpContDTO dwsPrpContDTO);

    /**
     * 批量删除再保首续期险种明细
     *
     * @param Ids 需要删除的再保首续期险种明细主键集合
     * @return 结果
     */
    public int deleteDwsPrpContByIds(Long[] Ids);

    /**
     * 删除再保首续期险种明细信息
     *
     * @param Id 再保首续期险种明细主键
     * @return 结果
     */
    public int deleteDwsPrpContById(Long Id);

    /**
     * 批量插入首续期险种明细数据（已结算）
     * @param account
     * @return
     */
    public int insertDwsPrpContFormTrade(DwsPrpAccountDTO account);

    /**
     * 批量插入首续期险种明细数据（未结算）
     * @param account
     * @return
     */
    public int insertPreDwsPrpContFormTrade(DwsPrpAccountDTO account);

    /**
     * 查询再保首续期险种明细交易编码为空的数据
     * @param accTransNo
     * @param limit
     * @return East比例再保保单明细DTO 集合
     */
    public List<Long> selectWaitSetTransNoDwsPrpContListByAccTransNo(String accTransNo, int limit);

    /**
     * 批量更新再保首续期险种明细交易编码（streamload方式）
     * @param contList
     * @return
     */
    public int updateDwsPrpContTransactionNo(List<Map<String, Object>> contList);

    /**
     * 导入再保首续期险种明细
     *
     * @param accountId 所属账单Id
     * @param file 导入文件
     * @return 结果
     */
    public Result importDwsPrpCont(Long accountId, MultipartFile file);

    /**
     * 导出再保首续期险种明细
     *
     * @param response 响应对象
     * @param accountIds 所属账单Id集合
     */
    public void exportDwsPrpCont(HttpServletResponse response, Long[] accountIds);
}
