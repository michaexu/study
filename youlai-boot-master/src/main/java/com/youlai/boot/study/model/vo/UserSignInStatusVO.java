package com.youlai.boot.study.model.vo;

import java.io.Serial;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户签到状态视图对象
 *
 * @author youlaitech
 * @since 2025-12-27
 */
@Getter
@Setter
@Schema(description = "用户签到状态视图对象")
public class UserSignInStatusVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "今日是否已签到")
    private Boolean signedToday;

    @Schema(description = "连续签到天数")
    private Integer continuousDays;

    @Schema(description = "下次签到可获得积分")
    private Integer nextRewardPoints;
}

