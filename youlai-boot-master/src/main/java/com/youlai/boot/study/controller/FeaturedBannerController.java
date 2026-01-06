package com.youlai.boot.study.controller;

import com.youlai.boot.study.model.vo.FeaturedBannerVO;
import com.youlai.boot.study.service.FeaturedBannerService;
import com.youlai.boot.core.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 重点资源横幅推荐控制器
 *
 * @author youlaitech
 * @since 2025-12-30
 */
@Tag(name = "重点资源横幅推荐接口")
@RestController
@RequestMapping("/api/v1/featured-banner")
@RequiredArgsConstructor
public class FeaturedBannerController {

    private final FeaturedBannerService featuredBannerService;

    @Operation(summary = "根据学段获取横幅推荐")
    @GetMapping("/by-education-level")
    public Result<FeaturedBannerVO> getBannerByEducationLevel(
            @Parameter(description = "学段（小学、初中、高中）") @RequestParam String educationLevel
    ) {
        FeaturedBannerVO banner = featuredBannerService.getBannerByEducationLevel(educationLevel);
        return Result.success(banner);
    }

    @Operation(summary = "扣除积分并获取横幅百度网盘信息")
    @PostMapping("/{bannerId}/deduct-points")
    public Result<com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO> deductPointsAndGetBaiduInfo(
            @Parameter(description = "横幅ID") @PathVariable Long bannerId,
            @Parameter(description = "扣除的积分数量") @RequestParam(defaultValue = "100") Integer points
    ) {
        System.out.println("[FeaturedBannerController.deductPointsAndGetBaiduInfo] 开始处理, bannerId: " + bannerId + ", 前端传递的points: " + points);
        try {
            com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO result = featuredBannerService.deductPointsAndGetBaiduInfo(bannerId, points);
            System.out.println("[FeaturedBannerController.deductPointsAndGetBaiduInfo] Service方法返回结果: " + (result != null ? "非空" : "null"));
            if (result != null) {
                System.out.println("[FeaturedBannerController.deductPointsAndGetBaiduInfo] 扣除积分: " + result.getPointsDeducted() + ", 剩余积分: " + result.getRemainingPoints());
            } else {
                System.err.println("[FeaturedBannerController.deductPointsAndGetBaiduInfo] ⚠️ Service方法返回了null！");
            }
            return Result.success(result);
        } catch (Exception e) {
            System.err.println("[FeaturedBannerController.deductPointsAndGetBaiduInfo] ❌ 发生异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}

