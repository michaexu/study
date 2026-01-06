package com.youlai.boot.study.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.youlai.boot.study.mapper.UserPurchaseHistoryMapper;
import com.youlai.boot.study.model.entity.UserPurchaseHistory;
import com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO;
import com.youlai.boot.study.model.vo.UserPurchaseHistoryVO;
import com.youlai.boot.security.util.SecurityUtils;
import com.youlai.boot.study.service.UserPurchaseHistoryService;
import com.youlai.boot.system.model.entity.User;
import com.youlai.boot.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户购买历史记录服务实现类
 *
 * @author youlaitech
 * @since 2026-01-01
 */
@Service
@RequiredArgsConstructor
public class UserPurchaseHistoryServiceImpl implements UserPurchaseHistoryService {

    private final UserPurchaseHistoryMapper userPurchaseHistoryMapper;
    private final UserService userService;

    @Override
    public UserPurchaseHistoryVO getPurchaseHistory(Long userId, String purchaseType, Long relatedId) {
        UserPurchaseHistory history = userPurchaseHistoryMapper.findByUserAndTypeAndRelatedId(
                userId, purchaseType, relatedId);
        
        if (history == null) {
            return null;
        }
        
        UserPurchaseHistoryVO vo = new UserPurchaseHistoryVO();
        BeanUtils.copyProperties(history, vo);
        return vo;
    }

    @Override
    public UserPurchaseHistory savePurchaseHistory(Long userId, String purchaseType, Long relatedId,
                                                   Integer pointsDeducted, String baiduShareUrl,
                                                   String baiduExtractCode, String title) {
        UserPurchaseHistory history = new UserPurchaseHistory();
        history.setUserId(userId);
        history.setPurchaseType(purchaseType);
        history.setRelatedId(relatedId);
        history.setPointsDeducted(pointsDeducted);
        history.setBaiduShareUrl(baiduShareUrl);
        history.setBaiduExtractCode(baiduExtractCode);
        history.setTitle(title);
        
        userPurchaseHistoryMapper.insert(history);
        return history;
    }

    @Override
    public BaiduNetdiskInfoVO convertToBaiduNetdiskInfo(UserPurchaseHistoryVO history) {
        System.out.println("[UserPurchaseHistoryServiceImpl.convertToBaiduNetdiskInfo] 开始转换, history: " + (history != null ? "非空" : "null"));
        if (history == null) {
            System.err.println("[UserPurchaseHistoryServiceImpl.convertToBaiduNetdiskInfo] ⚠️ history为null，返回null");
            return null;
        }
        
        System.out.println("[UserPurchaseHistoryServiceImpl.convertToBaiduNetdiskInfo] history详情: relatedId=" + history.getRelatedId() 
                + ", title=" + history.getTitle() + ", userId=" + history.getUserId());
        
        BaiduNetdiskInfoVO vo = new BaiduNetdiskInfoVO();
        vo.setResourceId(history.getRelatedId());
        vo.setTitle(history.getTitle());
        vo.setBaiduShareUrl(history.getBaiduShareUrl());
        vo.setBaiduExtractCode(history.getBaiduExtractCode());
        vo.setPointsDeducted(history.getPointsDeducted());
        
        // 获取用户当前积分（优先从SecurityContext获取）
        Integer remainingPoints = SecurityUtils.getUserPoints();
        if (remainingPoints == null) {
            User user = userService.getById(history.getUserId());
            remainingPoints = user != null && user.getPoints() != null ? user.getPoints() : 0;
            SecurityUtils.updateUserPoints(remainingPoints);
        }
        vo.setRemainingPoints(remainingPoints);
        
        System.out.println("[UserPurchaseHistoryServiceImpl.convertToBaiduNetdiskInfo] 转换完成, resourceId=" + vo.getResourceId() 
                + ", remainingPoints=" + remainingPoints);
        
        return vo;
    }

    @Override
    public List<UserPurchaseHistoryVO> getUserPurchaseHistory(Long userId, String purchaseType) {
        LambdaQueryWrapper<UserPurchaseHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPurchaseHistory::getUserId, userId);
        
        if (purchaseType != null && !purchaseType.isEmpty()) {
            queryWrapper.eq(UserPurchaseHistory::getPurchaseType, purchaseType);
        }
        
        queryWrapper.last("ORDER BY id DESC");
        
        List<UserPurchaseHistory> histories = userPurchaseHistoryMapper.selectList(queryWrapper);
        
        return histories.stream().map(history -> {
            UserPurchaseHistoryVO vo = new UserPurchaseHistoryVO();
            BeanUtils.copyProperties(history, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}

