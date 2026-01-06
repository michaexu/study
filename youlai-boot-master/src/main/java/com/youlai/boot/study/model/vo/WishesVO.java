package com.youlai.boot.study.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 愿望视图对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Getter
@Setter
@Schema( description = "愿望视图对象")
public class WishesVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "愿望ID")
    private Long id;
    @Schema(description = "发布用户ID")
    private Long userId;
    @Schema(description = "愿望标题")
    private String title;
    @Schema(description = "愿望描述")
    private String description;
    @Schema(description = "年级")
    private String grade;
    @Schema(description = "科目")
    private String subject;
    @Schema(description = "点赞数")
    private Integer likes;
    @Schema(description = "目标点赞数")
    private Integer targetLikes;
    @Schema(description = "评论数")
    private Integer commentCount;
    @Schema(description = "状态：active-进行中，met-已达成，closed-已关闭")
    private String status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
