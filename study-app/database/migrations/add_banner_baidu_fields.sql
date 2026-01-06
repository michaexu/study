-- =====================================================
-- 为 featured_banner 表添加百度网盘字段
-- 用于直接在横幅中配置百度网盘链接和提取码
-- 执行时间: 请在确认后执行
-- =====================================================

-- 为 featured_banner 表添加百度网盘相关字段
ALTER TABLE `featured_banner`
  ADD COLUMN `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接' AFTER `points_required`,
  ADD COLUMN `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码' AFTER `baidu_share_url`;

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- ALTER TABLE `featured_banner`
--   DROP COLUMN `baidu_extract_code`,
--   DROP COLUMN `baidu_share_url`;

