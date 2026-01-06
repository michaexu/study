package com.youlai.boot.study.service;

import com.youlai.boot.study.model.entity.UserPurchaseHistory;
import com.youlai.boot.study.model.vo.BaiduNetdiskInfoVO;
import com.youlai.boot.study.model.vo.UserPurchaseHistoryVO;

import java.util.List;

/**
 * 用户购买历史记录服务接口
 *
 * @author youlaitech
 * @since 2026-01-01
 */
public interface UserPurchaseHistoryService {

    /**
     * 查询用户是否已购买过指定资源或横幅
     *
     * @param userId 用户ID
     * @param purchaseType 购买类型：resource-资源，banner-横幅
     * @param relatedId 关联ID（资源ID或横幅ID）
     * @return 购买历史记录，如果不存在返回null
     */
    UserPurchaseHistoryVO getPurchaseHistory(Long userId, String purchaseType, Long relatedId);

    /**
     * 保存购买历史记录
     *
     * @param userId 用户ID
     * @param purchaseType 购买类型
     * @param relatedId 关联ID
     * @param pointsDeducted 扣除的积分
     * @param baiduShareUrl 百度网盘分享链接
     * @param baiduExtractCode 百度网盘提取码
     * @param title 标题
     * @return 保存的记录
     */
    UserPurchaseHistory savePurchaseHistory(Long userId, String purchaseType, Long relatedId,
                                           Integer pointsDeducted, String baiduShareUrl,
                                           String baiduExtractCode, String title);

    /**
     * 将购买历史记录转换为百度网盘信息VO
     *
     * @param history 购买历史记录
     * @return 百度网盘信息VO
     */
    BaiduNetdiskInfoVO convertToBaiduNetdiskInfo(UserPurchaseHistoryVO history);

    /**
     * 获取用户的购买历史列表
     *
     * @param userId 用户ID
     * @param purchaseType 购买类型（可选）
     * @return 购买历史列表
     */
    List<UserPurchaseHistoryVO> getUserPurchaseHistory(Long userId, String purchaseType);
}

