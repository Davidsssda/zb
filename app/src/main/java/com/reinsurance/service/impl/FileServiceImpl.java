package com.reinsurance.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;

import com.reinsurance.utils.ReFileUtils;
import com.reinsurance.utils.ReinsuObjectUtil;
import com.jd.lightning.common.annotation.DataSource;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import com.jd.lightning.common.enums.DataSourceType;
import com.jd.lightning.common.exception.ServiceException;
import com.jd.lightning.common.utils.DateUtils;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.system.mapper.SysDictDataMapper;
import com.reinsurance.domain.SysFileEntity;
import com.reinsurance.dto.SysFileDTO;
import com.reinsurance.mapper.SysFileMapper;
import com.reinsurance.query.SysFileQuery;
import com.reinsurance.service.IFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@DataSource(DataSourceType.MASTER)
public class FileServiceImpl implements IFileService {

    @Value("${spring.profiles.active}")
    private String active;

    @Autowired
    private SysDictDataMapper dictDataMapper;

    @Autowired
    private SysFileMapper fileMapper;

    /**
     * 上传文件
     * @param file 文件
     * @param platform 存储平台
     * @param path 文件存储目录 com.reinsurance.enums.BasicDataEnums.FileStoragePath
     * @param businessCode 业务编码
     * @param fileType 文件类型
     * @return 文件信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFileDTO upload(MultipartFile file, String platform, String path, String businessCode, String fileType) {
        //原文件名
        String oldFileName = file.getOriginalFilename();
        //文件后缀
        String fileSuffix = FileNameUtil.extName(file.getOriginalFilename());
        //新文件名
        String newFileName = IdUtil.objectId() + "." + fileSuffix;
        String p = path + newFileName;
        //新增文件记录
        SysFileEntity sysFileEntity = new SysFileEntity();
        sysFileEntity.setFilename(newFileName);
        sysFileEntity.setOriginalFilename(oldFileName);
        sysFileEntity.setSize(file.getSize());
        sysFileEntity.setExt(fileSuffix);
        sysFileEntity.setPath(p);
        sysFileEntity.setUrl("files/" + p);
        sysFileEntity.setPlatform(platform);
        sysFileEntity.setBusinessCode(businessCode);
        sysFileEntity.setFileType(fileType);
        sysFileEntity.setCreateBy(SecurityUtils.getUsername());
        sysFileEntity.setCreateTime(DateUtils.getNowDate());
        sysFileEntity.setUpdateBy(SecurityUtils.getUsername());
        sysFileEntity.setUpdateTime(DateUtils.getNowDate());
        fileMapper.insertSysFile(sysFileEntity);
        try {
            //写入文件
            FileUtil.writeFromStream(file.getInputStream(), getStoragePath() + p);
        } catch (Exception e) {
            log.error("上传文件失败：", e);
        }
        return BeanUtil.copyProperties(sysFileEntity, SysFileDTO.class);
    }

    /**
     * 查询文件列表
     * @param sysFileQuery 查询条件
     * @return 文件列表
     */
    @Override
    public List<SysFileDTO> list(SysFileQuery sysFileQuery) {
        List<SysFileEntity> sysFileEntities = fileMapper.selectSysFileList(sysFileQuery);
        return ReinsuObjectUtil.convertList(sysFileEntities, SysFileDTO.class);
    }

    /**
     * 删除文件
     * @param fileId 文件ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long fileId) {
        SysFileEntity sysFileEntity = fileMapper.selectSysFileByFileId(fileId);
        if (ObjectUtil.isNull(sysFileEntity)) {
            throw new ServiceException("未找到要删除的文件");
        }
        //删除文件记录
        fileMapper.deleteSysFileByFileId(fileId);
        //删除文件
        boolean del = FileUtil.del(getStoragePath() + sysFileEntity.getPath());
        if (!del) {
            throw new ServiceException("文件删除失败，请稍后重试");
        }
    }

    /**
     * 文件下载
     * @param fileId 文件ID
     * @param response 响应
     */
    @Override
    public void download(Long fileId, HttpServletResponse response) {
        try {
        	SysFileEntity sysFile = fileMapper.selectSysFileByFileId(fileId);
            if (ObjectUtil.isNull(sysFile)) {
                throw new ServiceException("未找到要下载的文件");
            }
            response.setContentType("application/octet-stream");
            ReFileUtils.setAttachmentResponseHeader(response, sysFile.getOriginalFilename());
            ReFileUtils.writeBytes(sysFile.getPath(), response.getOutputStream(), ReFileUtils.DEFAULT_BUFFER_SIZE);
        } catch (IOException e) {
            log.error("下载文件失败, fileId:{}", fileId, e);
            throw new ServiceException("下载文件失败，请联系管理员");
        }
    }

    /**
     * 文件下载
     * @param path 文件存储路径
     * @param response 响应
     */
    @Override
    public void download(String path, HttpServletResponse response) {
        try {
            String filename = StrUtil.subAfter(path, "/", true);
            if (StrUtil.isBlank(filename)) {
                throw new ServiceException("文件路径中未包含文件名，请检查");
            }
            response.setContentType("application/octet-stream");
            ReFileUtils.setAttachmentResponseHeader(response, filename);
            ReFileUtils.writeBytes(path, response.getOutputStream(), ReFileUtils.DEFAULT_BUFFER_SIZE);
        } catch (IOException e) {
            log.error("下载文件失败, path:{}", path, e);
            throw new ServiceException("下载文件失败，请联系管理员");
        }
    }

    /**
     * 获取文件存储路径
     * @return 路径
     */
    @Override
    public String getStoragePath() {
        SysDictData var1 = new SysDictData();
        var1.setDictType("file_storage_path");
        var1.setDictLabel(active);
        List<SysDictData> sysDictData = dictDataMapper.selectDictDataList(var1);
        if (sysDictData.size() != 1) {
            throw new ServiceException("上传文件失败，未找到文件存储路径");
        }
        String rootPath = StringUtils.trimToEmpty(sysDictData.get(0).getDictValue());
        if(!rootPath.endsWith("/")) {
        	rootPath += "/";
        }
        return rootPath;

    }

}
