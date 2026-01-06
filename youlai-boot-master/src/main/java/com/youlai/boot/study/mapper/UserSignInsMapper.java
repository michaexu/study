package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.study.model.entity.UserSignIns;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.query.UserSignInsQuery;
import com.youlai.boot.study.model.vo.UserSignInsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

/**
 * 用户签到记录Mapper接口
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Mapper
public interface UserSignInsMapper extends BaseMapper<UserSignIns> {

    /**
     * 获取用户签到记录分页数据
     *
     * @param page 分页对象
     * @param queryParams 查询参数
     * @return {@link Page<UserSignInsVO>} 用户签到记录分页列表
     */
    Page<UserSignInsVO> getUserSignInsPage(Page<UserSignInsVO> page, UserSignInsQuery queryParams);

    /**
     * 更新用户积分
     *
     * @param userId 用户ID
     * @param points 增加的积分
     */
    @Update("UPDATE sys_user SET points = COALESCE(points, 0) + #{points} WHERE id = #{userId}")
    void updateUserPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /**
     * 插入积分交易记录
     *
     * @param userId 用户ID
     * @param amount 积分数量
     * @param relatedId 关联ID（签到记录ID）
     */
    @Insert("INSERT INTO point_transactions (user_id, transaction_type, amount, balance_after, related_type, related_id, description, create_time) " +
            "SELECT #{userId}, 'sign_in', #{amount}, COALESCE(points, 0) + #{amount}, 'sign_in', #{relatedId}, " +
            "CONCAT('每日签到奖励，连续签到获得 ', #{amount}, ' 积分'), NOW() " +
            "FROM sys_user WHERE id = #{userId}")
    void insertPointTransaction(@Param("userId") Long userId, @Param("amount") Integer amount, @Param("relatedId") Long relatedId);

}
