# 百度网盘资源存储使用指南

## 概述

资源表（`resources`）现在支持两种存储方式：
1. **直接下载**（storage_type = 1）：使用 `file_url` 字段存储直接下载链接
2. **百度网盘**（storage_type = 2）：使用 `baidu_share_url` 和 `baidu_extract_code` 字段存储百度网盘分享信息

## 数据库字段说明

### resources 表新增字段

| 字段名 | 类型 | 说明 | 示例 |
|--------|------|------|------|
| `storage_type` | TINYINT(4) | 存储类型：1-直接下载，2-百度网盘 | 2 |
| `baidu_share_url` | VARCHAR(512) | 百度网盘分享链接 | https://pan.baidu.com/s/1xxx... |
| `baidu_extract_code` | VARCHAR(32) | 百度网盘提取码 | abcd |

### 字段约束

1. **storage_type = 1（直接下载）**：
   - `file_url` 应该不为空
   - `baidu_share_url` 和 `baidu_extract_code` 应该为空

2. **storage_type = 2（百度网盘）**：
   - `baidu_share_url` 应该不为空
   - `baidu_extract_code` 可以为空（如果链接没有提取码）
   - `file_url` 可以为空

## 使用示例

### 创建直接下载资源

```sql
INSERT INTO `resources` (
  `user_id`, `title`, `grade`, `subject`, `version`, `type`,
  `storage_type`, `file_url`, `points_required`
) VALUES (
  1, '三年级数学试卷', '三年级', '数学', '人教版', '试卷',
  1, 'https://example.com/files/test.pdf', 5
);
```

### 创建百度网盘资源

```sql
INSERT INTO `resources` (
  `user_id`, `title`, `grade`, `subject`, `version`, `type`,
  `storage_type`, `baidu_share_url`, `baidu_extract_code`, `points_required`
) VALUES (
  1, '三年级数学试卷', '三年级', '数学', '人教版', '试卷',
  2, 'https://pan.baidu.com/s/1AbCdEfGhIjKlMnOpQrStUv', 'abcd', 5
);
```

## 前端使用建议

### 1. 资源上传表单

在资源上传表单中，应该提供两种方式的选择：

```javascript
// 存储类型选项
const storageTypes = [
  { value: 1, label: '直接上传' },
  { value: 2, label: '百度网盘' }
];

// 根据选择的存储类型，显示不同的输入字段
// storage_type = 1: 显示文件上传组件
// storage_type = 2: 显示百度网盘链接和提取码输入框
```

### 2. 资源下载逻辑

```javascript
// 根据 storage_type 处理下载
if (resource.storage_type === 1) {
  // 直接下载
  window.open(resource.file_url);
} else if (resource.storage_type === 2) {
  // 百度网盘下载
  // 方式1: 复制链接和提取码到剪贴板
  // 方式2: 在新窗口打开百度网盘链接
  const url = resource.baidu_share_url;
  const code = resource.baidu_extract_code;
  
  // 如果有提取码，提示用户
  if (code) {
    uni.showModal({
      title: '百度网盘下载',
      content: `链接：${url}\n提取码：${code}\n\n请复制链接到浏览器打开`,
      showCancel: false
    });
  } else {
    window.open(url);
  }
}
```

### 3. 资源展示

在资源卡片或详情页中，应该根据 `storage_type` 显示不同的下载标识：

```vue
<template>
  <view class="resource-card">
    <!-- 下载按钮 -->
    <view v-if="resource.storage_type === 1" class="download-btn">
      <text>📥 直接下载</text>
    </view>
    <view v-else-if="resource.storage_type === 2" class="baidu-btn">
      <text>☁️ 百度网盘</text>
      <text v-if="resource.baidu_extract_code" class="extract-code">
        提取码: {{ resource.baidu_extract_code }}
      </text>
    </view>
  </view>
</template>
```

## 数据库迁移

如果您的数据库已经存在 `resources` 表，请执行迁移脚本：

```bash
mysql -u username -p database_name < database/migrations/add_baidu_netdisk_fields.sql
```

或者手动执行迁移 SQL：

```sql
-- 添加存储类型字段
ALTER TABLE `resources`
  ADD COLUMN `storage_type` TINYINT(4) NOT NULL DEFAULT 1 COMMENT '存储类型：1-直接下载，2-百度网盘' AFTER `file_url`,
  ADD COLUMN `baidu_share_url` VARCHAR(512) DEFAULT NULL COMMENT '百度网盘分享链接' AFTER `storage_type`,
  ADD COLUMN `baidu_extract_code` VARCHAR(32) DEFAULT NULL COMMENT '百度网盘提取码' AFTER `baidu_share_url`,
  MODIFY COLUMN `file_url` VARCHAR(512) DEFAULT NULL COMMENT '文件下载地址（直接下载方式）',
  ADD KEY `idx_storage_type` (`storage_type`);

-- 更新现有数据
UPDATE `resources` SET `storage_type` = 1 WHERE `storage_type` IS NULL;
```

## 注意事项

1. **数据验证**：
   - 在应用层应该验证：如果 `storage_type = 1`，`file_url` 不能为空
   - 如果 `storage_type = 2`，`baidu_share_url` 不能为空

2. **百度网盘链接格式**：
   - 标准分享链接格式：`https://pan.baidu.com/s/1xxx...`
   - 短链接格式：`https://pan.baidu.com/s/xxx...`
   - 应该验证链接格式的有效性

3. **提取码**：
   - 提取码通常为 4 位字母或数字
   - 有些链接可能没有提取码（设置为空）

4. **下载统计**：
   - 无论使用哪种存储方式，都应该在用户点击下载时记录到 `downloads` 表
   - 百度网盘链接的打开也应该算作一次下载

5. **安全性**：
   - 百度网盘链接和提取码是敏感信息，应该确保只有付费用户或满足条件的用户才能查看
   - 建议在显示提取码前检查用户是否有权限下载该资源

## 常见问题

### Q: 现有资源如何处理？
A: 现有资源的 `storage_type` 默认为 1（直接下载），`file_url` 保持不变，不影响现有功能。

### Q: 可以同时支持两种方式吗？
A: 当前设计不支持同时使用两种方式。如果需要，可以在应用层逻辑中支持：
- 优先使用 `file_url`（直接下载）
- 如果 `file_url` 失效，可以使用 `baidu_share_url` 作为备用

### Q: 百度网盘链接失效怎么办？
A: 应该提供资源举报或失效反馈功能，管理员可以更新链接或下架资源。

