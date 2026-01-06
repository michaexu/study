package com.youlai.boot.study.service;

import com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO;
import com.youlai.boot.study.model.vo.FeaturedBannerVO;

/**
 * 重点资源横幅推荐服务接口
 *
 * @author youlaitech
 * @since 2025-12-30
 */
public interface FeaturedBannerService {

    /**
     * 根据学段获取当前启用的横幅推荐
     *
     * @param educationLevel 学段（小学、初中、高中）
     * @return 横幅推荐信息
     */
    FeaturedBannerVO getBannerByEducationLevel(String educationLevel);

    /**
     * 扣除积分并获取横幅百度网盘信息
     *
     * @param bannerId 横幅ID
     * @param points 扣除的积分数量
     * @return 百度网盘信息
     */
    BaiduNetdiskInfoVO deductPointsAndGetBaiduInfo(Long bannerId, Integer points);
}

