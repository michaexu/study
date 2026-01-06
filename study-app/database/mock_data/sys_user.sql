-- =====================================================
-- sys_user 表模拟数据
-- 用于支持资源表的外键约束
-- 注意：此脚本假设 sys_user 表已存在，且已执行 add_sys_user_fields.sql 添加额外字段
-- =====================================================

-- 注意：如果 sys_user 表中已有数据，请根据实际情况调整 user_id
-- 以下数据仅用于测试，实际用户应该通过微信登录创建

-- 插入模拟用户数据（仅用于测试，实际数据应该通过微信登录创建）
-- 注意：如果表中已存在这些用户，请跳过或修改 openid 避免冲突
INSERT INTO `sys_user` (
  `username`, `nickname`, `gender`, `password`, `dept_id`, 
  `avatar`, `mobile`, `status`, `email`, 
  `openid`, `unionid`, `grade`, 
  `points`, `total_contributions`, `last_login_at`,
  `create_time`, `update_time`, `is_deleted`
) VALUES
('user001', '张老师', 1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL, 
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher1', '13800138001', 1, 'teacher1@example.com',
 'wx_openid_user_001', NULL, NULL, 
 1250, 5, '2024-12-27 10:00:00',
 '2024-10-01 10:00:00', '2024-12-27 10:00:00', 0),

('user002', '李老师', 2, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher2', '13800138002', 1, 'teacher2@example.com',
 'wx_openid_user_002', NULL, NULL,
 890, 3, '2024-12-26 11:00:00',
 '2024-10-02 11:00:00', '2024-12-26 11:00:00', 0),

('user003', '王老师', 1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher3', '13800138003', 1, 'teacher3@example.com',
 'wx_openid_user_003', NULL, NULL,
 2340, 8, '2024-12-27 12:00:00',
 '2024-10-03 12:00:00', '2024-12-27 12:00:00', 0),

('user004', '刘老师', 2, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher4', '13800138004', 1, 'teacher4@example.com',
 'wx_openid_user_004', NULL, NULL,
 1560, 6, '2024-12-25 13:00:00',
 '2024-10-04 13:00:00', '2024-12-25 13:00:00', 0),

('user005', '陈老师', 1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher5', '13800138005', 1, 'teacher5@example.com',
 'wx_openid_user_005', NULL, NULL,
 3200, 12, '2024-12-27 14:00:00',
 '2024-10-05 14:00:00', '2024-12-27 14:00:00', 0),

('user006', '赵老师', 2, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher6', '13800138006', 1, 'teacher6@example.com',
 'wx_openid_user_006', NULL, NULL,
 2890, 10, '2024-12-26 15:00:00',
 '2024-10-06 15:00:00', '2024-12-26 15:00:00', 0),

('user007', '数学达人', 1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=math1', '13800138007', 1, 'math1@example.com',
 'wx_openid_user_007', NULL, '三年级',
 890, 2, '2024-12-24 16:00:00',
 '2024-10-07 16:00:00', '2024-12-24 16:00:00', 0),

('user008', '英语达人', 2, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=english1', '13800138008', 1, 'english1@example.com',
 'wx_openid_user_008', NULL, '四年级',
 2340, 4, '2024-12-27 17:00:00',
 '2024-10-08 17:00:00', '2024-12-27 17:00:00', 0),

('user009', '科学达人', 1, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=science1', '13800138009', 1, 'science1@example.com',
 'wx_openid_user_009', NULL, '五年级',
 1780, 3, '2024-12-25 18:00:00',
 '2024-10-09 18:00:00', '2024-12-25 18:00:00', 0),

('user010', '语文老师', 2, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJwC', NULL,
 'https://api.dicebear.com/7.x/adventurer/svg?seed=chinese1', '13800138010', 1, 'chinese1@example.com',
 'wx_openid_user_010', NULL, '六年级',
 4560, 15, '2024-12-27 19:00:00',
 '2024-10-10 19:00:00', '2024-12-27 19:00:00', 0);

-- 注意：
-- 1. password 字段使用了加密后的密码（示例值，实际应该使用 BCrypt 加密）
-- 2. 如果 sys_user 表中 openid 字段已存在唯一约束，需要确保 openid 值唯一
-- 3. 如果表中已存在相同 openid 的用户，此插入会失败，需要调整 openid 值
-- 4. 执行此脚本前，请确保已执行 migrations/add_sys_user_fields.sql 添加额外字段

