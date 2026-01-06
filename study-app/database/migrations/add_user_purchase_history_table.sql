-- =====================================================
-- 用户购买历史记录表
-- 用于记录用户购买资源和banner的记录，避免重复扣积分
-- =====================================================

DROP TABLE IF EXISTS `user_purchase_history`;
CREATE TABLE `user_purchase_history` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `purchase_type` VARCHAR(32) NOT NULL COMMENT '购买类型：resource-资源，banner-横幅',
  `related_id` BIGINT(20) NOT NULL COMMENT '关联ID（资源ID或横幅ID）',
  `points_deducted` INT(11) NOT NULL DEFAULT 0 COMMENT '扣除的积分',
  `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接',
  `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码',
  `title` VARCHAR(256) DEFAULT NULL COMMENT '资源/横幅标题',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_purchase` (`user_id`, `purchase_type`, `related_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_purchase_type` (`purchase_type`),
  KEY `idx_related_id` (`related_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_user_purchase_history_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户购买历史记录表';

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- DROP TABLE IF EXISTS `user_purchase_history`;

