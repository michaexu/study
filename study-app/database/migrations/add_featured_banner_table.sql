-- =====================================================
-- 重点资源横幅推荐表
-- 用于存储每个学段的重点资源推荐（期中宝典大公开等）
-- =====================================================

DROP TABLE IF EXISTS `featured_banner`;
CREATE TABLE `featured_banner` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '横幅ID',
  `education_level` VARCHAR(32) NOT NULL COMMENT '学段（小学、初中、高中）',
  `title` VARCHAR(128) NOT NULL COMMENT '横幅标题（如：期中宝典大公开）',
  `subtitle` VARCHAR(256) DEFAULT NULL COMMENT '横幅副标题（如：全场精品试卷 0 积分领取!）',
  `badge_text` VARCHAR(64) DEFAULT NULL COMMENT '徽章文字（如：🚀 冲刺考季）',
  `button_text` VARCHAR(32) DEFAULT '立即抢购' COMMENT '按钮文字',
  `points_required` INT(11) NOT NULL DEFAULT 100 COMMENT '需要扣除的积分（默认100）',
  `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接',
  `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码',
  `resource_ids` VARCHAR(512) DEFAULT NULL COMMENT '关联的资源ID列表，多个用逗号分隔（已废弃，保留用于兼容）',
  `redirect_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '跳转类型：1-跳转到资源列表（筛选），2-跳转到指定资源详情，3-自定义链接',
  `redirect_url` VARCHAR(512) DEFAULT NULL COMMENT '跳转链接（redirect_type=3时使用）',
  `target_resource_id` BIGINT(20) DEFAULT NULL COMMENT '目标资源ID（redirect_type=2时使用）',
  `filter_params` JSON DEFAULT NULL COMMENT '筛选参数（redirect_type=1时使用，如：{"grade":"1","subject":"2"}）',
  `image_url` VARCHAR(512) DEFAULT NULL COMMENT '横幅背景图（可选）',
  `sort_order` INT(11) NOT NULL DEFAULT 0 COMMENT '排序（数字越大越靠前）',
  `status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间（可选，用于定时显示）',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间（可选，用于定时显示）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
  `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
  PRIMARY KEY (`id`),
  KEY `idx_education_level` (`education_level`),
  KEY `idx_status` (`status`),
  KEY `idx_sort_order` (`sort_order`),
  KEY `idx_time_range` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='重点资源横幅推荐表';

-- 插入示例数据（需要配置 baidu_share_url 和 baidu_extract_code）
INSERT INTO `featured_banner` (`education_level`, `title`, `subtitle`, `badge_text`, `button_text`, `points_required`, `baidu_share_url`, `baidu_extract_code`, `filter_params`, `sort_order`, `status`) VALUES
('小学', '期中宝典大公开', '全场精品试卷 0 积分领取!', '🚀 冲刺考季', '立即抢购', 100, 'https://pan.baidu.com/s/xxxxx', 'abcd', '{"pointsRequired":0,"type":"试卷"}', 100, 1),
('初中', '期中冲刺特辑', '精选优质资源，助力期中考试', '📚 学霸必备', '立即查看', 100, 'https://pan.baidu.com/s/xxxxx', 'efgh', '{"pointsRequired":0,"type":"试卷"}', 100, 1),
('高中', '期中复习宝典', '全科精品资料免费领取', '⭐ 高分秘籍', '立即获取', 100, 'https://pan.baidu.com/s/xxxxx', 'ijkl', '{"pointsRequired":0,"type":"试卷"}', 100, 1);

