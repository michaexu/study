package com.youlai.boot.study.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 愿望点赞视图对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Getter
@Setter
@Schema( description = "愿望点赞视图对象")
public class WishLikesVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "点赞ID")
    private Long id;
    @Schema(description = "愿望ID")
    private Long wishId;
    @Schema(description = "点赞用户ID")
    private Long userId;
    @Schema(description = "点赞时间")
    private LocalDateTime createTime;
}
