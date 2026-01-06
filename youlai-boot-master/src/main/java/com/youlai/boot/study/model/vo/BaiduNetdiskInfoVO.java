package com.youlai.boot.study.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 百度网盘信息VO
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Schema(description = "百度网盘信息")
@Data
public class BaiduNetdiskInfoVO {

    @Schema(description = "资源ID")
    private Long resourceId;

    @Schema(description = "资源标题")
    private String title;

    @Schema(description = "百度网盘分享链接")
    private String baiduShareUrl;

    @Schema(description = "百度网盘提取码")
    private String baiduExtractCode;

    @Schema(description = "扣除的积分")
    private Integer pointsDeducted;

    @Schema(description = "剩余积分")
    private Integer remainingPoints;
}

