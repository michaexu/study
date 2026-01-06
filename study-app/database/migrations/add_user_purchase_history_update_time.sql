-- =====================================================
-- user_purchase_history 表增加 update_time 字段迁移脚本
-- =====================================================

-- 如果表已经存在但没有 update_time 字段，执行此脚本添加
ALTER TABLE `user_purchase_history`
  ADD COLUMN `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

