package com.youlai.boot.study.model.form;

import java.io.Serial;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

/**
 * 用户签到记录表单对象
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Getter
@Setter
@Schema(description = "用户签到记录表单对象")
public class UserSignInsForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "签到ID")
    private Long id;

    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @Schema(description = "签到日期")
    @NotNull(message = "签到日期不能为空")
    private LocalDate signDate;

    @Schema(description = "连续签到天数")
    @NotNull(message = "连续签到天数不能为空")
    private Integer continuousDays;

    @Schema(description = "获得的积分奖励")
    @NotNull(message = "获得的积分奖励不能为空")
    private Integer pointsReward;

    @Schema(description = "签到时间")
    @NotNull(message = "签到时间不能为空")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
