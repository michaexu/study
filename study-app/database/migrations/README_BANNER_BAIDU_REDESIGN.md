# Banner百度网盘功能重新设计说明

## 设计变更

将百度网盘信息直接存储在 `featured_banner` 表中，不再依赖 `resources` 表。

## 数据库变更

### 1. 添加字段

执行以下SQL为 `featured_banner` 表添加百度网盘字段：

```sql
-- 如果表已存在，执行此脚本
source study-app/database/migrations/add_banner_baidu_fields.sql;

-- 如果是新建表，执行此脚本（已包含新字段）
source study-app/database/migrations/add_featured_banner_table.sql;
```

### 2. 字段说明

- `baidu_share_url`: 百度网盘分享链接（VARCHAR(512)）
- `baidu_extract_code`: 百度网盘提取码（VARCHAR(32)）
- `points_required`: 需要扣除的积分（INT，默认100）

## 后端变更

### 1. 实体类更新

- `FeaturedBanner.java`: 添加 `baiduShareUrl` 和 `baiduExtractCode` 字段
- `FeaturedBannerVO.java`: 添加 `baiduShareUrl` 和 `baiduExtractCode` 字段

### 2. Service层

- `FeaturedBannerService`: 添加 `deductPointsAndGetBaiduInfo` 方法
- `FeaturedBannerServiceImpl`: 实现扣除积分并返回百度网盘信息逻辑

### 3. Controller层

- `FeaturedBannerController`: 添加 `POST /api/v1/featured-banner/{bannerId}/deduct-points` 接口

### 4. Mapper层

- `FeaturedBannerMapper`: 添加 `deductUserPoints` 和 `insertPointTransaction` 方法

## 前端变更

### 1. 简化逻辑

- 不再需要检查 `resourceIds`
- 直接检查 `featuredBanner.baiduShareUrl` 是否存在
- 使用横幅ID调用新的API接口

### 2. API调用

**旧接口**（已废弃）:
```
POST /api/v1/resources/{resourceId}/deduct-points
```

**新接口**:
```
POST /api/v1/featured-banner/{bannerId}/deduct-points?points=100
```

## 使用说明

### 1. 配置横幅数据

在 `featured_banner` 表中配置横幅时，需要设置：

```sql
UPDATE `featured_banner` 
SET `baidu_share_url` = 'https://pan.baidu.com/s/xxxxx',
    `baidu_extract_code` = 'abcd',
    `points_required` = 100
WHERE `id` = 1;
```

### 2. 功能流程

1. 用户点击横幅按钮
2. 前端检查 `baiduShareUrl` 是否存在
3. 如果存在，弹出确认对话框
4. 用户确认后，调用 `POST /api/v1/featured-banner/{bannerId}/deduct-points`
5. 后端扣除积分，返回百度网盘信息
6. 前端显示百度网盘链接和提取码

### 3. 注意事项

- 横幅必须有 `baidu_share_url` 才会显示
- 积分扣除记录保存在 `point_transactions` 表中，`related_type` 为 `'banner'`
- 交易类型为 `'banner_download'`

