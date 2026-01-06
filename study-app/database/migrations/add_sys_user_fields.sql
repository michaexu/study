-- =====================================================
-- sys_user 表增加字段迁移脚本
-- 为 sys_user 表添加小灯塔系统需要的字段
-- =====================================================

-- 为 sys_user 表添加小灯塔系统相关字段
ALTER TABLE `sys_user`
  -- 添加微信UnionID（在 openid 字段之后）
  ADD COLUMN `unionid` VARCHAR(128) DEFAULT NULL COMMENT '微信UnionID' AFTER `openid`,
  -- 添加年级字段（在 avatar 字段之后）
  ADD COLUMN `grade` VARCHAR(32) DEFAULT NULL COMMENT '年级（一年级-六年级）' AFTER `avatar`,
  -- 添加学习能量点（积分）
  ADD COLUMN `points` INT(11) NOT NULL DEFAULT 0 COMMENT '学习能量点（积分）' AFTER `grade`,
  -- 添加总贡献量（上传资源数）
  ADD COLUMN `total_contributions` INT(11) NOT NULL DEFAULT 0 COMMENT '总贡献量（上传资源数）' AFTER `points`,
  -- 添加最后登录时间
  ADD COLUMN `last_login_at` DATETIME DEFAULT NULL COMMENT '最后登录时间' AFTER `total_contributions`,
  -- 修改 avatar 字段长度（如果需要更大的长度，从 VARCHAR(255) 扩展到 VARCHAR(512)）
  MODIFY COLUMN `avatar` VARCHAR(512) DEFAULT NULL COMMENT '用户头像',
  -- 修改 openid 字段类型（如果需要更大的长度，从 CHAR(28) 扩展到 VARCHAR(128)）
  MODIFY COLUMN `openid` VARCHAR(128) DEFAULT NULL COMMENT '微信 openid',
  -- 为新增字段添加索引
  ADD KEY `idx_unionid` (`unionid`),
  ADD KEY `idx_grade` (`grade`),
  ADD KEY `idx_points` (`points`),
  ADD KEY `idx_last_login_at` (`last_login_at`);

-- 如果 openid 需要唯一索引（确保微信OpenID唯一）
-- 注意：如果 openid 字段已有唯一索引，此操作会失败，可以忽略
-- 如果不存在唯一索引，执行以下语句：
-- ALTER TABLE `sys_user` ADD UNIQUE KEY `uk_openid` (`openid`);

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- ALTER TABLE `sys_user`
--   DROP KEY `idx_last_login_at`,
--   DROP KEY `idx_points`,
--   DROP KEY `idx_grade`,
--   DROP KEY `idx_unionid`,
--   DROP COLUMN `last_login_at`,
--   DROP COLUMN `total_contributions`,
--   DROP COLUMN `points`,
--   DROP COLUMN `grade`,
--   DROP COLUMN `unionid`,
--   MODIFY COLUMN `avatar` VARCHAR(255) DEFAULT NULL COMMENT '用户头像',
--   MODIFY COLUMN `openid` CHAR(28) DEFAULT NULL COMMENT '微信 openid';
