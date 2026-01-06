# sys_user 表迁移说明

## 概述

小灯塔系统使用现有的 `sys_user` 表作为用户表，不再使用独立的 `users` 表。需要为 `sys_user` 表添加额外的字段来支持小灯塔系统的功能。

## 迁移步骤

### 1. 为 sys_user 表添加扩展字段

执行迁移脚本：

```bash
mysql -u username -p database_name < database/migrations/add_sys_user_fields.sql
```

该脚本会添加以下字段：
- `unionid`: 微信UnionID
- `grade`: 年级（一年级-六年级）
- `points`: 学习能量点（积分）
- `total_contributions`: 总贡献量（上传资源数）
- `last_login_at`: 最后登录时间

同时会修改：
- `avatar` 字段长度：从 VARCHAR(255) 扩展到 VARCHAR(512)
- `openid` 字段类型：从 CHAR(28) 扩展到 VARCHAR(128)

并添加相关索引。

### 2. 字段对比

#### sys_user 表原有字段
- `id`: 用户ID（主键）
- `username`: 用户名
- `nickname`: 昵称
- `gender`: 性别（1-男，2-女，0-保密）
- `password`: 密码
- `dept_id`: 部门ID
- `avatar`: 头像URL（迁移后会扩展到 VARCHAR(512)）
- `mobile`: 手机号
- `status`: 状态（1-正常，0-禁用）
- `email`: 邮箱
- `create_time`: 创建时间
- `create_by`: 创建人ID
- `update_time`: 更新时间
- `update_by`: 修改人ID
- `is_deleted`: 逻辑删除标识（0-未删除，1-已删除）
- `openid`: 微信OpenID（迁移后会扩展到 VARCHAR(128)）

#### 需要添加的字段
- `unionid`: VARCHAR(128)，微信UnionID
- `grade`: VARCHAR(32)，年级
- `points`: INT(11)，学习能量点（积分），默认值 0
- `total_contributions`: INT(11)，总贡献量，默认值 0
- `last_login_at`: DATETIME，最后登录时间

### 3. 外键更新

所有引用 `users` 表的外键都已更新为引用 `sys_user` 表：

- `resources.user_id` → `sys_user.id`
- `wishes.user_id` → `sys_user.id`
- `wish_likes.user_id` → `sys_user.id`
- `wish_comments.user_id` → `sys_user.id`
- `downloads.user_id` → `sys_user.id`
- `favorites.user_id` → `sys_user.id`
- `resource_likes.user_id` → `sys_user.id`
- `user_achievements.user_id` → `sys_user.id`
- `point_transactions.user_id` → `sys_user.id`
- `files.upload_user_id` → `sys_user.id`

### 4. 字段映射关系

| 原 users 表字段 | sys_user 表字段 | 说明 |
|----------------|----------------|------|
| id | id | 相同 |
| username | username | 相同 |
| nickname | nickname | 相同（sys_user 已有） |
| avatar | avatar | 相同（需要扩展长度） |
| phone | mobile | 字段名不同 |
| email | email | 相同 |
| status | status | 相同 |
| openid | openid | 相同（需要扩展类型） |
| unionid | unionid | 需要添加 |
| grade | grade | 需要添加 |
| points | points | 需要添加 |
| total_contributions | total_contributions | 需要添加 |
| last_login_at | last_login_at | 需要添加 |
| created_at | create_time | 字段名不同 |
| updated_at | update_time | 字段名不同 |
| role | - | 通过 sys_user_role 关联表管理 |

### 5. 注意事项

1. **角色管理**：
   - 原 `users` 表有 `role` 字段，但 `sys_user` 表通过 `sys_user_role` 关联表管理角色
   - 如果需要，可以通过查询 `sys_user_role` 表获取用户角色

2. **时间字段**：
   - `sys_user` 表使用 `create_time` 和 `update_time`
   - 原 `users` 表使用 `created_at` 和 `updated_at`
   - 应用层代码需要注意字段名的差异

3. **逻辑删除**：
   - `sys_user` 表使用 `is_deleted` 字段进行逻辑删除
   - 查询时需要过滤 `is_deleted = 0` 的记录

4. **openid 唯一性**：
   - 如果 `sys_user` 表的 `openid` 字段没有唯一索引，迁移脚本中有注释掉的语句可以添加
   - 建议根据实际情况决定是否添加唯一索引

### 6. 回滚

如果需要回滚迁移，可以执行迁移脚本中的回滚 SQL（已注释在脚本末尾）。

### 7. 数据迁移

如果原 `users` 表已有数据，需要迁移到 `sys_user` 表：

```sql
-- 示例：将 users 表数据迁移到 sys_user 表（需要根据实际情况调整）
INSERT INTO sys_user (
  username, nickname, avatar, mobile, email, status, openid,
  unionid, grade, points, total_contributions, last_login_at,
  create_time, update_time, is_deleted
)
SELECT 
  username, username as nickname, avatar, phone as mobile, email, status, openid,
  unionid, grade, points, total_contributions, last_login_at,
  created_at as create_time, updated_at as update_time, 0 as is_deleted
FROM users
WHERE NOT EXISTS (
  SELECT 1 FROM sys_user WHERE sys_user.openid = users.openid
);
```

注意：此迁移 SQL 仅供参考，实际执行时需要根据具体情况调整。

