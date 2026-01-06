-- =====================================================
-- 用户表模拟数据
-- 用于支持资源表的外键约束
-- =====================================================

-- 清空现有数据（可选，生产环境请谨慎使用）
-- DELETE FROM `users`;
-- ALTER TABLE `users` AUTO_INCREMENT = 1;

-- 插入模拟用户数据（仅用于测试，实际数据应该通过微信登录创建）
INSERT INTO `users` (
  `openid`, `username`, `nickname`, `avatar`, `grade`, 
  `role`, `points`, `total_contributions`, `status`, `created_at`
) VALUES
('wx_openid_user_001', 'user001', '张老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher1', NULL, 1, 1250, 5, 1, '2024-10-01 10:00:00'),
('wx_openid_user_002', 'user002', '李老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher2', NULL, 1, 890, 3, 1, '2024-10-02 11:00:00'),
('wx_openid_user_003', 'user003', '王老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher3', NULL, 1, 2340, 8, 1, '2024-10-03 12:00:00'),
('wx_openid_user_004', 'user004', '刘老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher4', NULL, 1, 1560, 6, 1, '2024-10-04 13:00:00'),
('wx_openid_user_005', 'user005', '陈老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher5', NULL, 1, 3200, 12, 1, '2024-10-05 14:00:00'),
('wx_openid_user_006', 'user006', '赵老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=teacher6', NULL, 1, 2890, 10, 1, '2024-10-06 15:00:00'),
('wx_openid_user_007', 'user007', '数学达人', 'https://api.dicebear.com/7.x/adventurer/svg?seed=math1', '三年级', 1, 890, 2, 1, '2024-10-07 16:00:00'),
('wx_openid_user_008', 'user008', '英语达人', 'https://api.dicebear.com/7.x/adventurer/svg?seed=english1', '四年级', 1, 2340, 4, 1, '2024-10-08 17:00:00'),
('wx_openid_user_009', 'user009', '科学达人', 'https://api.dicebear.com/7.x/adventurer/svg?seed=science1', '五年级', 1, 1780, 3, 1, '2024-10-09 18:00:00'),
('wx_openid_user_010', 'user010', '语文老师', 'https://api.dicebear.com/7.x/adventurer/svg?seed=chinese1', '六年级', 1, 4560, 15, 1, '2024-10-10 19:00:00');

