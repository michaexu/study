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
 * 愿望表单对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Getter
@Setter
@Schema(description = "愿望表单对象")
public class WishesForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "愿望ID")
    private Long id;

    @Schema(description = "发布用户ID")
    @NotNull(message = "发布用户ID不能为空")
    private Long userId;

    @Schema(description = "愿望标题")
    @NotBlank(message = "愿望标题不能为空")
    @Size(max=256, message="愿望标题长度不能超过256个字符")
    private String title;

    @Schema(description = "愿望描述")
    @Size(max=65535, message="愿望描述长度不能超过65535个字符")
    private String description;

    @Schema(description = "年级")
    @NotBlank(message = "年级不能为空")
    @Size(max=32, message="年级长度不能超过32个字符")
    private String grade;

    @Schema(description = "科目")
    @NotBlank(message = "科目不能为空")
    @Size(max=32, message="科目长度不能超过32个字符")
    private String subject;

    @Schema(description = "点赞数")
    private Integer likes;

    @Schema(description = "目标点赞数")
    private Integer targetLikes;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "状态：active-进行中，met-已达成，closed-已关闭")
    @Size(max=32, message="状态：active-进行中，met-已达成，closed-已关闭长度不能超过32个字符")
    private String status;

    @Schema(description = "创建时间（系统自动设置，无需传递）")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间（系统自动设置，无需传递）")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;


}
