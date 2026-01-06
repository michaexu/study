package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.study.model.entity.FeaturedBanner;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 重点资源横幅推荐Mapper
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Mapper
public interface FeaturedBannerMapper extends BaseMapper<FeaturedBanner> {

        /**
         * 扣除用户积分
         *
         * @param userId 用户ID
         * @param points 扣除的积分数量（正数）
         * @return 更新影响的行数
         */
        @Update("UPDATE sys_user SET points = GREATEST(COALESCE(points, 0) - #{points}, 0) WHERE id = #{userId}")
        int deductUserPoints(@Param("userId") Long userId, @Param("points") Integer points);

        /**
         * 插入积分交易记录（扣除）
         *
         * @param userId       用户ID
         * @param amount       积分数量（负数）
         * @param balanceAfter 交易后余额
         * @param relatedId    关联ID（横幅ID）
         * @param description  交易描述
         */
        @Insert("INSERT INTO point_transactions (user_id, transaction_type, amount, balance_after, related_type, related_id, description, create_time) "
                        +
                        "VALUES (#{userId}, 'banner_download', #{amount}, #{balanceAfter}, 'banner', #{relatedId}, #{description}, NOW())")
        void insertPointTransaction(@Param("userId") Long userId, @Param("amount") Integer amount,
                        @Param("balanceAfter") Integer balanceAfter,
                        @Param("relatedId") Long relatedId, @Param("description") String description);
}
