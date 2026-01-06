package com.youlai.boot.study.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 重点资源横幅推荐VO
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Schema(description = "重点资源横幅推荐")
@Data
public class FeaturedBannerVO {

    @Schema(description = "横幅ID")
    private Long id;

    @Schema(description = "学段（小学、初中、高中）")
    private String educationLevel;

    @Schema(description = "横幅标题")
    private String title;

    @Schema(description = "横幅副标题")
    private String subtitle;

    @Schema(description = "徽章文字")
    private String badgeText;

    @Schema(description = "按钮文字")
    private String buttonText;

    @Schema(description = "需要扣除的积分（默认100）")
    private Integer pointsRequired;

    @Schema(description = "百度网盘分享链接")
    private String baiduShareUrl;

    @Schema(description = "百度网盘提取码")
    private String baiduExtractCode;

    @Schema(description = "关联的资源ID列表（已废弃，保留用于兼容）")
    private List<Long> resourceIds;

    @Schema(description = "跳转类型：1-跳转到资源列表（筛选），2-跳转到指定资源详情，3-自定义链接")
    private Integer redirectType;

    @Schema(description = "跳转链接")
    private String redirectUrl;

    @Schema(description = "目标资源ID")
    private Long targetResourceId;

    @Schema(description = "筛选参数（JSON格式）")
    private Object filterParams;

    @Schema(description = "横幅背景图")
    private String imageUrl;

    @Schema(description = "关联的资源列表（可选）")
    private List<ResourcesVO> resources;
}

