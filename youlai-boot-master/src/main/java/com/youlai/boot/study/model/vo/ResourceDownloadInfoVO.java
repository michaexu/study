package com.youlai.boot.study.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 资源下载信息VO
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Schema(description = "资源下载信息")
@Data
public class ResourceDownloadInfoVO {

    @Schema(description = "资源ID")
    private Long resourceId;

    @Schema(description = "资源标题")
    private String title;

    @Schema(description = "文件下载链接")
    private String fileUrl;

    @Schema(description = "扣除的积分")
    private Integer pointsDeducted;

    @Schema(description = "剩余积分")
    private Integer remainingPoints;
}

