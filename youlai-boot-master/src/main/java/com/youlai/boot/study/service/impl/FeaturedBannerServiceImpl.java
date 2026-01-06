package com.youlai.boot.study.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.youlai.boot.core.exception.BusinessException;
import com.youlai.boot.security.util.SecurityUtils;
import com.youlai.boot.study.mapper.FeaturedBannerMapper;
import com.youlai.boot.study.model.entity.FeaturedBanner;
import com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO;
import com.youlai.boot.study.model.vo.FeaturedBannerVO;
import com.youlai.boot.study.model.vo.UserPurchaseHistoryVO;
import com.youlai.boot.study.service.FeaturedBannerService;
import com.youlai.boot.study.service.UserPurchaseHistoryService;
import com.youlai.boot.system.model.entity.User;
import com.youlai.boot.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 重点资源横幅推荐服务实现类
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeaturedBannerServiceImpl implements FeaturedBannerService {

    private final FeaturedBannerMapper featuredBannerMapper;
    private final ObjectMapper objectMapper;
    private final UserService userService;
    private final UserPurchaseHistoryService userPurchaseHistoryService;

    @Override
    public FeaturedBannerVO getBannerByEducationLevel(String educationLevel) {
        // 查询当前启用的横幅，按排序倒序，取第一个
        LambdaQueryWrapper<FeaturedBanner> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FeaturedBanner::getEducationLevel, educationLevel)
                .eq(FeaturedBanner::getStatus, 1)
                .and(wrapper -> {
                    // 时间范围检查：如果没有设置时间，或者当前时间在时间范围内
                    wrapper.isNull(FeaturedBanner::getStartTime)
                            .or()
                            .le(FeaturedBanner::getStartTime, LocalDateTime.now());
                })
                .and(wrapper -> {
                    wrapper.isNull(FeaturedBanner::getEndTime)
                            .or()
                            .ge(FeaturedBanner::getEndTime, LocalDateTime.now());
                })
                .orderByDesc(FeaturedBanner::getSortOrder)
                .orderByDesc(FeaturedBanner::getCreateTime)
                .last("LIMIT 1");

        FeaturedBanner banner = featuredBannerMapper.selectOne(queryWrapper);

        if (banner == null) {
            return null;
        }

        // 转换为VO
        FeaturedBannerVO vo = new FeaturedBannerVO();
        BeanUtils.copyProperties(banner, vo);

        // 解析资源ID列表
        if (StringUtils.isNotBlank(banner.getResourceIds())) {
            List<Long> resourceIds = Arrays.stream(banner.getResourceIds().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            vo.setResourceIds(resourceIds);

            // 如果有关联的资源ID，加载资源信息（可选，前端可以根据resourceIds自行查询）
            // 这里暂时不加载，减少查询压力，前端需要时可以通过resourceIds查询
        }

        // 解析筛选参数（JSON）
        if (StringUtils.isNotBlank(banner.getFilterParams())) {
            try {
                Object filterParams = objectMapper.readValue(banner.getFilterParams(), Object.class);
                vo.setFilterParams(filterParams);
            } catch (Exception e) {
                // JSON解析失败，忽略
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaiduNetdiskInfoVO deductPointsAndGetBaiduInfo(Long bannerId, Integer points) {
        log.info("[deductPointsAndGetBaiduInfo] 开始处理横幅积分扣除, bannerId: {}, 前端传递的points: {}", bannerId, points);
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            log.error("[deductPointsAndGetBaiduInfo] 用户未登录");
            throw new BusinessException("用户未登录");
        }
        log.info("[deductPointsAndGetBaiduInfo] 当前用户ID: {}", userId);

        // 查询横幅信息
        FeaturedBanner banner = featuredBannerMapper.selectById(bannerId);
        if (banner == null) {
            log.error("[deductPointsAndGetBaiduInfo] 横幅不存在, bannerId: {}", bannerId);
            throw new BusinessException("横幅不存在");
        }
        log.info("[deductPointsAndGetBaiduInfo] 横幅信息: title={}, pointsRequired={}", 
                banner.getTitle(), banner.getPointsRequired());

        // 检查横幅是否有百度网盘信息
        if (StrUtil.isBlank(banner.getBaiduShareUrl())) {
            log.error("[deductPointsAndGetBaiduInfo] 横幅没有百度网盘链接");
            throw new BusinessException("该横幅没有百度网盘链接");
        }

        // 获取横幅所需的积分（使用横幅本身的积分需求，而不是前端传递的参数）
        Integer bannerPointsRequired = banner.getPointsRequired() != null ? banner.getPointsRequired() : 0;
        log.info("[deductPointsAndGetBaiduInfo] 横幅所需积分: {} (前端传递: {})", bannerPointsRequired, points);
        
        // 检查用户是否已购买过此横幅
        UserPurchaseHistoryVO purchaseHistory = userPurchaseHistoryService.getPurchaseHistory(
                userId, "banner", bannerId);

        if (purchaseHistory != null) {
            // 已购买过，直接返回历史记录中的信息，不扣积分
            log.info("[deductPointsAndGetBaiduInfo] 用户已购买过此横幅，返回历史记录");
            BaiduNetdiskInfoVO result = userPurchaseHistoryService.convertToBaiduNetdiskInfo(purchaseHistory);
            log.info("[deductPointsAndGetBaiduInfo] convertToBaiduNetdiskInfo返回结果: {}", result != null ? "非空" : "null");
            if (result == null) {
                log.error("[deductPointsAndGetBaiduInfo] ⚠️ convertToBaiduNetdiskInfo返回了null，但purchaseHistory不为null，这不应该发生！");
            } else {
                // 更新返回的积分信息（从SecurityContext获取最新值）
                Integer currentPoints = SecurityUtils.getUserPoints();
                if (currentPoints != null) {
                    result.setRemainingPoints(currentPoints);
                    log.info("[deductPointsAndGetBaiduInfo] 已更新返回VO中的积分为SecurityContext中的值: {}", currentPoints);
                }
            }
            return result;
        }

        // 如果横幅是免费的，直接返回百度网盘信息，不扣除积分
        if (bannerPointsRequired == 0 || bannerPointsRequired == null) {
            log.info("[deductPointsAndGetBaiduInfo] 横幅是免费的，不扣除积分");
            BaiduNetdiskInfoVO vo = new BaiduNetdiskInfoVO();
            vo.setResourceId(bannerId);
            vo.setTitle(banner.getTitle());
            vo.setBaiduShareUrl(banner.getBaiduShareUrl());
            vo.setBaiduExtractCode(banner.getBaiduExtractCode());
            vo.setPointsDeducted(0); // 免费横幅，不扣积分
            
            // 获取当前用户积分用于显示（优先从SecurityContext获取）
            Integer remainingPoints = SecurityUtils.getUserPoints();
            if (remainingPoints == null) {
                User user = userService.getById(userId);
                remainingPoints = user != null && user.getPoints() != null ? user.getPoints() : 0;
                SecurityUtils.updateUserPoints(remainingPoints);
            }
            vo.setRemainingPoints(remainingPoints);
            log.info("[deductPointsAndGetBaiduInfo] 免费横幅处理完成, 用户剩余积分: {}", remainingPoints);
            
            // 保存购买历史记录（即使是免费横幅也记录，避免重复检查）
            userPurchaseHistoryService.savePurchaseHistory(
                    userId, "banner", bannerId, 0,
                    banner.getBaiduShareUrl(), banner.getBaiduExtractCode(), banner.getTitle());
            
            return vo;
        }

        // 未购买过且需要积分，需要扣除积分
        log.info("[deductPointsAndGetBaiduInfo] 横幅需要积分: {}", bannerPointsRequired);
        
        // 优先从SecurityContext中的SysUserDetails获取积分（登录时已加载）
        Integer currentPoints = SecurityUtils.getUserPoints();
        log.info("[deductPointsAndGetBaiduInfo] 从SecurityContext获取的积分: {}", currentPoints);
        
        // 如果SecurityContext中没有积分信息，则从数据库查询
        if (currentPoints == null) {
            log.info("[deductPointsAndGetBaiduInfo] SecurityContext中没有积分信息，从数据库查询");
            User user = userService.getById(userId);
            if (user == null) {
                log.error("[deductPointsAndGetBaiduInfo] 用户不存在, userId: {}", userId);
                throw new BusinessException("用户不存在");
            }
            currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            log.info("[deductPointsAndGetBaiduInfo] 从数据库查询的用户当前积分: {}", currentPoints);
            // 更新到SecurityContext中，供后续使用
            SecurityUtils.updateUserPoints(currentPoints);
        }
        
        if (currentPoints < bannerPointsRequired) {
            log.warn("[deductPointsAndGetBaiduInfo] 积分不足, 当前积分: {}, 需要积分: {}", currentPoints, bannerPointsRequired);
            throw new BusinessException("积分不足，当前积分：" + currentPoints + "，需要积分：" + bannerPointsRequired);
        }

        // 扣除积分（使用横幅本身的积分需求）
        log.info("[deductPointsAndGetBaiduInfo] 开始扣除积分: {}", bannerPointsRequired);
        int updatedRows = featuredBannerMapper.deductUserPoints(userId, bannerPointsRequired);
        if (updatedRows == 0) {
            log.error("[deductPointsAndGetBaiduInfo] 扣除积分失败, userId: {}, points: {}", userId, bannerPointsRequired);
            throw new BusinessException("扣除积分失败");
        }
        log.info("[deductPointsAndGetBaiduInfo] 积分扣除成功, 更新行数: {}", updatedRows);

        // 查询扣除后的积分余额
        User updatedUser = userService.getById(userId);
        Integer remainingPoints = updatedUser.getPoints() != null ? updatedUser.getPoints() : 0;
        log.info("[deductPointsAndGetBaiduInfo] 扣除后剩余积分: {}", remainingPoints);
        
        // 更新SecurityContext中的积分值，避免下次请求再次查询数据库
        SecurityUtils.updateUserPoints(remainingPoints);
        log.info("[deductPointsAndGetBaiduInfo] 已更新SecurityContext中的积分: {}", remainingPoints);

        // 插入积分交易记录
        String description = String.format("获取横幅《%s》的百度网盘信息，扣除 %d 积分", banner.getTitle(), bannerPointsRequired);
        featuredBannerMapper.insertPointTransaction(userId, -bannerPointsRequired, remainingPoints, bannerId, description);
        log.info("[deductPointsAndGetBaiduInfo] 积分交易记录已保存");

        // 保存购买历史记录
        userPurchaseHistoryService.savePurchaseHistory(
                userId, "banner", bannerId, bannerPointsRequired,
                banner.getBaiduShareUrl(), banner.getBaiduExtractCode(), banner.getTitle());
        log.info("[deductPointsAndGetBaiduInfo] 购买历史记录已保存");

        // 构建返回结果
        BaiduNetdiskInfoVO vo = new BaiduNetdiskInfoVO();
        vo.setResourceId(bannerId);
        vo.setTitle(banner.getTitle());
        vo.setBaiduShareUrl(banner.getBaiduShareUrl());
        vo.setBaiduExtractCode(banner.getBaiduExtractCode());
        vo.setPointsDeducted(bannerPointsRequired);
        vo.setRemainingPoints(remainingPoints);

        log.info("[deductPointsAndGetBaiduInfo] 处理完成, 扣除积分: {}, 剩余积分: {}", bannerPointsRequired, remainingPoints);
        return vo;
    }
}
