-- =====================================================
-- sys_user 表添加学段字段迁移脚本
-- 为 sys_user 表添加 education_level 字段（学段：小学、初中、高中）
-- =====================================================

-- 为 sys_user 表添加学段字段
ALTER TABLE `sys_user`
  ADD COLUMN `education_level` VARCHAR(32) DEFAULT NULL COMMENT '学段（小学、初中、高中）' AFTER `email`;

-- 为学段字段添加索引（如果需要根据学段查询）
ALTER TABLE `sys_user`
  ADD KEY `idx_education_level` (`education_level`);

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- ALTER TABLE `sys_user`
--   DROP KEY `idx_education_level`,
--   DROP COLUMN `education_level`;

