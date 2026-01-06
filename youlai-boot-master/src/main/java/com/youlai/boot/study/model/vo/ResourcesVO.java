package com.youlai.boot.study.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源视图对象
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Getter
@Setter
@Schema( description = "资源视图对象")
public class ResourcesVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "资源ID")
    private Long id;
    @Schema(description = "上传用户ID")
    private Long userId;
    @Schema(description = "资源标题")
    private String title;
    @Schema(description = "资源描述")
    private String description;
    @Schema(description = "适用年级")
    private String grade;
    @Schema(description = "科目")
    private String subject;
    @Schema(description = "教材版本（人教版、北师大版等）")
    private String version;
    @Schema(description = "资源类型（试卷、课件、电子书、手抄报、笔记）")
    private String type;
    @Schema(description = "文件下载地址（直接下载方式）")
    private String fileUrl;
    @Schema(description = "存储类型：1-直接下载，2-百度网盘")
    private Integer storageType;
    @Schema(description = "百度网盘分享链接")
    private String baiduShareUrl;
    @Schema(description = "百度网盘提取码")
    private String baiduExtractCode;
    @Schema(description = "预览图地址")
    private String previewUrl;
    @Schema(description = "原始文件名")
    private String fileName;
    @Schema(description = "文件大小（字节）")
    private Long fileSize;
    @Schema(description = "文件类型（pdf、doc、ppt等）")
    private String fileType;
    @Schema(description = "所需积分（0表示免费）")
    private Integer pointsRequired;
    @Schema(description = "下载次数")
    private Integer downloadCount;
    @Schema(description = "点赞数")
    private Integer likeCount;
    @Schema(description = "收藏数")
    private Integer favoriteCount;
    @Schema(description = "状态：0-下架，1-上架，2-审核中")
    private Integer status;
    @Schema(description = "是否推荐：0-否，1-是")
    private Integer isFeatured;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
