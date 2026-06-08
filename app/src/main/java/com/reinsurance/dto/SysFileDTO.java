package com.reinsurance.dto;

import com.jd.lightning.common.annotation.Excel;
import com.jd.lightning.common.core.domain.BaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysFileDTO
 *
 * @author admin
 * @date 2024-06-12
 */
@Data
@EqualsAndHashCode(callSuper=true)
public class SysFileDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long fileId;

    /** 文件名 */
    @Excel(name = "文件名")
    private String filename;

    /** 原始文件名 */
    @Excel(name = "原始文件名")
    private String originalFilename;

    /** 文件大小，单位字节 */
    @Excel(name = "文件大小，单位字节")
    private Long size;

    /** 文件扩展名 */
    @Excel(name = "文件扩展名")
    private String ext;

    /** 文件访问地址 */
    @Excel(name = "文件访问地址")
    private String url;

    /** 存储路径 */
    @Excel(name = "存储路径")
    private String path;

    /** 存储平台 */
    @Excel(name = "存储平台")
    private String platform;

    /** 业务编码 */
    @Excel(name = "业务编码")
    private String businessCode;

    /** 文件类型，例如用户头像，评价图片 */
    @Excel(name = "文件类型，例如用户头像，评价图片")
    private String fileType;

    /** 附加属性 */
    @Excel(name = "附加属性")
    private String attr;

    /** 状态（0正常 1暂停） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=暂停")
    private String status;

}
