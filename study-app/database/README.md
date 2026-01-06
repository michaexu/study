# 小灯塔学习资源共享平台 - 数据库设计文档

## 数据库概述

- **数据库类型**: MySQL 5.7+
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci
- **存储引擎**: InnoDB

## 表结构说明

### 1. 核心业务表

#### 1.1 sys_user（用户表）
使用系统已有的 `sys_user` 表，通过迁移脚本添加小灯塔系统需要的字段。

**基础字段**（sys_user 表原有）：
- `id`: 用户ID（主键）
- `username`: 用户名
- `nickname`: 昵称
- `avatar`: 头像URL
- `mobile`: 手机号
- `email`: 邮箱
- `status`: 状态（1-正常，0-禁用）
- `openid`: 微信OpenID
- `create_time`: 创建时间
- `update_time`: 更新时间

**扩展字段**（通过迁移脚本添加，见 `migrations/add_sys_user_fields.sql`）：
- `unionid`: 微信UnionID
- `grade`: 年级（一年级-六年级）
- `points`: 学习能量点（积分）
- `total_contributions`: 总贡献量（上传资源数）
- `last_login_at`: 最后登录时间

#### 1.2 resources（资源表）
存储学习资源信息，包括文件信息、分类信息、积分要求等。

**主要字段**：
- `id`: 资源ID（主键）
- `user_id`: 上传用户ID（外键）
- `title`: 资源标题
- `grade`, `subject`, `version`, `type`: 分类信息
- `storage_type`: 存储类型（1-直接下载，2-百度网盘）
- `file_url`: 文件下载地址（直接下载方式）
- `baidu_share_url`: 百度网盘分享链接
- `baidu_extract_code`: 百度网盘提取码
- `preview_url`: 预览图地址
- `points_required`: 所需积分（0表示免费）
- `download_count`: 下载次数

#### 1.3 wishes（愿望表）
存储用户发布的学习资源需求。

**主要字段**：
- `id`: 愿望ID（主键）
- `user_id`: 发布用户ID（外键）
- `title`: 愿望标题
- `description`: 愿望描述
- `likes`: 点赞数
- `target_likes`: 目标点赞数（默认50）
- `status`: 状态（active/met/closed）

### 2. 关联关系表

#### 2.1 resource_tags（资源标签表）
资源与标签的多对多关系表。

#### 2.2 wish_likes（愿望点赞表）
愿望与用户的点赞关系表，支持唯一约束防止重复点赞。

#### 2.3 wish_comments（愿望评论表）
愿望评论表，支持回复功能（通过parent_id）。

#### 2.4 downloads（下载记录表）
资源下载记录，记录每次下载的积分消耗。

#### 2.5 favorites（收藏表）
资源收藏关系表，支持唯一约束防止重复收藏。

#### 2.6 resource_likes（资源点赞表）
资源点赞关系表。

### 3. 积分与成就系统

#### 3.1 point_transactions（积分交易记录表）
记录所有积分变动，包括上传奖励、下载消费、充值等。

**交易类型**：
- `upload`: 上传资源奖励
- `download`: 下载资源消费
- `reward`: 系统奖励
- `recharge`: 充值

#### 3.2 achievements（成就勋章表）
定义系统中的成就勋章及其达成条件。

#### 3.3 user_achievements（用户成就表）
记录用户获得的成就勋章。

### 4. 辅助表

#### 4.1 files（文件表）
管理上传的文件信息（可选，如果需要独立的文件管理）。

#### 4.2 system_configs（系统配置表）
存储系统配置参数。

## 索引设计

### 主键索引
所有表都使用自增ID作为主键。

### 唯一索引
- `sys_user.openid`: 保证微信OpenID唯一（如果已设置）
- `wish_likes(wish_id, user_id)`: 防止重复点赞
- `favorites(resource_id, user_id)`: 防止重复收藏
- `resource_likes(resource_id, user_id)`: 防止重复点赞

### 普通索引
- 外键字段：所有外键字段都建立索引
- 查询字段：`grade`, `subject`, `type`, `status`等常用查询字段
- 排序字段：`created_at`, `download_count`, `likes`等排序字段

### 全文索引
- `resources(title, description)`: 支持资源标题和描述的全文搜索
- `wishes(title, description)`: 支持愿望标题和描述的全文搜索

## 外键约束

所有外键都设置了`ON DELETE CASCADE`，确保数据一致性：
- 删除用户时，自动删除其相关的资源、愿望、点赞、评论等
- 删除资源时，自动删除相关的标签、下载记录、收藏等
- 删除愿望时，自动删除相关的点赞、评论等

## 初始数据

### 成就勋章
系统预置了6个成就勋章：
1. 新手上路：完成首次下载
2. 分享达人：上传第一个资源
3. 收藏家：收藏10个资源
4. 能量满满：积分达到1000
5. 明日之星：上传资源数达到50
6. 超级贡献者：上传资源数达到100

### 系统配置
预置了4个系统配置：
- `admin_wish_threshold`: 管理员处理愿望的点赞阈值（50）
- `upload_reward_points`: 上传资源奖励积分（10）
- `download_free_count_daily`: 每日免费下载次数（3）
- `points_per_recharge`: 充值单位积分（100积分/元）

## 使用说明

1. **执行建表脚本**：
   ```bash
   mysql -u username -p database_name < database/schema.sql
   ```

2. **注意事项**：
   - 确保MySQL版本 >= 5.7
   - 建议在测试环境先执行，确认无误后再在生产环境执行
   - 生产环境建议关闭外键约束检查以提高性能（在应用层保证数据一致性）

3. **数据迁移**：
   - 如需从现有系统迁移，请参考表结构编写迁移脚本
   - 建议使用事务保证数据一致性

## 后续优化建议

1. **分库分表**：
   - 如果数据量巨大，可以考虑按时间分表（如按年份分表）
   - 下载记录、积分交易记录等日志类数据可以考虑归档

2. **缓存策略**：
   - 热门资源、推荐资源使用Redis缓存
   - 用户信息、成就信息使用缓存减少数据库压力

3. **读写分离**：
   - 查询操作使用从库
   - 写操作使用主库

4. **定时任务**：
   - 定期统计资源下载量、点赞数等（更新冗余字段）
   - 定期清理临时文件
   - 定期归档历史数据

