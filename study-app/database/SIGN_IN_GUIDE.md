# 签到功能设计文档

## 一、数据库表设计

### 1. 用户签到记录表 (user_sign_ins)

表结构已在 `schema.sql` 中定义，包含以下字段：

- `id`: 签到记录ID（主键）
- `user_id`: 用户ID（外键，关联 sys_user 表）
- `sign_date`: 签到日期（DATE类型，用于判断是否今日已签到）
- `continuous_days`: 连续签到天数
- `points_reward`: 获得的积分奖励
- `create_time`: 签到时间

**唯一约束**：`uk_user_sign_date` (`user_id`, `sign_date`) - 确保每个用户每天只能签到一次

### 2. 系统配置表扩展

在 `system_configs` 表中新增了两个配置项：

- `sign_base_points`: 签到基础积分奖励（默认 5 积分）
- `sign_continuous_bonus`: 连续签到每增加一天额外奖励积分（默认 2 积分）

## 二、签到规则设计

### 积分奖励计算规则

1. **基础积分**：每天签到可获得基础积分（默认 5 积分）
2. **连续签到奖励**：连续签到每天额外奖励积分（默认 2 积分/天）
3. **计算公式**：总积分 = 基础积分 + (连续签到天数 - 1) × 额外奖励积分

**示例**：
- 第1天签到：5 积分（基础积分）
- 第2天签到：5 + 2 = 7 积分
- 第3天签到：5 + 2×2 = 9 积分
- 第7天签到：5 + 2×6 = 17 积分

### 连续签到天数计算规则

1. **首次签到**：连续签到天数 = 1
2. **连续签到**：如果昨天有签到记录，则连续签到天数 = 昨天的连续签到天数 + 1
3. **中断签到**：如果昨天没有签到记录，则连续签到天数重置为 1

### 业务规则

1. 每个用户每天只能签到一次
2. 签到时间以服务器时间为准
3. 签到成功后自动增加用户积分
4. 签到记录保存在 `point_transactions` 表中，类型为 `sign_in`

## 三、后端接口设计

### 1. 获取签到状态

**接口**：`GET /api/v1/user-sign-ins/status`

**功能**：获取当前用户的签到状态

**响应格式**：
```json
{
  "code": "00000",
  "data": {
    "signedToday": false,           // 今日是否已签到
    "continuousDays": 3,            // 当前连续签到天数
    "nextRewardPoints": 9           // 下次签到可获得积分
  }
}
```

**业务逻辑**：
1. 查询用户今天的签到记录
2. 如果今天已签到，`signedToday = true`，返回今天的连续签到天数
3. 如果今天未签到：
   - 查询用户最后一次签到记录
   - 判断是否连续（昨天是否签到）
   - 计算下次签到可获得的积分

### 2. 执行签到

**接口**：`POST /api/v1/user-sign-ins`

**功能**：用户执行签到操作

**请求体**：无需参数（从 token 中获取用户ID）

**响应格式**：
```json
{
  "code": "00000",
  "data": {
    "id": 123,
    "continuousDays": 4,
    "pointsReward": 11,
    "signDate": "2025-12-27"
  }
}
```

**业务逻辑**：
1. 检查用户今日是否已签到（使用唯一约束防止重复）
2. 查询用户最后一次签到记录
3. 计算连续签到天数：
   - 如果昨天有签到：连续天数 = 昨天的连续天数 + 1
   - 如果昨天没有签到：连续天数 = 1
4. 计算积分奖励：基础积分 + (连续天数 - 1) × 额外奖励
5. 插入签到记录到 `user_sign_ins` 表
6. 更新用户积分（`sys_user.points`）
7. 插入积分交易记录到 `point_transactions` 表（类型：sign_in）
8. 返回签到结果

**错误处理**：
- 如果今日已签到，返回友好提示
- 如果用户未登录，返回401错误

## 四、前端实现

### 1. UI 组件位置

签到功能模块已添加到 `ProfileView.vue` 中的 "Stats as Energy Balls" 卡片下方。

### 2. 功能特性

- 显示连续签到天数
- 显示今日签到状态（已签到/未签到）
- 显示下次签到可获得的积分
- 签到按钮（已签到状态禁用）
- 签到成功提示和积分刷新

### 3. 交互流程

1. 页面加载时调用 `loadSignInInfo()` 获取签到状态
2. 用户点击"立即签到"按钮
3. 调用 `handleSignIn()` 方法
4. 发送 POST 请求到 `/api/v1/user-sign-ins`
5. 签到成功后：
   - 更新本地签到状态
   - 显示成功提示（包含获得的积分）
   - 刷新用户信息（更新积分显示）
6. 如果签到失败，显示错误提示

## 五、后续开发建议

### 后端需要实现的内容

1. **实体类**：`UserSignIns.java`
2. **Mapper接口**：`UserSignInsMapper.java` 和对应的 XML
3. **Form类**：`UserSignInsForm.java`（可选）
4. **VO类**：`UserSignInsVO.java` 和 `UserSignInStatusVO.java`
5. **Service接口**：`UserSignInsService.java`
6. **Service实现**：`UserSignInsServiceImpl.java`
   - `getSignInStatus(Long userId)` - 获取签到状态
   - `signIn(Long userId)` - 执行签到
7. **Controller**：`UserSignInsController.java`
   - `GET /api/v1/user-sign-ins/status` - 获取签到状态
   - `POST /api/v1/user-sign-ins` - 执行签到

### 优化建议

1. **连续签到奖励上限**：可以设置连续签到奖励上限（如最多额外奖励 50 积分）
2. **签到日历**：可以展示用户近30天的签到日历
3. **签到提醒**：可以添加每日签到提醒功能
4. **签到成就**：可以添加连续签到成就（如连续7天、30天等）

## 六、SQL 查询示例

### 查询用户今日是否已签到

```sql
SELECT * FROM user_sign_ins 
WHERE user_id = ? AND sign_date = CURDATE()
LIMIT 1;
```

### 查询用户最后一次签到记录

```sql
SELECT * FROM user_sign_ins 
WHERE user_id = ? 
ORDER BY sign_date DESC 
LIMIT 1;
```

### 查询用户昨天是否签到

```sql
SELECT * FROM user_sign_ins 
WHERE user_id = ? AND sign_date = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
LIMIT 1;
```

### 查询用户连续签到天数（从最后一次签到往前推）

```sql
SELECT COUNT(*) as continuous_days
FROM (
  SELECT sign_date, 
         ROW_NUMBER() OVER (ORDER BY sign_date DESC) as rn,
         DATE_SUB(CURDATE(), INTERVAL ROW_NUMBER() OVER (ORDER BY sign_date DESC) DAY) as expected_date
  FROM user_sign_ins
  WHERE user_id = ?
  ORDER BY sign_date DESC
  LIMIT 30
) t
WHERE sign_date = expected_date;
```

