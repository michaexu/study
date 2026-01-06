package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 资源实体对象
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Getter
@Setter
@TableName("resources")
public class Resources extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 上传用户ID
     */
    private Long userId;
    /**
     * 资源标题
     */
    private String title;
    /**
     * 资源描述
     */
    private String description;
    /**
     * 适用年级
     */
    private String grade;
    /**
     * 科目
     */
    private String subject;
    /**
     * 教材版本（人教版、北师大版等）
     */
    private String version;
    /**
     * 资源类型（试卷、课件、电子书、手抄报、笔记）
     */
    private String type;
    /**
     * 文件下载地址（直接下载方式）
     */
    private String fileUrl;
    /**
     * 存储类型：1-直接下载，2-百度网盘
     */
    private Integer storageType;
    /**
     * 百度网盘分享链接
     */
    private String baiduShareUrl;
    /**
     * 百度网盘提取码
     */
    private String baiduExtractCode;
    /**
     * 预览图地址
     */
    private String previewUrl;
    /**
     * 原始文件名
     */
    private String fileName;
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    /**
     * 文件类型（pdf、doc、ppt等）
     */
    private String fileType;
    /**
     * 所需积分（0表示免费）
     */
    private Integer pointsRequired;
    /**
     * 下载次数
     */
    private Integer downloadCount;
    /**
     * 点赞数
     */
    private Integer likeCount;
    /**
     * 收藏数
     */
    private Integer favoriteCount;
    /**
     * 状态：0-下架，1-上架，2-审核中
     */
    private Integer status;
    /**
     * 是否推荐：0-否，1-是
     */
    private Integer isFeatured;
    // 创建时间和更新时间继承自 BaseEntity (createTime, updateTime)
}
