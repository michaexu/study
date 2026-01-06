package com.youlai.boot.study.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户签到记录视图对象
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Getter
@Setter
@Schema( description = "用户签到记录视图对象")
public class UserSignInsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "签到ID")
    private Long id;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "签到日期")
    private LocalDate signDate;
    @Schema(description = "连续签到天数")
    private Integer continuousDays;
    @Schema(description = "获得的积分奖励")
    private Integer pointsReward;
    @Schema(description = "签到时间")
    private LocalDateTime createTime;
}
