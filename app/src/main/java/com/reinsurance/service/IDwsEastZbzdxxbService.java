package com.reinsurance.service;

import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.multipart.MultipartFile;

import com.reinsurance.query.DwsEastZbzdxxbQuery;
import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsEastZbzdxxbDTO;

/**
 * East再保账单信息Service接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface IDwsEastZbzdxxbService {
    /**
     * 查询East再保账单信息
     *
     * @param id East再保账单信息主键
     * @return East再保账单信息DTO
     */
    public DwsEastZbzdxxbDTO selectDwsEastZbzdxxbById(Long id);

    /**
     * 查询East再保账单信息列表
     *
     * @param dwsEastZbzdxxbQuery East再保账单信息Query
     * @return East再保账单信息DTO 集合
     */
    List<DwsEastZbzdxxbDTO> selectDwsEastZbzdxxbList(DwsEastZbzdxxbQuery dwsEastZbzdxxbQuery);

    /**
     * 获取监管报表应该赋值的推送状态
     * @param reportYear	报表年份
     * @return
     */
    Integer selectAnnualReportShouldPushStatus(int reportYear);
    
    /**
     * 新增East再保账单信息
     *
     * @param dwsEastZbzdxxbDTO East再保账单信息DTO
     * @return 结果
     */
    int insertDwsEastZbzdxxb(DwsEastZbzdxxbDTO dwsEastZbzdxxbDTO);
    
    /**
     * 批量新增East再保账单信息
     *
     * @param dwsEastZbzdxxbDTO East再保账单信息DTO
     * @return 结果
     */
    int insertBatchDwsEastZbzdxxb(List<DwsEastZbzdxxbDTO> dwsEastZbzdxxbList);

    /**
     * 修改East再保账单信息
     *
     * @param dwsEastZbzdxxbDTO East再保账单信息DTO
     * @return 结果
     */
    int updateDwsEastZbzdxxb(DwsEastZbzdxxbDTO dwsEastZbzdxxbDTO);
    
    /**
     * 更新再保账单信息的明细数据导入状态
     * @param dwsEastZbzdxxbDTO
     * @return
     */
    int updateZbzdxxbImportStatusByLsh(DwsEastZbzdxxbDTO dwsEastZbzdxxbDTO);
    
    /**
     * 修改East再保账单信息推送状态
     * @param ids
     * @return 结果
     */
    Result updateDwsEastZbzdxxbPushStatus(Long [] ids);
    
    /**
     * 批量删除East再保账单信息
     *
     * @param ids 需要删除的East再保账单信息主键集合
     * @return 结果
     */
    int deleteDwsEastZbzdxxbByIds(Long[] ids);

    /**
     * 删除East再保账单信息信息
     *
     * @param id East再保账单信息主键
     * @return 结果
     */
    int deleteDwsEastZbzdxxbById(Long id);
    
    /**
     * 导入再保账单信息
     * @param companyCode
     * @param companyName
     * @param manageCom
     * @param file
     * @return
     */
    Result importDwsEastZbzdxxb(String companyCode, String companyName, String manageCom, MultipartFile file);
    
    /**
     * East再保账单信息是不是存在
     * @param dwsEastZbzdxxbQuery
     * @return
     */
    int selectDwsEastZbzdxxbExists(DwsEastZbzdxxbQuery dwsEastZbzdxxbQuery);
    
    /**
     * 导出East再保账单信息
     * @param response
     * @param dwsEastZbzdxxbQuery
     */
    void exportDwsEastZbzdxxb(HttpServletResponse response, DwsEastZbzdxxbQuery dwsEastZbzdxxbQuery);
}
