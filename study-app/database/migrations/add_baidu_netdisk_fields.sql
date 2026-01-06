-- =====================================================
-- 资源表增加百度网盘字段迁移脚本
-- 执行时间: 请在确认后执行
-- =====================================================

-- 为 resources 表添加百度网盘相关字段
ALTER TABLE `resources`
  -- 添加存储类型字段（1-直接下载，2-百度网盘）
  ADD COLUMN `storage_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '存储类型：1-直接下载，2-百度网盘' AFTER `file_url`,
  -- 添加百度网盘分享链接
  ADD COLUMN `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接' AFTER `storage_type`,
  -- 添加百度网盘提取码
  ADD COLUMN `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码' AFTER `baidu_share_url`,
  -- 修改 file_url 字段为可空（因为使用百度网盘时可能不需要）
  MODIFY COLUMN `file_url` VARCHAR(512) DEFAULT NULL COMMENT '文件下载地址（直接下载方式）',
  -- 添加存储类型索引
  ADD KEY `idx_storage_type` (`storage_type`);

-- 更新现有数据的存储类型（默认为直接下载）
UPDATE `resources` SET `storage_type` = 1 WHERE `storage_type` IS NULL;

-- =====================================================
-- 回滚脚本（如果需要回滚，执行以下SQL）
-- =====================================================
-- ALTER TABLE `resources`
--   DROP KEY `idx_storage_type`,
--   DROP COLUMN `baidu_extract_code`,
--   DROP COLUMN `baidu_share_url`,
--   DROP COLUMN `storage_type`,
--   MODIFY COLUMN `file_url` VARCHAR(512) NOT NULL COMMENT '文件下载地址';

