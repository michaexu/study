package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 愿望点赞实体对象
 *
 * @author youlaitech
 * @since 2025-12-27 15:50
 */
@Getter
@Setter
@TableName("wish_likes")
public class WishLikes extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 愿望ID
     */
    private Long wishId;
    /**
     * 点赞用户ID
     */
    private Long userId;
    // 创建时间继承自 BaseEntity (createTime)，用作点赞时间
}
