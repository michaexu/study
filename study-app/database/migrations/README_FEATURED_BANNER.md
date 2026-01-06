# 重点资源横幅推荐功能说明

## 功能概述

重点资源横幅推荐功能允许管理员为每个学段（小学、初中、高中）配置个性化的横幅推荐，用于在首页展示重点资源。

## 数据库表结构

### featured_banner 表

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 横幅ID（主键） |
| education_level | VARCHAR(32) | 学段（小学、初中、高中） |
| title | VARCHAR(128) | 横幅标题 |
| subtitle | VARCHAR(256) | 横幅副标题 |
| badge_text | VARCHAR(64) | 徽章文字（如：🚀 冲刺考季） |
| button_text | VARCHAR(32) | 按钮文字（默认：立即抢购） |
| resource_ids | VARCHAR(512) | 关联的资源ID列表，多个用逗号分隔 |
| redirect_type | TINYINT | 跳转类型：1-跳转到资源列表（筛选），2-跳转到指定资源详情，3-自定义链接 |
| redirect_url | VARCHAR(512) | 跳转链接（redirect_type=3时使用） |
| target_resource_id | BIGINT | 目标资源ID（redirect_type=2时使用） |
| filter_params | JSON | 筛选参数（redirect_type=1时使用） |
| image_url | VARCHAR(512) | 横幅背景图（可选） |
| sort_order | INT | 排序（数字越大越靠前） |
| status | TINYINT | 状态：0-禁用，1-启用 |
| start_time | DATETIME | 开始时间（可选，用于定时显示） |
| end_time | DATETIME | 结束时间（可选，用于定时显示） |

## 使用说明

### 1. 执行数据库迁移

```sql
-- 执行迁移脚本
source study-app/database/migrations/add_featured_banner_table.sql;
```

### 2. 配置横幅推荐

#### 示例1：跳转到资源列表（筛选）

```sql
INSERT INTO `featured_banner` (
  `education_level`, 
  `title`, 
  `subtitle`, 
  `badge_text`, 
  `button_text`, 
  `redirect_type`, 
  `filter_params`, 
  `sort_order`, 
  `status`
) VALUES (
  '小学',
  '期中宝典大公开',
  '全场精品试卷 0 积分领取!',
  '🚀 冲刺考季',
  '立即抢购',
  1,
  '{"pointsRequired":0,"type":"试卷","grade":"1"}',
  100,
  1
);
```

#### 示例2：跳转到指定资源详情

```sql
INSERT INTO `featured_banner` (
  `education_level`, 
  `title`, 
  `subtitle`, 
  `badge_text`, 
  `button_text`, 
  `redirect_type`, 
  `target_resource_id`, 
  `sort_order`, 
  `status`
) VALUES (
  '初中',
  '精选资源推荐',
  '点击查看详情',
  '⭐ 热门',
  '立即查看',
  2,
  123,  -- 资源ID
  100,
  1
);
```

#### 示例3：定时显示

```sql
INSERT INTO `featured_banner` (
  `education_level`, 
  `title`, 
  `subtitle`, 
  `badge_text`, 
  `button_text`, 
  `redirect_type`, 
  `filter_params`, 
  `start_time`, 
  `end_time`, 
  `sort_order`, 
  `status`
) VALUES (
  '高中',
  '期末冲刺特辑',
  '限时免费领取',
  '⏰ 限时',
  '立即获取',
  1,
  '{"pointsRequired":0}',
  '2025-12-01 00:00:00',
  '2025-12-31 23:59:59',
  100,
  1
);
```

## API 接口

### 获取横幅推荐

**接口地址：** `GET /api/v1/featured-banner/by-education-level`

**请求参数：**
- `educationLevel` (String): 学段（小学、初中、高中）

**响应示例：**
```json
{
  "code": "00000",
  "data": {
    "id": 1,
    "educationLevel": "小学",
    "title": "期中宝典大公开",
    "subtitle": "全场精品试卷 0 积分领取!",
    "badgeText": "🚀 冲刺考季",
    "buttonText": "立即抢购",
    "redirectType": 1,
    "filterParams": {
      "pointsRequired": 0,
      "type": "试卷"
    },
    "resourceIds": [1, 2, 3]
  },
  "msg": "一切ok"
}
```

## 跳转类型说明

### redirect_type = 1: 跳转到资源列表（筛选）

点击按钮后，会根据 `filter_params` 中的参数跳转到资源列表页面，并自动应用筛选条件。

支持的筛选参数：
- `grade`: 年级
- `subject`: 科目
- `type`: 资源类型
- `pointsRequired`: 所需积分

### redirect_type = 2: 跳转到指定资源详情

点击按钮后，会跳转到 `target_resource_id` 指定的资源详情页面。

### redirect_type = 3: 自定义链接

点击按钮后，会跳转到 `redirect_url` 指定的链接。如果是外部链接，会复制到剪贴板。

## 前端实现

前端会自动根据用户的学段信息加载对应的横幅推荐。如果某个学段没有配置横幅，则不显示横幅区域。

横幅数据在以下时机加载：
1. 页面首次加载（onLoad）
2. 页面显示时（onShow）
3. 用户学段信息更新后

## 注意事项

1. 每个学段可以配置多个横幅，系统会按 `sort_order` 降序、`create_time` 降序取第一个启用的横幅
2. 如果设置了 `start_time` 和 `end_time`，只有在时间范围内的横幅才会显示
3. `filter_params` 字段使用 JSON 格式存储，需要确保 JSON 格式正确
4. `resource_ids` 字段存储多个资源ID，用逗号分隔，用于后续扩展功能（如显示关联资源）

