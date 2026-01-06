#!/bin/bash
# Nginx 安装和配置脚本
# 在阿里云服务器上执行

echo "=========================================="
echo "  Nginx 安装和配置脚本"
echo "=========================================="
echo ""

# 检查是否以 root 权限运行
if [ "$EUID" -ne 0 ]; then 
    echo "⚠️  请使用 sudo 运行此脚本"
    echo "   sudo bash nginx-setup.sh"
    exit 1
fi

# 1. 安装 Nginx
echo "📦 步骤 1/6: 检查并安装 Nginx..."
if ! command -v nginx &> /dev/null; then
    echo "   正在安装 Nginx..."
    yum install -y nginx || apt install -y nginx
    echo "   ✅ Nginx 安装完成"
else
    echo "   ✅ Nginx 已安装"
    nginx -v
fi

# 2. 备份默认配置
echo ""
echo "💾 步骤 2/6: 备份 Nginx 配置..."
if [ -f /etc/nginx/nginx.conf ]; then
    cp /etc/nginx/nginx.conf /etc/nginx/nginx.conf.bak.$(date +%Y%m%d_%H%M%S)
    echo "   ✅ 备份完成"
fi

# 3. 创建配置文件
echo ""
echo "📝 步骤 3/6: 创建配置文件..."
cat > /etc/nginx/conf.d/study.conf << 'EOF'
# 学习平台 API 配置
server {
    listen 19008;
    server_name _;  # 接受所有域名/IP访问
    
    # 日志
    access_log /var/log/nginx/study_access.log;
    error_log /var/log/nginx/study_error.log;
    
    # API 反向代理
    location / {
        proxy_pass http://127.0.0.1:8984;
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
        
        # 禁用缓冲（实时传输）
        proxy_buffering off;
    }
    
    # 健康检查
    location /health {
        access_log off;
        return 200 "healthy\n";
        add_header Content-Type text/plain;
    }
    
    # 文件上传大小限制
    client_max_body_size 100M;
}
EOF
echo "   ✅ 配置文件创建完成: /etc/nginx/conf.d/study.conf"

# 4. 测试配置
echo ""
echo "🧪 步骤 4/6: 测试 Nginx 配置..."
if nginx -t; then
    echo "   ✅ 配置文件语法正确"
else
    echo "   ❌ 配置文件语法错误，请检查"
    exit 1
fi

# 5. 启动 Nginx
echo ""
echo "🚀 步骤 5/6: 启动 Nginx..."
systemctl enable nginx
systemctl restart nginx

if systemctl is-active --quiet nginx; then
    echo "   ✅ Nginx 已启动"
else
    echo "   ❌ Nginx 启动失败"
    systemctl status nginx
    exit 1
fi

# 6. 防火墙配置
echo ""
echo "🔥 步骤 6/6: 配置防火墙..."
if command -v firewall-cmd &> /dev/null; then
    echo "   检测到 firewalld..."
    firewall-cmd --permanent --add-port=19008/tcp
    firewall-cmd --reload
    echo "   ✅ 已开放 19008 端口"
elif command -v ufw &> /dev/null; then
    echo "   检测到 ufw..."
    ufw allow 19008/tcp
    echo "   ✅ 已开放 19008 端口"
else
    echo "   ⚠️  未检测到防火墙，请手动配置"
fi

# 完成
echo ""
echo "=========================================="
echo "  ✅ Nginx 配置完成！"
echo "=========================================="
echo ""
echo "📊 状态检查："
echo "   Nginx 状态: $(systemctl is-active nginx)"
echo "   监听端口:"
netstat -tulnp | grep nginx | grep LISTEN
echo ""
echo "🧪 测试命令："
echo "   # 测试本地访问"
echo "   curl http://localhost:19008/api/v1/auth/captcha"
echo ""
echo "   # 测试外部访问（在本地电脑执行）"
echo "   curl http://121.40.106.87:19008/api/v1/auth/captcha"
echo ""
echo "📝 日志位置："
echo "   访问日志: /var/log/nginx/study_access.log"
echo "   错误日志: /var/log/nginx/study_error.log"
echo ""
echo "🔧 管理命令："
echo "   重启: systemctl restart nginx"
echo "   停止: systemctl stop nginx"
echo "   状态: systemctl status nginx"
echo "   测试配置: nginx -t"
echo ""

