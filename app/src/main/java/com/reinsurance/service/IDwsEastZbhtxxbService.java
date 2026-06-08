package com.reinsurance.service;

import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.multipart.MultipartFile;

import com.reinsurance.query.DwsEastZbhtxxbQuery;
import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsEastZbhtxxbDTO;

/**
 * East再保合同信息Service接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface IDwsEastZbhtxxbService {
    /**
     * 查询East再保合同信息
     *
     * @param id East再保合同信息主键
     * @return East再保合同信息DTO
     */
    public DwsEastZbhtxxbDTO selectDwsEastZbhtxxbById(Long id);

    /**
     * 查询East再保合同信息列表
     *
     * @param dwsEastZbhtxxbQuery East再保合同信息Query
     * @return East再保合同信息DTO 集合
     */
    List<DwsEastZbhtxxbDTO> selectDwsEastZbhtxxbList(DwsEastZbhtxxbQuery dwsEastZbhtxxbQuery);
    
    /**
     * 获取监管报表应该赋值的推送状态
     * @param reportYear	报表年份
     * @return
     */
    Integer selectAnnualReportShouldPushStatus(int reportYear);
    
    /**
     * 新增East再保合同信息
     *
     * @param dwsEastZbhtxxbDTO East再保合同信息DTO
     * @return 结果
     */
    int insertDwsEastZbhtxxb(DwsEastZbhtxxbDTO dwsEastZbhtxxbDTO);
    
    /**
     * 批量新增East再保合同信息
     *
     * @param dwsEastZbhtxxbList East再保合同信息DTO
     * @return 结果
     */
    int insertBatchDwsEastZbhtxxb(List<DwsEastZbhtxxbDTO> dwsEastZbhtxxbList);

    /**
     * 修改East再保合同信息
     *
     * @param dwsEastZbhtxxbDTO East再保合同信息DTO
     * @return 结果
     */
    int updateDwsEastZbhtxxb(DwsEastZbhtxxbDTO dwsEastZbhtxxbDTO);

    /**
     * 修改East再保合同信息推送状态
     * @param ids
     * @return 结果
     */
    Result updateDwsEastZbhtxxbPushStatus(Long [] ids);
    
    /**
     * 批量删除East再保合同信息
     *
     * @param ids 需要删除的East再保合同信息主键集合
     * @return 结果
     */
    int deleteDwsEastZbhtxxbByIds(Long[] ids);

    /**
     * 删除East再保合同信息
     *
     * @param id East再保合同信息主键
     * @return 结果
     */
    int deleteDwsEastZbhtxxbById(Long id);
    
    /**
     * 导入再保合同信息
     * @param companyCode
     * @param companyName
     * @param manageCom
     * @param file
     * @return
     */
    Result importDwsEastZbhtxxb(String companyCode, String companyName, String manageCom, MultipartFile file);
    
    /**
     * East再保合同信息是不是存在
     * @param dwsEastZbhtxxbQuery
     * @return
     */
    int selectDwsEastZbhtxxbExists(DwsEastZbhtxxbQuery dwsEastZbhtxxbQuery);
    
    /**
     * 导出East再保合同信息
     * @param response
     * @param dwsEastZbhtxxbQuery
     */
    void exportDwsEastZbhtxxb(HttpServletResponse response, DwsEastZbhtxxbQuery dwsEastZbhtxxbQuery);
}
