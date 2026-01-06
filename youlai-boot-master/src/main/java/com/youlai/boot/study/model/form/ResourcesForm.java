package com.youlai.boot.study.model.form;

import java.io.Serial;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

/**
 * 资源表单对象
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Getter
@Setter
@Schema(description = "资源表单对象")
public class ResourcesForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "资源ID（创建时可为空，更新时必填）")
    private Long id;

    @Schema(description = "上传用户ID")
    @NotNull(message = "上传用户ID不能为空")
    private Long userId;

    @Schema(description = "资源标题")
    @NotBlank(message = "资源标题不能为空")
    @Size(max=256, message="资源标题长度不能超过256个字符")
    private String title;

    @Schema(description = "资源描述")
    @Size(max=65535, message="资源描述长度不能超过65535个字符")
    private String description;

    @Schema(description = "适用年级")
    @NotBlank(message = "适用年级不能为空")
    @Size(max=32, message="适用年级长度不能超过32个字符")
    private String grade;

    @Schema(description = "科目")
    @NotBlank(message = "科目不能为空")
    @Size(max=32, message="科目长度不能超过32个字符")
    private String subject;

    @Schema(description = "教材版本（人教版、北师大版等）")
    @NotBlank(message = "教材版本（人教版、北师大版等）不能为空")
    @Size(max=32, message="教材版本（人教版、北师大版等）长度不能超过32个字符")
    private String version;

    @Schema(description = "资源类型（试卷、课件、电子书、手抄报、笔记）")
    @NotBlank(message = "资源类型（试卷、课件、电子书、手抄报、笔记）不能为空")
    @Size(max=32, message="资源类型（试卷、课件、电子书、手抄报、笔记）长度不能超过32个字符")
    private String type;

    @Schema(description = "文件下载地址（直接下载方式）")
    @Size(max=512, message="文件下载地址（直接下载方式）长度不能超过512个字符")
    private String fileUrl;

    @Schema(description = "存储类型：1-直接下载，2-百度网盘")
    @NotNull(message = "存储类型：1-直接下载，2-百度网盘不能为空")
    private Integer storageType;

    @Schema(description = "百度网盘分享链接")
    @Size(max=512, message="百度网盘分享链接长度不能超过512个字符")
    private String baiduShareUrl;

    @Schema(description = "百度网盘提取码")
    @Size(max=32, message="百度网盘提取码长度不能超过32个字符")
    private String baiduExtractCode;

    @Schema(description = "预览图地址")
    @Size(max=512, message="预览图地址长度不能超过512个字符")
    private String previewUrl;

    @Schema(description = "原始文件名")
    @Size(max=256, message="原始文件名长度不能超过256个字符")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型（pdf、doc、ppt等）")
    @Size(max=32, message="文件类型（pdf、doc、ppt等）长度不能超过32个字符")
    private String fileType;

    @Schema(description = "所需积分（0表示免费）")
    @NotNull(message = "所需积分（0表示免费）不能为空")
    private Integer pointsRequired;

    @Schema(description = "下载次数")
    @NotNull(message = "下载次数不能为空")
    private Integer downloadCount;

    @Schema(description = "点赞数")
    @NotNull(message = "点赞数不能为空")
    private Integer likeCount;

    @Schema(description = "收藏数")
    @NotNull(message = "收藏数不能为空")
    private Integer favoriteCount;

    @Schema(description = "状态：0-下架，1-上架，2-审核中")
    @NotNull(message = "状态：0-下架，1-上架，2-审核中不能为空")
    private Integer status;

    @Schema(description = "是否推荐：0-否，1-是")
    @NotNull(message = "是否推荐：0-否，1-是不能为空")
    private Integer isFeatured;

    @Schema(description = "创建时间（系统自动设置，无需传递）")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间（系统自动设置，无需传递）")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;


}
