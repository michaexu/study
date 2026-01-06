package com.youlai.boot.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.study.model.entity.Resources;
import com.youlai.boot.study.model.query.ResourcesQuery;
import com.youlai.boot.study.model.vo.ResourcesVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

/**
 * 资源Mapper接口
 *
 * @author youlaitech
 * @since 2025-12-27 14:09
 */
@Mapper
public interface ResourcesMapper extends BaseMapper<Resources> {

    /**
     * 获取资源分页列表
     *
     * @param page 分页对象
     * @param queryParams 查询参数
     * @return {@link Page<ResourcesVO>} 资源分页列表
     */
    Page<ResourcesVO> getResourcesPage(Page<ResourcesVO> page, ResourcesQuery queryParams);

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
     * @param userId 用户ID
     * @param amount 积分数量（负数）
     * @param relatedId 关联ID（资源ID）
     * @param description 交易描述
     */
    @Insert("INSERT INTO point_transactions (user_id, transaction_type, amount, balance_after, related_type, related_id, description, create_time) " +
            "SELECT #{userId}, 'download', #{amount}, GREATEST(COALESCE(points, 0) + #{amount}, 0), 'resource', #{relatedId}, #{description}, NOW() " +
            "FROM sys_user WHERE id = #{userId}")
    void insertPointTransaction(@Param("userId") Long userId, @Param("amount") Integer amount, 
                                @Param("relatedId") Long relatedId, @Param("description") String description);
}
