package com.reinsurance.service;

import com.reinsurance.dto.ReportDataDTO;
import com.reinsurance.query.BusinessReportQuery;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IBusinessReportService {

    /**
     * 报表统计导出
     * @param query
     */
    void reportStatistics(BusinessReportQuery query);

    /**
     * 报表统计导入
     * @param reportDataDTO
     * @param file
     */
    void importReportStatistics(ReportDataDTO reportDataDTO, MultipartFile file);

    /**
     * 查询业务报表记录
     * @param query
     * @return
     */
    List<ReportDataDTO> reportList(BusinessReportQuery query);

    /**
     * 删除
     * @param id
     */
    void reportDelete(Long id);

}
