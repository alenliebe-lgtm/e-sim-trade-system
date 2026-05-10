#!/bin/bash
# 数据库配置脚本
# 由于权限限制，请在具有sudo权限的终端中运行此脚本

set -e

echo "开始配置PostgreSQL数据库..."

# 安装PostgreSQL
sudo apt-get update
sudo apt-get install -y postgresql postgresql-contrib

# 启动PostgreSQL服务
sudo service postgresql start

# 等待服务启动
sleep 3

# 创建数据库和用户
sudo -u postgres psql -c "CREATE DATABASE sim_trading;"
sudo -u postgres psql -c "CREATE USER simuser WITH PASSWORD 'simpwd123';"
sudo -u postgres psql -c "GRANT ALL PRIVILEGES ON DATABASE sim_trading TO simuser;"

# 运行初始化SQL脚本
sudo -u postgres psql -d sim_trading -f /home/chenyeqi/code/sim卡交易/scripts/init-db.sql

echo "数据库配置完成！"
echo "数据库信息："
echo "  主机: localhost"
echo "  端口: 5432"
echo "  数据库: sim_trading"
echo "  用户: simuser"
echo "  密码: simpwd123"
