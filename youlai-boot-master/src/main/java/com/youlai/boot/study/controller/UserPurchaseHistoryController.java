package com.youlai.boot.study.controller;

import com.youlai.boot.core.web.Result;
import com.youlai.boot.study.model.vo.UserPurchaseHistoryVO;
import com.youlai.boot.study.service.UserPurchaseHistoryService;
import com.youlai.boot.security.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户购买历史记录控制器
 *
 * @author youlaitech
 * @since 2026-01-01
 */
@Tag(name = "用户购买历史记录")
@RestController
@RequestMapping("/api/v1/user-purchase-history")
@RequiredArgsConstructor
public class UserPurchaseHistoryController {

    private final UserPurchaseHistoryService userPurchaseHistoryService;

    @Operation(summary = "获取用户的购买历史列表")
    @GetMapping("/list")
    public Result<List<UserPurchaseHistoryVO>> getUserPurchaseHistory(
            @Parameter(description = "购买类型（可选）：resource-资源，banner-横幅")
            @RequestParam(required = false) String purchaseType) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.failed("用户未登录");
        }
        
        List<UserPurchaseHistoryVO> history = userPurchaseHistoryService.getUserPurchaseHistory(userId, purchaseType);
        return Result.success(history);
    }

    @Operation(summary = "查询用户是否已购买过指定资源或横幅")
    @GetMapping("/check")
    public Result<UserPurchaseHistoryVO> checkPurchaseHistory(
            @Parameter(description = "购买类型：resource-资源，banner-横幅")
            @RequestParam String purchaseType,
            @Parameter(description = "关联ID（资源ID或横幅ID）")
            @RequestParam Long relatedId) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.failed("用户未登录");
        }
        
        UserPurchaseHistoryVO history = userPurchaseHistoryService.getPurchaseHistory(userId, purchaseType, relatedId);
        return Result.success(history);
    }
}

