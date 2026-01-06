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
 * 愿望点赞表单对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Getter
@Setter
@Schema(description = "愿望点赞表单对象")
public class WishLikesForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "点赞ID")
    private Long id;

    @Schema(description = "愿望ID")
    @NotNull(message = "愿望ID不能为空")
    private Long wishId;

    @Schema(description = "点赞用户ID")
    @NotNull(message = "点赞用户ID不能为空")
    private Long userId;

    @Schema(description = "点赞时间（系统自动设置，无需传递）")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
