package com.youlai.boot.study.model.entity;

import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.TableName;
import com.youlai.boot.common.base.BaseEntity;

/**
 * 用户购买历史记录实体对象
 *
 * @author youlaitech
 * @since 2026-01-01
 */
@Getter
@Setter
@TableName("user_purchase_history")
public class UserPurchaseHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 购买类型：resource-资源，banner-横幅
     */
    private String purchaseType;

    /**
     * 关联ID（资源ID或横幅ID）
     */
    private Long relatedId;

    /**
     * 扣除的积分
     */
    private Integer pointsDeducted;

    /**
     * 百度网盘分享链接
     */
    private String baiduShareUrl;

    /**
     * 百度网盘提取码
     */
    private String baiduExtractCode;

    /**
     * 资源/横幅标题
     */
    private String title;
}

