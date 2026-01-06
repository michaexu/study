package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 用户签到记录实体对象
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Getter
@Setter
@TableName("user_sign_ins")
public class UserSignIns extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 签到日期
     */
    @com.baomidou.mybatisplus.annotation.TableField("sign_date")
    private LocalDate signDate;
    /**
     * 连续签到天数
     */
    private Integer continuousDays;
    /**
     * 获得的积分奖励
     */
    private Integer pointsReward;
}
