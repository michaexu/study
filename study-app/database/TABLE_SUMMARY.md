# 数据库表结构总览

## 表列表

| 表名 | 说明 | 记录数预估 |
|------|------|-----------|
| sys_user | 用户表 | 10万+ |
| resources | 资源表 | 100万+ |
| resource_tags | 资源标签表 | 500万+ |
| wishes | 愿望表 | 10万+ |
| wish_likes | 愿望点赞表 | 50万+ |
| wish_comments | 愿望评论表 | 100万+ |
| downloads | 下载记录表 | 1000万+ |
| favorites | 收藏表 | 200万+ |
| resource_likes | 资源点赞表 | 500万+ |
| achievements | 成就勋章表 | 10-20条 |
| user_achievements | 用户成就表 | 100万+ |
| point_transactions | 积分交易记录表 | 1000万+ |
| files | 文件表（可选） | 100万+ |
| system_configs | 系统配置表 | 10-50条 |

## 表关系图

```
sys_user (1) ──< (N) resources
           │
           ├─< (N) wishes
           │
           ├─< (N) downloads
           │
           ├─< (N) favorites
           │
           ├─< (N) point_transactions
           │
           └─< (N) user_achievements

resources (1) ──< (N) resource_tags
          │
          ├─< (N) downloads
          │
          ├─< (N) favorites
          │
          └─< (N) resource_likes

wishes (1) ──< (N) wish_likes
        │
        └─< (N) wish_comments

achievements (1) ──< (N) user_achievements
```

## 核心业务流程

### 1. 用户注册/登录流程
```
用户微信登录 → 获取openid → 查询/创建users记录 → 返回用户信息
```

### 2. 资源上传流程
```
用户上传资源 → 创建files记录 → 创建resources记录 → 添加resource_tags → 
奖励积分（point_transactions） → 更新users.total_contributions
```

### 3. 资源下载流程
```
用户选择资源 → 检查积分（points_required > 0） → 扣除积分 → 
创建downloads记录 → 创建point_transactions记录 → 
更新resources.download_count → 返回文件
```

### 4. 愿望发布流程
```
用户发布愿望 → 创建wishes记录 → 返回愿望列表
```

### 5. 愿望点赞流程
```
用户点赞愿望 → 检查是否已点赞（wish_likes） → 创建wish_likes记录 → 
更新wishes.likes → 检查是否达到target_likes（通知管理员）
```

## 关键索引建议

### 高频查询索引
1. **资源列表查询**：`resources(grade, subject, type, status, created_at)`
2. **热门资源查询**：`resources(download_count DESC, created_at DESC)`
3. **用户资源查询**：`resources(user_id, created_at DESC)`
4. **愿望列表查询**：`wishes(status, likes DESC, created_at DESC)`

### 复合索引优化
- `resources(grade, subject, type, status)` - 用于筛选查询
- `downloads(user_id, created_at)` - 用于用户下载历史
- `point_transactions(user_id, transaction_type, created_at)` - 用于积分明细查询

## 数据统计SQL示例

### 用户统计
```sql
-- 用户总数
SELECT COUNT(*) FROM users WHERE status = 1;

-- 今日新增用户
SELECT COUNT(*) FROM users WHERE DATE(created_at) = CURDATE();

-- 用户积分排行榜
SELECT id, username, points, total_contributions 
FROM users 
ORDER BY points DESC 
LIMIT 100;
```

### 资源统计
```sql
-- 资源总数
SELECT COUNT(*) FROM resources WHERE status = 1;

-- 各类型资源数量
SELECT type, COUNT(*) as count 
FROM resources 
WHERE status = 1 
GROUP BY type;

-- 热门资源TOP10
SELECT id, title, download_count 
FROM resources 
WHERE status = 1 
ORDER BY download_count DESC 
LIMIT 10;
```

### 愿望统计
```sql
-- 进行中的愿望数
SELECT COUNT(*) FROM wishes WHERE status = 'active';

-- 已达成愿望数
SELECT COUNT(*) FROM wishes WHERE status = 'met';

-- 热门愿望TOP10
SELECT id, title, likes 
FROM wishes 
WHERE status = 'active' 
ORDER BY likes DESC 
LIMIT 10;
```

## 性能优化建议

### 1. 读写分离
- 写操作：用户注册、资源上传、下载记录等 → 主库
- 读操作：资源列表、愿望列表、用户信息等 → 从库

### 2. 缓存策略
- **Redis缓存**：
  - 热门资源列表（TTL: 1小时）
  - 用户信息（TTL: 30分钟）
  - 系统配置（TTL: 1天）
  - 用户积分（实时更新）

### 3. 分表策略
- `downloads`表：按年月分表（downloads_2024_11）
- `point_transactions`表：按年月分表（point_transactions_2024_11）
- 历史数据归档到归档表

### 4. 定时任务
- 每小时统计并更新`resources.download_count`（防止实时更新压力大）
- 每天统计并更新`users.total_contributions`
- 每周清理临时文件和过期数据

