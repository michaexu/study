package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 重点资源横幅推荐实体对象
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Getter
@Setter
@TableName("featured_banner")
public class FeaturedBanner extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学段（小学、初中、高中）
     */
    private String educationLevel;

    /**
     * 横幅标题（如：期中宝典大公开）
     */
    private String title;

    /**
     * 横幅副标题（如：全场精品试卷 0 积分领取!）
     */
    private String subtitle;

    /**
     * 徽章文字（如：🚀 冲刺考季）
     */
    private String badgeText;

    /**
     * 按钮文字
     */
    private String buttonText;

    /**
     * 需要扣除的积分（默认100）
     */
    private Integer pointsRequired;

    /**
     * 百度网盘分享链接
     */
    private String baiduShareUrl;

    /**
     * 百度网盘提取码
     */
    private String baiduExtractCode;

    /**
     * 关联的资源ID列表，多个用逗号分隔（已废弃，保留用于兼容）
     */
    private String resourceIds;

    /**
     * 跳转类型：1-跳转到资源列表（筛选），2-跳转到指定资源详情，3-自定义链接
     */
    private Integer redirectType;

    /**
     * 跳转链接（redirectType=3时使用）
     */
    private String redirectUrl;

    /**
     * 目标资源ID（redirectType=2时使用）
     */
    private Long targetResourceId;

    /**
     * 筛选参数（redirectType=1时使用，JSON格式）
     */
    private String filterParams;

    /**
     * 横幅背景图（可选）
     */
    private String imageUrl;

    /**
     * 排序（数字越大越靠前）
     */
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 开始时间（可选，用于定时显示）
     */
    private java.time.LocalDateTime startTime;

    /**
     * 结束时间（可选，用于定时显示）
     */
    private java.time.LocalDateTime endTime;
}

