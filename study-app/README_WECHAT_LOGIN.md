# 微信登录配置说明

## 问题排查

如果遇到 "微信登录 code 无效或已失效" 错误，请检查以下几点：

### 1. 后端配置检查

确保后端 `application-dev.yml` 文件中配置了正确的微信小程序信息：

```yaml
# 微信小程序配置
wx:
  miniapp:
    app-id: 你的微信小程序AppID  # 必须配置正确的AppID
    app-secret: 你的微信小程序AppSecret  # 必须配置正确的AppSecret
```

### 2. 获取微信小程序 AppID 和 AppSecret

1. 登录[微信公众平台](https://mp.weixin.qq.com/)
2. 进入小程序管理后台
3. 在 **开发** -> **开发管理** -> **开发设置** 中查看：
   - **AppID(小程序ID)**: 用于配置 `app-id`
   - **AppSecret(小程序密钥)**: 用于配置 `app-secret`（需要重置后才能查看）

### 3. 配置步骤

1. 打开后端配置文件：`youlai-boot-master/src/main/resources/application-dev.yml`
2. 找到 `wx.miniapp` 配置段（通常在文件末尾）
3. 替换占位符 `xxxxxx` 为实际的 AppID 和 AppSecret：
   ```yaml
   wx:
     miniapp:
       app-id: wx1234567890abcdef  # 替换为实际AppID
       app-secret: abcdef1234567890abcdef1234567890  # 替换为实际AppSecret
   ```
4. 重启后端服务

### 4. 前端配置检查

确保前端 `utils/request.js` 中的 `baseURL` 指向正确的后端地址：

```javascript
export const baseURL = 'http://127.0.0.1:8989' // 本地开发环境
// 或
export const baseURL = 'https://your-domain.com' // 生产环境
```

### 5. 微信开发者工具配置

1. 打开微信开发者工具
2. 创建或导入项目
3. 在项目设置中配置：
   - **AppID**: 使用你在微信公众平台注册的小程序AppID
   - 或者选择"测试号"（但测试号可能有功能限制）

### 6. 常见错误及解决方案

#### 错误1: "微信登录 code 无效或已失效"
- **原因**: AppID/AppSecret配置错误，或code已过期
- **解决**: 
  1. 检查后端配置是否正确
  2. 确保AppID和AppSecret匹配
  3. 重新点击登录按钮（code只能使用一次，有效期5分钟）

#### 错误2: "未能获取到微信 OpenID"
- **原因**: 微信服务器返回数据异常
- **解决**: 检查网络连接，确认微信服务正常

#### 错误3: "用户注册失败"
- **原因**: 数据库连接或用户表结构问题
- **解决**: 检查数据库连接和表结构

### 7. 测试流程

1. **配置检查**:
   ```bash
   # 检查后端配置
   cat youlai-boot-master/src/main/resources/application-dev.yml | grep -A 2 "wx:"
   ```

2. **重启后端服务**:
   ```bash
   # 确保配置生效
   # 重启 Spring Boot 应用
   ```

3. **测试登录**:
   - 在微信开发者工具中打开小程序
   - 点击"微信一键授权登录"
   - 查看控制台日志，确认接口调用成功

### 8. 开发环境测试建议

如果暂时没有正式的微信小程序 AppID，可以：

1. **使用微信测试号**:
   - 在微信开发者工具中选择"测试号"
   - 但测试号功能有限，可能无法完整测试登录功能

2. **申请正式小程序**:
   - 在[微信公众平台](https://mp.weixin.qq.com/)注册小程序
   - 获取正式的 AppID 和 AppSecret
   - 这是推荐的开发方式

### 9. 安全注意事项

⚠️ **重要**: AppSecret 是敏感信息，请注意：

1. **不要**将 AppSecret 提交到公共代码仓库
2. **使用**环境变量或配置文件（不纳入版本控制）
3. **生产环境**建议使用配置中心管理敏感信息
4. **定期**更换 AppSecret

### 10. 联系支持

如果按照以上步骤仍然无法解决问题，请：

1. 检查后端日志，查看详细错误信息
2. 确认微信小程序后台的服务状态
3. 检查网络连接和防火墙设置
4. 联系技术支持提供详细的错误日志

