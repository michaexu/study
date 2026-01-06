package com.youlai.boot.study.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户购买历史记录VO
 *
 * @author youlaitech
 * @since 2026-01-01
 */
@Schema(description = "用户购买历史记录")
@Data
public class UserPurchaseHistoryVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "购买类型：resource-资源，banner-横幅")
    private String purchaseType;

    @Schema(description = "关联ID（资源ID或横幅ID）")
    private Long relatedId;

    @Schema(description = "扣除的积分")
    private Integer pointsDeducted;

    @Schema(description = "百度网盘分享链接")
    private String baiduShareUrl;

    @Schema(description = "百度网盘提取码")
    private String baiduExtractCode;

    @Schema(description = "资源/横幅标题")
    private String title;

    @Schema(description = "购买时间")
    private LocalDateTime createTime;
}

