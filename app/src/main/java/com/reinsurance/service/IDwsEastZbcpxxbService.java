package com.reinsurance.service;

import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.springframework.web.multipart.MultipartFile;

import com.reinsurance.query.DwsEastZbcpxxbQuery;
import com.jd.lightning.common.core.domain.Result;
import com.reinsurance.dto.DwsEastZbcpxxbDTO;

/**
 * East再保产品信息Service接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface IDwsEastZbcpxxbService {
    /**
     * 查询East再保产品信息
     *
     * @param id East再保产品信息主键
     * @return East再保产品信息DTO
     */
    public DwsEastZbcpxxbDTO selectDwsEastZbcpxxbById(Long id);

    /**
     * 查询East再保产品信息列表
     *
     * @param dwsEastZbcpxxbQuery East再保产品信息Query
     * @return East再保产品信息DTO 集合
     */
    List<DwsEastZbcpxxbDTO> selectDwsEastZbcpxxbList(DwsEastZbcpxxbQuery dwsEastZbcpxxbQuery);

    /**
     * 获取监管报表应该赋值的推送状态
     * @param reportYear	报表年份
     * @return
     */
    Integer selectAnnualReportShouldPushStatus(int reportYear);
    
    /**
     * 新增East再保产品信息
     *
     * @param dwsEastZbcpxxbDTO East再保产品信息DTO
     * @return 结果
     */
    int insertDwsEastZbcpxxb(DwsEastZbcpxxbDTO dwsEastZbcpxxbDTO);
    

    /**
     * 指量新增East再保产品信息
     *
     * @param dwsEastZbcpxxbList East再保产品信息DTO
     * @return 结果
     */
    int insertBatchDwsEastZbcpxxb(List<DwsEastZbcpxxbDTO> dwsEastZbcpxxbList);

    /**
     * 修改East再保产品信息
     *
     * @param dwsEastZbcpxxbDTO East再保产品信息DTO
     * @return 结果
     */
    int updateDwsEastZbcpxxb(DwsEastZbcpxxbDTO dwsEastZbcpxxbDTO);

    /**
     * 修改East再保产品信息推送状态
     * @param ids
     * @return 结果
     */
    Result updateDwsEastZbcpxxbPushStatus(Long [] ids);
    
    /**
     * 批量删除East再保产品信息
     *
     * @param ids 需要删除的East再保产品信息主键集合
     * @return 结果
     */
    int deleteDwsEastZbcpxxbByIds(Long[] ids);

    /**
     * 删除East再保产品信息
     *
     * @param id East再保产品信息主键
     * @return 结果
     */
    int deleteDwsEastZbcpxxbById(Long id);
    
    /**
     * 导入再保产品信息
     * @param companyCode
     * @param companyName
     * @param manageCom
     * @param file
     * @return
     */
    Result importDwsEastZbcpxxb(String companyCode, String companyName, String manageCom, MultipartFile file);
    
    /**
     * East再保产品信息是不是存在
     * @param dwsEastZbcpxxbQuery
     * @return
     */
    int selectDwsEastZbcpxxbExists(DwsEastZbcpxxbQuery dwsEastZbcpxxbQuery);
    
    /**
     * 导出East再保产品信息
     * @param response
     * @param dwsEastZbcpxxbQuery
     */
    void exportDwsEastZbcpxxb(HttpServletResponse response, DwsEastZbcpxxbQuery dwsEastZbcpxxbQuery);
}
