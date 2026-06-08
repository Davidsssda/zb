package com.reinsurance.service;

import com.reinsurance.dto.SysFileDTO;
import com.reinsurance.query.SysFileQuery;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IFileService {

    /**
     * 上传文件
     * @param file 文件
     * @param platform 存储平台
     * @param path 文件存储目录 com.reinsurance.enums.BasicDataEnums.FileStoragePath
     * @param businessCode 业务编码
     * @param fileType 文件类型
     * @return 文件信息
     */
    SysFileDTO upload(MultipartFile file, String platform, String path, String businessCode, String fileType);

    /**
     * 查询文件列表
     * @param sysFileQuery 查询条件
     * @return 文件列表
     */
    List<SysFileDTO> list(SysFileQuery sysFileQuery);

    /**
     * 删除文件
     * @param fileId 文件ID
     */
    void delete(Long fileId);

    /**
     * 文件下载
     * @param fileId 文件ID
     * @param response 响应
     */
    void download(Long fileId, HttpServletResponse response);

    /**
     * 文件下载
     * @param path 文件存储路径
     * @param response 响应
     */
    void download(String path, HttpServletResponse response);

    /**
     * 获取存储路径 - 固定部分
     * @return 路径
     */
    String getStoragePath();

}
