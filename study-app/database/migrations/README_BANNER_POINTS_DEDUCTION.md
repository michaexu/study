# Banner点击扣除积分功能实现说明

## 功能概述

实现点击横幅（Banner）后，扣除用户积分并显示资源百度网盘链接的功能。

## 功能流程

1. 用户点击横幅上的"立即获取"按钮
2. 弹出确认对话框，显示需要扣除的积分数量
3. 用户确认后，扣除用户积分（默认100积分，可在横幅配置中设置）
4. 扣除成功后，显示资源的百度网盘链接和提取码
5. 积分扣除记录保存在 `point_transactions` 表中

## 数据库表结构

### 1. featured_banner 表

需要添加 `points_required` 字段：

```sql
ALTER TABLE `featured_banner`
  ADD COLUMN `points_required` INT(11) NOT NULL DEFAULT 100 COMMENT '需要扣除的积分（默认100）' AFTER `button_text`;
```

### 2. resources 表

需要确保有以下字段（已存在）：
- `baidu_share_url`: 百度网盘分享链接
- `baidu_extract_code`: 百度网盘提取码
- `storage_type`: 存储类型（2表示百度网盘）

### 3. point_transactions 表

用于记录积分交易记录（已存在）：
- `user_id`: 用户ID
- `transaction_type`: 交易类型（'download'）
- `amount`: 积分数量（负数）
- `balance_after`: 交易后余额
- `related_type`: 关联类型（'resource'）
- `related_id`: 关联ID（资源ID）
- `description`: 交易描述

### 4. sys_user 表

需要确保有 `points` 字段（已存在）：
- `points`: 用户当前积分

## 执行步骤

### 步骤1：执行数据库迁移

如果 `featured_banner` 表已存在但没有 `points_required` 字段，执行：

```sql
-- 执行迁移脚本
source study-app/database/migrations/add_banner_points_required.sql;
```

如果是新建表，直接执行：

```sql
-- 执行建表脚本（已包含 points_required 字段）
source study-app/database/migrations/add_featured_banner_table.sql;
```

### 步骤2：配置横幅数据

在 `featured_banner` 表中配置横幅，确保：
- `resource_ids` 字段包含资源ID（多个用逗号分隔）
- `points_required` 字段设置需要扣除的积分（默认100）

示例：

```sql
UPDATE `featured_banner` 
SET `resource_ids` = '1,2,3', 
    `points_required` = 100 
WHERE `education_level` = '小学';
```

### 步骤3：确保资源有百度网盘信息

确保 `resources` 表中的资源有百度网盘信息：

```sql
UPDATE `resources` 
SET `storage_type` = 2,
    `baidu_share_url` = 'https://pan.baidu.com/s/xxxxx',
    `baidu_extract_code` = 'abcd'
WHERE `id` = 1;
```

## 后端接口

### 扣除积分并获取百度网盘信息

**接口**: `POST /api/v1/resources/{resourceId}/deduct-points`

**请求参数**:
- `resourceId`: 资源ID（路径参数）
- `points`: 需要扣除的积分（查询参数）

**响应格式**:
```json
{
  "code": "00000",
  "data": {
    "resourceId": 1,
    "title": "资源标题",
    "baiduShareUrl": "https://pan.baidu.com/s/xxxxx",
    "baiduExtractCode": "abcd",
    "pointsDeducted": 100,
    "remainingPoints": 900
  }
}
```

## 前端实现

前端代码已实现以下功能：

1. **点击横幅按钮**：`handleBannerClick()` 方法
   - 检查是否有关联资源
   - 从横幅配置读取需要扣除的积分（`featuredBanner.pointsRequired`）
   - 弹出确认对话框

2. **扣除积分并显示信息**：`deductPointsAndGetBaiduInfo()` 方法
   - 调用后端API扣除积分
   - 显示百度网盘信息弹窗

3. **复制功能**：
   - `copyBaiduLink()`: 复制百度网盘链接
   - `copyExtractCode()`: 复制提取码

## 注意事项

1. **积分检查**：后端会检查用户积分是否充足，不足时会返回错误
2. **事务处理**：积分扣除和交易记录插入在同一事务中，确保数据一致性
3. **资源验证**：只有 `storage_type = 2` 且包含 `baidu_share_url` 的资源才能使用此功能
4. **下载次数**：扣除积分成功后，会自动增加资源的下载次数

## 测试建议

1. 测试积分充足的情况
2. 测试积分不足的情况
3. 测试资源没有百度网盘信息的情况
4. 测试并发扣除积分的情况
5. 验证积分交易记录是否正确保存

