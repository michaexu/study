-- =====================================================
-- 为 featured_banner 表添加积分要求字段
-- 用于配置每个横幅资源需要扣除的积分（默认100）
-- 执行时间: 请在确认后执行
-- =====================================================

-- 为 featured_banner 表添加积分要求字段
ALTER TABLE `featured_banner`
  ADD COLUMN `points_required` INT(11) NOT NULL DEFAULT 100 COMMENT '需要扣除的积分（默认100）' AFTER `button_text`;

-- 更新现有数据，设置默认值为100
UPDATE `featured_banner` SET `points_required` = 100 WHERE `points_required` IS NULL;

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- ALTER TABLE `featured_banner`
--   DROP COLUMN `points_required`;

