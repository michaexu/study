# 用户购买历史记录功能说明

## 功能概述

用户购买历史记录功能用于记录用户购买资源和banner的记录，避免重复扣积分。当用户重复下载或查看已购买的资源时，系统会检查购买历史，如果已购买过，则直接显示百度网盘信息，不再扣除积分。

## 数据库表结构

### user_purchase_history 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键ID |
| user_id | BIGINT | 用户ID |
| purchase_type | VARCHAR(32) | 购买类型：resource-资源，banner-横幅 |
| related_id | BIGINT | 关联ID（资源ID或横幅ID） |
| points_deducted | INT | 扣除的积分 |
| baidu_share_url | VARCHAR(512) | 百度网盘分享链接 |
| baidu_extract_code | VARCHAR(32) | 百度网盘提取码 |
| title | VARCHAR(256) | 资源/横幅标题 |
| create_time | DATETIME | 购买时间 |

**唯一索引**：`uk_user_purchase` (user_id, purchase_type, related_id) - 确保同一用户对同一资源/横幅只记录一次购买

## 功能流程

### 1. 资源下载流程

1. 用户点击下载资源
2. 系统检查用户是否已购买过该资源（查询 `user_purchase_history` 表）
3. 如果已购买：
   - 直接返回历史记录中的百度网盘信息
   - 不扣除积分
   - 显示给用户
4. 如果未购买：
   - 检查用户积分是否足够
   - 扣除积分
   - 保存购买历史记录
   - 返回百度网盘信息

### 2. Banner点击流程

1. 用户点击banner
2. 系统检查用户是否已购买过该banner（查询 `user_purchase_history` 表）
3. 如果已购买：
   - 直接返回历史记录中的百度网盘信息
   - 不扣除积分
   - 显示给用户
4. 如果未购买：
   - 弹出确认对话框
   - 用户确认后，检查用户积分是否足够
   - 扣除积分
   - 保存购买历史记录
   - 返回百度网盘信息

## API接口

### 1. 获取用户的购买历史列表

**接口**：`GET /api/v1/user-purchase-history/list`

**参数**：
- `purchaseType` (可选)：购买类型（resource-资源，banner-横幅）

**返回**：购买历史列表

### 2. 查询用户是否已购买过指定资源或横幅

**接口**：`GET /api/v1/user-purchase-history/check`

**参数**：
- `purchaseType`：购买类型（resource-资源，banner-横幅）
- `relatedId`：关联ID（资源ID或横幅ID）

**返回**：购买历史记录（如果存在）

## 后端实现

### 主要修改的文件

1. **UserPurchaseHistory.java** - 实体类
2. **UserPurchaseHistoryMapper.java** - Mapper接口
3. **UserPurchaseHistoryService.java** - Service接口
4. **UserPurchaseHistoryServiceImpl.java** - Service实现
5. **UserPurchaseHistoryController.java** - Controller
6. **FeaturedBannerServiceImpl.java** - 修改扣除积分逻辑，增加历史记录检查
7. **ResourcesServiceImpl.java** - 修改扣除积分逻辑，增加历史记录检查

### 关键逻辑

在 `deductPointsAndGetBaiduInfo` 方法中：

```java
// 检查用户是否已购买过
UserPurchaseHistoryVO purchaseHistory = userPurchaseHistoryService.getPurchaseHistory(
        userId, "banner", bannerId);

if (purchaseHistory != null) {
    // 已购买过，直接返回历史记录中的信息，不扣积分
    return userPurchaseHistoryService.convertToBaiduNetdiskInfo(purchaseHistory);
}

// 未购买过，执行扣除积分逻辑...
// 保存购买历史记录
userPurchaseHistoryService.savePurchaseHistory(...);
```

## 前端实现

前端无需特殊修改，因为后端已经处理了历史记录检查逻辑。当用户重复点击时，后端会自动检查历史记录，如果已购买过，直接返回信息，不扣积分。

## 数据库迁移

执行以下SQL脚本创建表：

```sql
-- 见 add_user_purchase_history_table.sql
```

## 注意事项

1. **唯一性约束**：通过唯一索引 `uk_user_purchase` 确保同一用户对同一资源/横幅只记录一次购买
2. **积分扣除**：只有在首次购买时才扣除积分，后续访问不扣积分
3. **历史记录保存**：每次成功扣除积分后，都会保存购买历史记录
4. **数据一致性**：购买历史记录与积分交易记录保持一致

