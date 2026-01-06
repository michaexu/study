package com.youlai.boot.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youlai.boot.system.model.bo.UserBO;
import com.youlai.boot.system.model.entity.User;
import com.youlai.boot.system.model.query.UserPageQuery;
import com.youlai.boot.system.model.form.UserForm;
import com.youlai.boot.common.annotation.DataPermission;
import com.youlai.boot.security.model.UserAuthCredentials;
import com.youlai.boot.system.model.dto.UserExportDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户持久层接口
 *
 * @author Ray.Hao
 * @since 2022/1/14
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 获取用户分页列表
     *
     * @param page        分页参数
     * @param queryParams 查询参数
     * @return 用户分页列表
     */
    @DataPermission(deptAlias = "u", userAlias = "u")
    Page<UserBO> getUserPage(Page<UserBO> page, UserPageQuery queryParams);

    /**
     * 获取用户表单详情
     *
     * @param userId 用户ID
     * @return 用户表单详情
     */
    UserForm getUserFormData(Long userId);

    /**
     * 根据用户名获取认证信息
     *
     * @param username 用户名
     * @return 认证信息
     */
    UserAuthCredentials getAuthCredentialsByUsername(String username);

    /**
     * 根据微信openid获取用户认证信息
     *
     * @param openid 微信openid
     * @return 认证信息
     */
    UserAuthCredentials getAuthCredentialsByOpenId(String openid);

    /**
     * 根据手机号获取用户认证信息
     *
     * @param mobile 手机号
     * @return 认证信息
     */
    UserAuthCredentials getAuthCredentialsByMobile(String mobile);

    /**
     * 获取导出用户列表
     *
     * @param queryParams 查询参数
     * @return 导出用户列表
     */
    @DataPermission(deptAlias = "u", userAlias = "u")
    List<UserExportDTO> listExportUsers(UserPageQuery queryParams);

    /**
     * 获取用户个人中心信息
     *
     * @param userId 用户ID
     * @return 用户个人中心信息
     */
    UserBO getUserProfile(Long userId);

    /**
     * 增加用户积分
     *
     * @param userId 用户ID
     * @param points 增加的积分数量（正数）
     * @return 更新影响的行数
     */
    @Update("UPDATE sys_user SET points = COALESCE(points, 0) + #{points} WHERE id = #{userId}")
    int addUserPoints(@Param("userId") Long userId, @Param("points") Integer points);

    /**
     * 插入积分交易记录（奖励）
     *
     * @param userId 用户ID
     * @param amount 积分数量（正数）
     * @param relatedId 关联ID（可为null）
     * @param description 交易描述
     */
    @Insert("INSERT INTO point_transactions (user_id, transaction_type, amount, balance_after, related_type, related_id, description, create_time) " +
            "SELECT #{userId}, 'reward', #{amount}, COALESCE(points, 0) + #{amount}, 'bind_mobile', #{relatedId}, #{description}, NOW() " +
            "FROM sys_user WHERE id = #{userId}")
    void insertPointTransaction(@Param("userId") Long userId, @Param("amount") Integer amount, 
                               @Param("relatedId") Long relatedId, @Param("description") String description);

}
