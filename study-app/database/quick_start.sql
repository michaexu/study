-- =====================================================
-- 小灯塔学习资源共享平台 - 快速建表脚本
-- 适用于快速部署和测试环境
-- =====================================================

-- 创建数据库（如果不存在）
-- CREATE DATABASE IF NOT EXISTS `study_app` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE `study_app`;

-- 关闭外键检查（可选，用于快速导入）
SET FOREIGN_KEY_CHECKS = 0;

-- 执行完整建表脚本
SOURCE schema.sql;

-- 重新开启外键检查
SET FOREIGN_KEY_CHECKS = 1;

