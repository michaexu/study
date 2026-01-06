package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 愿望实体对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:49
 */
@Getter
@Setter
@TableName("wishes")
public class Wishes extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 发布用户ID
     */
    private Long userId;
    /**
     * 愿望标题
     */
    private String title;
    /**
     * 愿望描述
     */
    private String description;
    /**
     * 年级
     */
    private String grade;
    /**
     * 科目
     */
    private String subject;
    /**
     * 点赞数
     */
    private Integer likes;
    /**
     * 目标点赞数
     */
    private Integer targetLikes;
    /**
     * 评论数
     */
    private Integer commentCount;
    /**
     * 状态：active-进行中，met-已达成，closed-已关闭
     */
    private String status;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
