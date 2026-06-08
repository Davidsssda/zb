package com.reinsurance.mapper;

import java.util.List;

import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.enums.DataSourceType;
import com.reinsurance.domain.DwsRegulatoryReportEntity;
import com.reinsurance.query.DwsRegulatoryReportQuery;

/**
 * 监管报表信息Mapper接口
 *
 * @author admin
 * @date 2025-03-05
 */
public interface DwsRegulatoryReportMapper {
	
    /**
     * 查询监管报表信息
     *
     * @param id 监管报表信息主键
     * @return 监管报表信息
     */
    DwsRegulatoryReportEntity selectDwsRegulatoryReportById(Long id);

    /**
     * 查询监管报表信息列表
     *
     * @param dwsRegulatoryReportQuery 监管报表信息
     * @return 监管报表信息集合
     */
    List<DwsRegulatoryReportEntity> selectDwsRegulatoryReportList(DwsRegulatoryReportQuery dwsRegulatoryReportQuery);

    /**
     * 查询监管报表信息列表
     *
     * @param dwsRegulatoryReportQuery 监管报表信息
     * @return 监管报表信息集合
     */
    DwsRegulatoryReportEntity selectDwsRegulatoryReport(DwsRegulatoryReportQuery dwsRegulatoryReportQuery);
    
    /**
     * 新增监管报表信息
     *
     * @param dwsRegulatoryReportEntity 监管报表信息
     * @return 结果
     */
    int insertDwsRegulatoryReport(DwsRegulatoryReportEntity dwsRegulatoryReportEntity);

    /**
     * 修改监管报表信息
     *
     * @param dwsRegulatoryReportEntity 监管报表信息
     * @return 结果
     */
    @DataSource(DataSourceType.SLAVE)
    int updateDwsRegulatoryReport(DwsRegulatoryReportEntity dwsRegulatoryReportEntity);

    /**
     * 删除监管报表信息
     *
     * @param id 监管报表信息主键
     * @return 结果
     */
    int deleteDwsRegulatoryReportById(Long id);

    /**
     * 批量删除监管报表信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteDwsRegulatoryReportByIds(Long[] ids);
}
