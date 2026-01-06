package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.study.model.entity.UserPurchaseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户购买历史记录Mapper接口
 *
 * @author youlaitech
 * @since 2026-01-01
 */
@Mapper
public interface UserPurchaseHistoryMapper extends BaseMapper<UserPurchaseHistory> {

    /**
     * 查询用户是否已购买过指定资源或横幅
     *
     * @param userId 用户ID
     * @param purchaseType 购买类型：resource-资源，banner-横幅
     * @param relatedId 关联ID（资源ID或横幅ID）
     * @return 购买历史记录，如果不存在返回null
     */
    @Select("SELECT * FROM user_purchase_history WHERE user_id = #{userId} AND purchase_type = #{purchaseType} AND related_id = #{relatedId} LIMIT 1")
    UserPurchaseHistory findByUserAndTypeAndRelatedId(
            @Param("userId") Long userId,
            @Param("purchaseType") String purchaseType,
            @Param("relatedId") Long relatedId
    );
}

