#!/bin/bash
# 服务器诊断脚本 - 在服务器上执行

echo "========== 1. 检查 Java 进程 =========="
ps aux | grep youlai-boot | grep -v grep

echo ""
echo "========== 2. 检查端口监听情况 =========="
echo "查找 8999 端口："
netstat -tulnp | grep 8999
echo ""
echo "查找 8989 端口："
netstat -tulnp | grep 8989

echo ""
echo "========== 3. 测试本地访问 =========="
echo "测试 8999 端口："
curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" http://localhost:8999/api/v1/auth/captcha
echo ""
echo "测试 8989 端口："
curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" http://localhost:8989/api/v1/auth/captcha

echo ""
echo "========== 4. 检查最近的日志 =========="
if [ -f "/opt/app/logs/youlai-boot/log.log" ]; then
    echo "最近 20 行应用日志："
    tail -n 20 /opt/app/logs/youlai-boot/log.log
else
    echo "日志文件不存在"
fi

echo ""
echo "========== 5. 检查 JAR 包信息 =========="
if [ -f "/opt/app/youlai-boot.jar" ]; then
    ls -lh /opt/app/youlai-boot.jar
    echo ""
    echo "JAR 包内的配置文件（检查端口）："
    unzip -p /opt/app/youlai-boot.jar BOOT-INF/classes/application-prod.yml | grep -A 2 "^server:"
else
    echo "JAR 包不存在"
fi

