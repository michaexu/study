package com.youlai.boot.study.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youlai.boot.core.exception.BusinessException;
import com.youlai.boot.study.mapper.UserSignInsMapper;
import com.youlai.boot.study.service.UserSignInsService;
import com.youlai.boot.study.model.entity.UserSignIns;
import com.youlai.boot.study.model.form.UserSignInsForm;
import com.youlai.boot.study.model.query.UserSignInsQuery;
import com.youlai.boot.study.model.vo.UserSignInsVO;
import com.youlai.boot.study.model.vo.UserSignInStatusVO;
import com.youlai.boot.study.converter.UserSignInsConverter;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;

/**
 * 用户签到记录服务实现类
 *
 * @author youlaitech
 * @since 2025-12-27 19:55
 */
@Service
@RequiredArgsConstructor
public class UserSignInsServiceImpl extends ServiceImpl<UserSignInsMapper, UserSignIns> implements UserSignInsService {

    private final UserSignInsConverter userSignInsConverter;

    /**
    * 获取用户签到记录分页列表
    *
    * @param queryParams 查询参数
    * @return {@link IPage<UserSignInsVO>} 用户签到记录分页列表
    */
    @Override
    public IPage<UserSignInsVO> getUserSignInsPage(UserSignInsQuery queryParams) {
        Page<UserSignInsVO> pageVO = this.baseMapper.getUserSignInsPage(
                new Page<>(queryParams.getPageNum(), queryParams.getPageSize()),
                queryParams
        );
        return pageVO;
    }
    
    /**
     * 获取用户签到记录表单数据
     *
     * @param id 用户签到记录ID
     * @return 用户签到记录表单数据
     */
    @Override
    public UserSignInsForm getUserSignInsFormData(Long id) {
        UserSignIns entity = this.getById(id);
        return userSignInsConverter.toForm(entity);
    }
    
    /**
     * 新增用户签到记录
     *
     * @param formData 用户签到记录表单对象
     * @return 是否新增成功
     */
    @Override
    public boolean saveUserSignIns(UserSignInsForm formData) {
        UserSignIns entity = userSignInsConverter.toEntity(formData);
        return this.save(entity);
    }
    
    /**
     * 更新用户签到记录
     *
     * @param id   用户签到记录ID
     * @param formData 用户签到记录表单对象
     * @return 是否修改成功
     */
    @Override
    public boolean updateUserSignIns(Long id,UserSignInsForm formData) {
        UserSignIns entity = userSignInsConverter.toEntity(formData);
        return this.updateById(entity);
    }
    
    /**
     * 删除用户签到记录
     *
     * @param ids 用户签到记录ID，多个以英文逗号(,)分割
     * @return 是否删除成功
     */
    @Override
    public boolean deleteUserSignInss(String ids) {
        Assert.isTrue(StrUtil.isNotBlank(ids), "删除的用户签到记录数据为空");
        // 逻辑删除
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .toList();
        return this.removeByIds(idList);
    }

    /**
     * 获取用户签到状态
     *
     * @param userId 用户ID
     * @return 用户签到状态
     */
    @Override
    public UserSignInStatusVO getSignInStatus(Long userId) {
        UserSignInStatusVO statusVO = new UserSignInStatusVO();
        
        LocalDate today = LocalDate.now();
        
        // 查询用户今天的签到记录
        UserSignIns todaySignIn = this.getOne(new LambdaQueryWrapper<UserSignIns>()
                .eq(UserSignIns::getUserId, userId)
                .eq(UserSignIns::getSignDate, today)
                .last("LIMIT 1")
        );
        
        if (todaySignIn != null) {
            // 今天已签到
            statusVO.setSignedToday(true);
            statusVO.setContinuousDays(todaySignIn.getContinuousDays());
            statusVO.setNextRewardPoints(0);
        } else {
            // 今天未签到
            statusVO.setSignedToday(false);
            
            // 查询最后一次签到记录
            UserSignIns lastSignIn = this.getOne(new LambdaQueryWrapper<UserSignIns>()
                    .eq(UserSignIns::getUserId, userId)
                    .orderByDesc(UserSignIns::getSignDate)
                    .last("LIMIT 1")
            );
            
            LocalDate yesterday = today.minusDays(1);
            int continuousDays = 0;
            
            if (lastSignIn != null && lastSignIn.getSignDate().equals(yesterday)) {
                // 昨天有签到，连续签到
                continuousDays = lastSignIn.getContinuousDays();
            }
            // 如果昨天没有签到或者从未签到，continuousDays 为 0，表示今天签到将是第1天
            
            statusVO.setContinuousDays(continuousDays);
            
            // 计算下次签到可获得的积分
            int nextContinuousDays = continuousDays + 1;
            int nextRewardPoints = calculateRewardPoints(nextContinuousDays);
            statusVO.setNextRewardPoints(nextRewardPoints);
        }
        
        return statusVO;
    }

    /**
     * 执行签到
     *
     * @param userId 用户ID
     * @return 签到记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserSignInsVO signIn(Long userId) {
        LocalDate today = LocalDate.now();
        
        // 检查今天是否已签到
        long todayCount = this.count(new LambdaQueryWrapper<UserSignIns>()
                .eq(UserSignIns::getUserId, userId)
                .eq(UserSignIns::getSignDate, today)
        );
        
        if (todayCount > 0) {
            throw new BusinessException("今日已签到，不能重复签到");
        }
        
        // 查询最后一次签到记录
        UserSignIns lastSignIn = this.getOne(new LambdaQueryWrapper<UserSignIns>()
                .eq(UserSignIns::getUserId, userId)
                .orderByDesc(UserSignIns::getSignDate)
                .last("LIMIT 1")
        );
        
        LocalDate yesterday = today.minusDays(1);
        int continuousDays = 1; // 默认连续签到天数为1
        
        if (lastSignIn != null && lastSignIn.getSignDate().equals(yesterday)) {
            // 昨天有签到，连续签到天数 = 昨天的连续天数 + 1
            continuousDays = lastSignIn.getContinuousDays() + 1;
        }
        
        // 计算积分奖励
        int pointsReward = calculateRewardPoints(continuousDays);
        
        // 创建签到记录
        UserSignIns signIn = new UserSignIns();
        signIn.setUserId(userId);
        signIn.setSignDate(today);
        signIn.setContinuousDays(continuousDays);
        signIn.setPointsReward(pointsReward);
        
        // 保存签到记录
        boolean saved = this.save(signIn);
        if (!saved) {
            throw new BusinessException("签到失败，请重试");
        }
        
        // 更新用户积分（使用原生SQL更新sys_user表）
        this.baseMapper.updateUserPoints(userId, pointsReward);
        
        // 插入积分交易记录（使用原生SQL）
        this.baseMapper.insertPointTransaction(userId, pointsReward, signIn.getId());
        
        // 转换为VO返回
        UserSignInsVO vo = new UserSignInsVO();
        vo.setId(signIn.getId());
        vo.setUserId(signIn.getUserId());
        vo.setSignDate(signIn.getSignDate());
        vo.setContinuousDays(signIn.getContinuousDays());
        vo.setPointsReward(signIn.getPointsReward());
        vo.setCreateTime(signIn.getCreateTime());
        
        return vo;
    }
    
    /**
     * 计算积分奖励
     * 基础积分：5
     * 连续签到额外奖励：每多一天额外 +2 积分
     * 
     * @param continuousDays 连续签到天数
     * @return 积分奖励
     */
    private int calculateRewardPoints(int continuousDays) {
        int basePoints = 5; // 基础积分
        int bonusPerDay = 2; // 每增加一天额外奖励
        return basePoints + (continuousDays - 1) * bonusPerDay;
    }

}
