-- =====================================================
-- 一键插入所有模拟数据
-- 按正确顺序执行：先用户，后资源，再愿望
-- =====================================================

-- 1. 插入用户数据
SOURCE sys_user.sql;

-- 2. 插入资源数据
SOURCE resources.sql;

-- 3. 插入愿望数据
SOURCE wishes.sql;

-- 或者使用以下方式（如果 SOURCE 命令不可用）：
-- mysql -u username -p database_name < sys_user.sql
-- mysql -u username -p database_name < resources.sql
-- mysql -u username -p database_name < wishes.sql

