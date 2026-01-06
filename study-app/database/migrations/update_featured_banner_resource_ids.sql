-- =====================================================
-- 更新 featured_banner 表的 resource_ids 字段
-- 为横幅添加关联的资源ID
-- =====================================================

-- 示例：为小学学段的横幅添加资源ID
-- 请根据实际情况修改 resource_ids 的值（多个ID用逗号分隔）
UPDATE `featured_banner` 
SET `resource_ids` = '1,2,3' 
WHERE `education_level` = '小学' AND `resource_ids` IS NULL;

-- 示例：为初中学段的横幅添加资源ID
UPDATE `featured_banner` 
SET `resource_ids` = '4,5,6' 
WHERE `education_level` = '初中' AND `resource_ids` IS NULL;

-- 示例：为高中学段的横幅添加资源ID
UPDATE `featured_banner` 
SET `resource_ids` = '7,8,9' 
WHERE `education_level` = '高中' AND `resource_ids` IS NULL;

-- =====================================================
-- 查询当前数据，确认 resource_ids 是否有值
-- =====================================================
-- SELECT id, education_level, title, resource_ids, points_required 
-- FROM `featured_banner` 
-- WHERE status = 1;

