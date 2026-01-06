-- =====================================================
-- 小灯塔学习资源共享平台数据库表结构
-- 数据库: MySQL 5.7+
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- =====================================================

-- 1. 用户表 (使用 sys_user 表，需要额外字段请执行 migrations/add_sys_user_fields.sql)
-- 注意：sys_user 表已存在，这里只做说明，不创建表
-- sys_user 表基础字段：id, username, nickname, gender, password, dept_id, avatar, mobile, status, email, create_time, create_by, update_time, update_by, is_deleted, openid
-- 需要额外添加的字段（通过迁移脚本添加）：
--   - unionid: 微信UnionID
--   - grade: 年级（一年级-六年级）
--   - points: 学习能量点（积分）
--   - total_contributions: 总贡献量（上传资源数）
--   - last_login_at: 最后登录时间

-- 2. 资源表
DROP TABLE IF EXISTS `resources`;
CREATE TABLE `resources` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '资源ID',
  `user_id` BIGINT NOT NULL COMMENT '上传用户ID',
  `title` VARCHAR(256) NOT NULL COMMENT '资源标题',
  `description` TEXT COMMENT '资源描述',
  `grade` VARCHAR(32) NOT NULL COMMENT '适用年级',
  `subject` VARCHAR(32) NOT NULL COMMENT '科目',
  `version` VARCHAR(32) NOT NULL COMMENT '教材版本（人教版、北师大版等）',
  `type` VARCHAR(32) NOT NULL COMMENT '资源类型（试卷、课件、电子书、手抄报、笔记）',
  `file_url` VARCHAR(512) DEFAULT NULL COMMENT '文件下载地址（直接下载方式）',
  `storage_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '存储类型：1-直接下载，2-百度网盘',
  `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接',
  `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码',
  `preview_url` VARCHAR(512) DEFAULT NULL COMMENT '预览图地址',
  `file_name` VARCHAR(256) DEFAULT NULL COMMENT '原始文件名',
  `file_size` BIGINT(20) DEFAULT 0 COMMENT '文件大小（字节）',
  `file_type` VARCHAR(32) DEFAULT NULL COMMENT '文件类型（pdf、doc、ppt等）',
  `points_required` INT(11) NOT NULL DEFAULT 0 COMMENT '所需积分（0表示免费）',
  `download_count` INT(11) NOT NULL DEFAULT 0 COMMENT '下载次数',
  `like_count` INT(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `favorite_count` INT(11) NOT NULL DEFAULT 0 COMMENT '收藏数',
  `status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架，2-审核中',
  `is_featured` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_grade` (`grade`),
  KEY `idx_subject` (`subject`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_is_featured` (`is_featured`),
  KEY `idx_storage_type` (`storage_type`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_download_count` (`download_count`),
  FULLTEXT KEY `ft_title_desc` (`title`, `description`),
  CONSTRAINT `fk_resources_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源表';

-- 3. 资源标签表
DROP TABLE IF EXISTS `resource_tags`;
CREATE TABLE `resource_tags` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `resource_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '资源ID',
  `tag_name` VARCHAR(32) NOT NULL COMMENT '标签名称',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_tag_name` (`tag_name`),
  CONSTRAINT `fk_resource_tags_resource_id` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源标签表';

-- 4. 愿望表
DROP TABLE IF EXISTS `wishes`;
CREATE TABLE `wishes` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '愿望ID',
  `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
  `title` VARCHAR(256) NOT NULL COMMENT '愿望标题',
  `description` TEXT COMMENT '愿望描述',
  `grade` VARCHAR(32) NOT NULL COMMENT '年级',
  `subject` VARCHAR(32) NOT NULL COMMENT '科目',
  `likes` INT(11) NOT NULL DEFAULT 0 COMMENT '点赞数',
  `target_likes` INT(11) NOT NULL DEFAULT 50 COMMENT '目标点赞数',
  `comment_count` INT(11) NOT NULL DEFAULT 0 COMMENT '评论数',
  `status` VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态：active-进行中，met-已达成，closed-已关闭',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_grade` (`grade`),
  KEY `idx_subject` (`subject`),
  KEY `idx_status` (`status`),
  KEY `idx_likes` (`likes`),
  KEY `idx_create_time` (`create_time`),
  FULLTEXT KEY `ft_title_desc` (`title`, `description`),
  CONSTRAINT `fk_wishes_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='愿望表';

-- 5. 愿望点赞表
DROP TABLE IF EXISTS `wish_likes`;
CREATE TABLE `wish_likes` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `wish_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '愿望ID',
  `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wish_user` (`wish_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_wish_likes_wish_id` FOREIGN KEY (`wish_id`) REFERENCES `wishes` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_wish_likes_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='愿望点赞表';

-- 6. 愿望评论表
DROP TABLE IF EXISTS `wish_comments`;
CREATE TABLE `wish_comments` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `wish_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '愿望ID',
  `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
  `parent_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '父评论ID（用于回复）',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `status` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_wish_id` (`wish_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_wish_comments_wish_id` FOREIGN KEY (`wish_id`) REFERENCES `wishes` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_wish_comments_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_wish_comments_parent_id` FOREIGN KEY (`parent_id`) REFERENCES `wish_comments` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='愿望评论表';

-- 7. 下载记录表
DROP TABLE IF EXISTS `downloads`;
CREATE TABLE `downloads` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '下载ID',
  `resource_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '资源ID',
  `user_id` BIGINT NOT NULL COMMENT '下载用户ID',
  `points_cost` INT(11) NOT NULL DEFAULT 0 COMMENT '消耗积分',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
  PRIMARY KEY (`id`),
  KEY `idx_resource_id` (`resource_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_downloads_resource_id` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_downloads_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='下载记录表';

-- 8. 收藏表
DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `resource_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '资源ID',
  `user_id` BIGINT NOT NULL COMMENT '收藏用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource_user` (`resource_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_favorites_resource_id` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_favorites_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 9. 资源点赞表
DROP TABLE IF EXISTS `resource_likes`;
CREATE TABLE `resource_likes` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `resource_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '资源ID',
  `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource_user` (`resource_id`, `user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_resource_likes_resource_id` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_resource_likes_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源点赞表';

-- 10. 成就勋章表
DROP TABLE IF EXISTS `achievements`;
CREATE TABLE `achievements` (
  `id` INT(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '成就ID',
  `name` VARCHAR(64) NOT NULL COMMENT '成就名称',
  `description` VARCHAR(256) DEFAULT NULL COMMENT '成就描述',
  `icon` VARCHAR(128) DEFAULT NULL COMMENT '图标标识',
  `condition_type` VARCHAR(32) NOT NULL COMMENT '达成条件类型（download_count, upload_count, points等）',
  `condition_value` INT(11) NOT NULL COMMENT '达成条件值',
  `reward_points` INT(11) NOT NULL DEFAULT 0 COMMENT '奖励积分',
  `sort_order` INT(11) NOT NULL DEFAULT 0 COMMENT '排序顺序',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_condition_type` (`condition_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成就勋章表';

-- 11. 用户成就表
DROP TABLE IF EXISTS `user_achievements`;
CREATE TABLE `user_achievements` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `achievement_id` INT(11) UNSIGNED NOT NULL COMMENT '成就ID',
  `earned_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_id`),
  KEY `idx_earned_at` (`earned_at`),
  CONSTRAINT `fk_user_achievements_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_achievements_achievement_id` FOREIGN KEY (`achievement_id`) REFERENCES `achievements` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户成就表';

-- 12. 积分交易记录表
DROP TABLE IF EXISTS `point_transactions`;
CREATE TABLE `point_transactions` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `transaction_type` VARCHAR(32) NOT NULL COMMENT '交易类型：upload-上传奖励，download-下载消费，reward-奖励，recharge-充值',
  `amount` INT(11) NOT NULL COMMENT '积分数量（正数为增加，负数为减少）',
  `balance_after` INT(11) NOT NULL COMMENT '交易后余额',
  `related_type` VARCHAR(32) DEFAULT NULL COMMENT '关联类型：resource, wish, achievement等',
  `related_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '关联ID',
  `description` VARCHAR(256) DEFAULT NULL COMMENT '交易描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_transaction_type` (`transaction_type`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_related` (`related_type`, `related_id`),
  CONSTRAINT `fk_point_transactions_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分交易记录表';

-- 13. 文件表（可选，用于管理文件）
DROP TABLE IF EXISTS `files`;
CREATE TABLE `files` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` VARCHAR(256) NOT NULL COMMENT '原始文件名',
  `file_path` VARCHAR(512) NOT NULL COMMENT '文件存储路径',
  `file_url` VARCHAR(512) NOT NULL COMMENT '文件访问URL',
  `file_size` BIGINT(20) NOT NULL COMMENT '文件大小（字节）',
  `file_type` VARCHAR(32) DEFAULT NULL COMMENT '文件类型（pdf、doc、ppt、jpg等）',
  `mime_type` VARCHAR(128) DEFAULT NULL COMMENT 'MIME类型',
  `upload_user_id` BIGINT NOT NULL COMMENT '上传用户ID',
  `is_temp` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否临时文件：0-否，1-是',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_upload_user_id` (`upload_user_id`),
  KEY `idx_file_type` (`file_type`),
  KEY `idx_is_temp` (`is_temp`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_files_upload_user_id` FOREIGN KEY (`upload_user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';

-- 14. 系统配置表（可选）
DROP TABLE IF EXISTS `system_configs`;
CREATE TABLE `system_configs` (
  `id` INT(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(128) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `config_desc` VARCHAR(256) DEFAULT NULL COMMENT '配置说明',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 15. 用户签到记录表
DROP TABLE IF EXISTS `user_sign_ins`;
CREATE TABLE `user_sign_ins` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '签到ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `sign_date` DATE NOT NULL COMMENT '签到日期',
  `continuous_days` INT(11) NOT NULL DEFAULT 1 COMMENT '连续签到天数',
  `points_reward` INT(11) NOT NULL DEFAULT 0 COMMENT '获得的积分奖励',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_sign_date` (`user_id`, `sign_date`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_sign_date` (`sign_date`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_user_sign_ins_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户签到记录表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- 插入默认成就勋章
INSERT INTO `achievements` (`name`, `description`, `icon`, `condition_type`, `condition_value`, `reward_points`, `sort_order`) VALUES
('新手上路', '完成首次下载', '🌱', 'download_count', 1, 10, 1),
('分享达人', '上传第一个资源', '📤', 'upload_count', 1, 20, 2),
('收藏家', '收藏10个资源', '⭐', 'favorite_count', 10, 50, 3),
('能量满满', '积分达到1000', '⚡', 'points', 1000, 100, 4),
('明日之星', '上传资源数达到50', '🌟', 'upload_count', 50, 500, 5),
('超级贡献者', '上传资源数达到100', '🏆', 'upload_count', 100, 1000, 6);

-- 插入系统默认配置
INSERT INTO `system_configs` (`config_key`, `config_value`, `config_desc`) VALUES
('admin_wish_threshold', '50', '管理员处理愿望的点赞阈值'),
('upload_reward_points', '10', '上传资源奖励积分'),
('download_free_count_daily', '3', '每日免费下载次数'),
('points_per_recharge', '100', '充值单位积分（1元=100积分）'),
('sign_base_points', '5', '签到基础积分奖励'),
('sign_continuous_bonus', '2', '连续签到每增加一天额外奖励积分');

