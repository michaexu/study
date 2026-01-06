# 生产环境部署指南

## 一、准备工作

### 1. 域名准备
- 购买域名（推荐阿里云/腾讯云）
- 完成域名备案（必须，否则无法在国内服务器使用）
- 配置 DNS 解析：
  - A 记录：`api.your-domain.com` → `121.40.106.87`
  - 或主域名：`your-domain.com` → `121.40.106.87`

### 2. SSL 证书申请

#### 方案 A：阿里云免费证书（推荐）
1. 登录阿里云控制台
2. 产品与服务 → SSL 证书
3. 购买证书 → 选择"DV 单域名证书（免费版）"
4. 申请证书，填写域名信息
5. 完成域名验证（DNS 验证或文件验证）
6. 下载证书（选择 Nginx 格式）

#### 方案 B：Let's Encrypt 免费证书
```bash
# 安装 certbot
yum install -y certbot

# 申请证书
certbot certonly --standalone -d api.your-domain.com

# 证书位置
# /etc/letsencrypt/live/api.your-domain.com/fullchain.pem
# /etc/letsencrypt/live/api.your-domain.com/privkey.pem

# 设置自动续期（Let's Encrypt 证书 90 天有效期）
echo "0 0 1 * * /usr/bin/certbot renew --quiet" >> /var/spool/cron/root
```

## 二、服务器配置

### 1. 安装 Nginx

```bash
# CentOS/RHEL
yum install -y nginx

# Ubuntu/Debian
apt install -y nginx

# 启动并设置开机自启
systemctl start nginx
systemctl enable nginx
```

### 2. 配置 Nginx

创建配置文件：`/etc/nginx/conf.d/study.conf`

```nginx
# HTTP 自动跳转 HTTPS
server {
    listen 80;
    server_name api.your-domain.com;  # 改为你的域名
    
    # 自动跳转到 HTTPS
    return 301 https://$server_name$request_uri;
}

# HTTPS 配置
server {
    listen 443 ssl http2;
    server_name api.your-domain.com;  # 改为你的域名
    
    # SSL 证书路径（根据实际路径修改）
    ssl_certificate /etc/nginx/ssl/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/privkey.pem;
    
    # SSL 安全配置
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers 'ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384';
    ssl_prefer_server_ciphers on;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 10m;
    
    # 日志
    access_log /var/log/nginx/study_access.log;
    error_log /var/log/nginx/study_error.log;
    
    # 反向代理到 Spring Boot 应用
    location / {
        proxy_pass http://127.0.0.1:8999;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket 支持
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        
        # 缓冲设置
        proxy_buffering off;
        proxy_buffer_size 4k;
    }
    
    # 文件上传大小限制
    client_max_body_size 100M;
    client_body_buffer_size 10M;
}
```

### 3. 部署证书

```bash
# 创建 SSL 目录
mkdir -p /etc/nginx/ssl

# 上传证书（从本地上传或从阿里云下载）
# 将证书文件上传到 /etc/nginx/ssl/ 目录
# - fullchain.pem（证书文件）
# - privkey.pem（私钥文件）

# 设置证书权限
chmod 644 /etc/nginx/ssl/fullchain.pem
chmod 600 /etc/nginx/ssl/privkey.pem
```

### 4. 测试并重启 Nginx

```bash
# 测试配置
nginx -t

# 重启 Nginx
systemctl restart nginx

# 查看状态
systemctl status nginx
```

## 三、修改小程序配置

### 1. 修改 baseURL

```javascript
// study-app/utils/request.js
export const baseURL = 'https://api.your-domain.com'  // 改为你的 HTTPS 域名
```

### 2. 重新编译小程序

在微信开发者工具中点击「编译」

### 3. 配置微信小程序服务器域名

1. 登录微信小程序后台：https://mp.weixin.qq.com
2. 开发 → 开发管理 → 开发设置 → 服务器域名
3. 点击「修改」
4. request 合法域名：添加 `https://api.your-domain.com`
5. 保存配置

## 四、测试验证

### 1. 测试 HTTPS 访问

```bash
# 命令行测试
curl https://api.your-domain.com/api/v1/auth/captcha

# 浏览器访问
https://api.your-domain.com/api/v1/auth/captcha
```

### 2. 测试小程序

1. 在微信开发者工具中测试
2. 点击「预览」扫码在真机测试
3. 上传代码 → 提交审核 → 发布

## 五、进程管理（可选但推荐）

使用 systemd 管理 Java 应用

创建服务文件：`/etc/systemd/system/youlai-boot.service`

```ini
[Unit]
Description=Youlai Boot Application
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/app
ExecStart=/usr/bin/java -jar /opt/app/youlai-boot.jar --spring.profiles.active=prod
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

管理命令：

```bash
# 重载配置
systemctl daemon-reload

# 启动服务
systemctl start youlai-boot

# 停止服务
systemctl stop youlai-boot

# 重启服务
systemctl restart youlai-boot

# 查看状态
systemctl status youlai-boot

# 设置开机自启
systemctl enable youlai-boot

# 查看日志
journalctl -u youlai-boot -f
```

## 六、常见问题

### 1. 证书验证失败
- 检查证书是否过期
- 检查域名解析是否正确
- 确保证书文件路径正确

### 2. 502 Bad Gateway
- 检查后端服务是否启动：`ps aux | grep java`
- 检查端口是否监听：`netstat -tulnp | grep 8999`
- 查看应用日志：`tail -f /opt/app/logs/youlai-boot/log.log`

### 3. 小程序请求失败
- 确认已在微信后台配置服务器域名
- 确认使用的是 HTTPS 协议
- 检查网络请求是否被防火墙拦截

### 4. 端口冲突
```bash
# 查看占用端口的进程
lsof -i :8999
netstat -tulnp | grep 8999

# 停止占用端口的进程
kill -9 <PID>
```

## 七、安全建议

1. **定期更新系统和软件包**
   ```bash
   yum update -y
   ```

2. **配置防火墙只开放必要端口**
   ```bash
   # 只开放 80、443、22（SSH）端口
   firewall-cmd --permanent --add-port=80/tcp
   firewall-cmd --permanent --add-port=443/tcp
   firewall-cmd --permanent --add-port=22/tcp
   firewall-cmd --reload
   
   # 关闭 8999 端口对外访问（通过 Nginx 代理）
   firewall-cmd --permanent --remove-port=8999/tcp
   firewall-cmd --reload
   ```

3. **配置 fail2ban 防止暴力破解**
   ```bash
   yum install -y fail2ban
   systemctl start fail2ban
   systemctl enable fail2ban
   ```

4. **定期备份数据库**
   ```bash
   # 创建备份脚本
   mysqldump -h xxd.rwlb.rds.aliyuncs.com -P 4001 -u study -p'580z1zeL!' study > /backup/study_$(date +%Y%m%d).sql
   ```

## 八、监控和日志

### 1. 日志位置
- Nginx 访问日志：`/var/log/nginx/study_access.log`
- Nginx 错误日志：`/var/log/nginx/study_error.log`
- 应用日志：`/opt/app/logs/youlai-boot/log.log`

### 2. 日志查看命令
```bash
# 实时查看日志
tail -f /var/log/nginx/study_access.log
tail -f /opt/app/logs/youlai-boot/log.log

# 查看最近 100 行
tail -n 100 /var/log/nginx/study_error.log

# 搜索错误
grep -i error /opt/app/logs/youlai-boot/log.log
```

---

## 快速部署检查清单

- [ ] 域名已购买并备案
- [ ] DNS 解析已配置
- [ ] SSL 证书已申请
- [ ] Nginx 已安装并配置
- [ ] 证书文件已上传
- [ ] 后端服务已启动（监听 0.0.0.0:8999）
- [ ] 小程序 baseURL 已修改为 HTTPS
- [ ] 微信后台已配置服务器域名
- [ ] 浏览器测试 HTTPS 访问成功
- [ ] 小程序真机测试成功

---

有问题随时咨询！🚀

