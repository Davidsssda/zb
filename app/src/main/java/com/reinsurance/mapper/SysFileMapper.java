package com.reinsurance.mapper;

import com.reinsurance.domain.SysFileEntity;
import com.reinsurance.query.SysFileQuery;
import java.util.List;

/**
 * 文件存储Mapper接口
 *
 * @author admin
 * @date 2024-06-12
 */
public interface SysFileMapper {

    /**
     * 查询文件存储
     *
     * @param fileId 文件存储主键
     * @return 文件存储
     */
     SysFileEntity selectSysFileByFileId(Long fileId);

    /**
     * 查询文件存储列表
     *
     * @param sysFileQuery 文件存储
     * @return 文件存储集合
     */
    List<SysFileEntity> selectSysFileList(SysFileQuery sysFileQuery);

    /**
     * 新增文件存储
     *
     * @param sysFileEntity 文件存储
     * @return 结果
     */
    int insertSysFile(SysFileEntity sysFileEntity);

    /**
     * 修改文件存储
     *
     * @param sysFileEntity 文件存储
     * @return 结果
     */
    int updateSysFile(SysFileEntity sysFileEntity);

    /**
     * 删除文件存储
     *
     * @param fileId 文件存储主键
     * @return 结果
     */
    int deleteSysFileByFileId(Long fileId);

    /**
     * 批量删除文件存储
     *
     * @param fileIds 需要删除的数据主键集合
     * @return 结果
     */
    int deleteSysFileByFileIds(Long[] fileIds);
}
