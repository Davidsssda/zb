package com.reinsurance.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.page.TableDataInfo;
import com.jd.lightning.common.exception.ServiceException;
import com.reinsurance.dto.SysFileDTO;
import com.reinsurance.enums.BasicDataEnums;
import com.reinsurance.query.SysFileQuery;
import com.reinsurance.service.IFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/file")
public class FileController extends BaseController {

    @Autowired
    private IFileService fileService;

    /**
     * 上传文件
     * @param file 文件
     * @param fileType 文件类型
     * @param businessCode 关联业务编码
     * @return 上传后的文件信息
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file, String fileType, String businessCode) {
        String p = BasicDataEnums.FileStoragePath.getPath(fileType);
        if (StrUtil.isBlank(p)) {
            throw new ServiceException("未获取到该文件类型的存储路径");
        }
        String platform = BasicDataEnums.FileType.getPlatform(fileType);
        if (StrUtil.isBlank(platform)) {
            throw new ServiceException("未获取到该文件类型的存储平台");
        }
        String path = p + DateUtil.format(new Date(), DatePattern.NORM_DATE_PATTERN) + "/";
        SysFileDTO sysFileDTO = fileService.upload(file, platform, path, businessCode, fileType);
        return Result.success(sysFileDTO);
    }

    @DeleteMapping("delete/{fileId}")
    public Result delete(@PathVariable Long fileId) {
        fileService.delete(fileId);
        return Result.success();
    }

    /**
     * 文件下载
     * @param fileId 文件ID
     * @param response 响应
     */
    @PostMapping("/download/{fileId}")
    public void download(@PathVariable Long fileId, HttpServletResponse response) {
        fileService.download(fileId, response);
    }

    /**
     * 文件下载
     * @param path 文件路径
     * @param response 响应
     */
    @PostMapping("/downloadByPath")
    public void downloadByPath(@RequestBody String path, HttpServletResponse response) {
        fileService.download(path, response);
    }

    /**
     * 查询文件列表
     * @param sysFileQuery 条件
     * @return 文件列表
     */
    @GetMapping("/list")
    public TableDataInfo list(SysFileQuery sysFileQuery) {
        startPage();
        List<SysFileDTO> resultList = fileService.list(sysFileQuery);
        return getDataTable(resultList);
    }

}
