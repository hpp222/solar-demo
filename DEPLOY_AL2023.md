# Amazon Linux 2023 部署指南

本指南适用于全新的Amazon Linux 2023实例,无任何预装依赖。

## 一、安装依赖

### 1. 安装Java 8 (Corretto)

```bash
# 更新系统
sudo dnf update -y

# 安装Amazon Corretto 8 (AWS优化的OpenJDK 8发行版)
sudo dnf install -y java-1.8.0-amazon-corretto-devel

# 验证安装
java -version
javac -version
```

预期输出:
```
openjdk version "1.8.0_xxx"
OpenJDK Runtime Environment Corretto-8.x.x.x
```

### 2. 安装Maven

```bash
# 安装Maven
sudo dnf install -y maven

# 验证安装
mvn -version
```

### 3. 安装Git (用于获取代码)

```bash
sudo dnf install -y git
```

## 二、部署应用

### 方式1: 从Git仓库克隆 (推荐)

```bash
# 克隆代码
git clone <your-repo-url>
cd 2025-12-05-java-demo

# 编译打包
mvn clean package -DskipTests

# 运行应用
cd monitor-web
mvn spring-boot:run
```

### 方式2: 上传代码包

```bash
# 在本地打包项目
tar -czf solar-monitor-demo.tar.gz .

# 使用scp上传到EC2 (在本地执行)
scp -i your-key.pem solar-monitor-demo.tar.gz ec2-user@<ec2-ip>:~/

# SSH登录到EC2
ssh -i your-key.pem ec2-user@<ec2-ip>

# 解压并运行
tar -xzf solar-monitor-demo.tar.gz
cd 2025-12-05-java-demo
mvn clean package -DskipTests
cd monitor-web
mvn spring-boot:run
```

### 方式3: 直接上传JAR包运行

```bash
# 在本地先编译好
mvn clean package -DskipTests

# 上传JAR包 (在本地执行)
scp -i your-key.pem monitor-web/target/monitor-web-1.0.0-SNAPSHOT.jar ec2-user@<ec2-ip>:~/

# SSH登录并运行
ssh -i your-key.pem ec2-user@<ec2-ip>
java -jar monitor-web-1.0.0-SNAPSHOT.jar
```

## 三、配置安全组

需要在EC2安全组中开放以下端口:

| 端口 | 协议 | 说明 |
|------|------|------|
| 8080 | TCP  | SpringBoot应用端口 |
| 22   | TCP  | SSH访问 |

AWS Console配置步骤:
1. 进入 EC2 → 安全组
2. 选择实例的安全组
3. 添加入站规则: 自定义TCP, 端口8080, 来源0.0.0.0/0 (或仅您的IP)

## 四、访问应用

应用启动后,通过以下URL访问:

```bash
# 获取EC2公网IP
curl http://169.254.169.254/latest/meta-data/public-ipv4

# 访问应用 (在浏览器或本地)
http://<EC2-Public-IP>:8080

# API文档
http://<EC2-Public-IP>:8080/swagger-ui.html

# H2数据库控制台
http://<EC2-Public-IP>:8080/h2-console
```

## 五、后台运行 (可选)

### 使用nohup后台运行

```bash
# 进入项目目录
cd ~/2025-12-05-java-demo/monitor-web

# 后台运行
nohup mvn spring-boot:run > app.log 2>&1 &

# 或者运行JAR包
nohup java -jar target/monitor-web-1.0.0-SNAPSHOT.jar > app.log 2>&1 &

# 查看日志
tail -f app.log

# 查看进程
ps aux | grep java

# 停止应用
kill <pid>
```

### 使用systemd服务 (推荐生产环境)

创建服务文件:

```bash
sudo vim /etc/systemd/system/solar-monitor.service
```

内容如下:

```ini
[Unit]
Description=Solar Monitor Application
After=network.target

[Service]
Type=simple
User=ec2-user
WorkingDirectory=/home/ec2-user/2025-12-05-java-demo/monitor-web
ExecStart=/usr/bin/java -jar /home/ec2-user/2025-12-05-java-demo/monitor-web/target/monitor-web-1.0.0-SNAPSHOT.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务:

```bash
# 重载systemd
sudo systemctl daemon-reload

# 启动服务
sudo systemctl start solar-monitor

# 查看状态
sudo systemctl status solar-monitor

# 开机自启动
sudo systemctl enable solar-monitor

# 查看日志
sudo journalctl -u solar-monitor -f
```

## 六、快速测试脚本

保存为 `deploy.sh`:

```bash
#!/bin/bash
set -e

echo "=== 安装Java 8 ==="
sudo dnf install -y java-1.8.0-amazon-corretto-devel

echo "=== 安装Maven ==="
sudo dnf install -y maven

echo "=== 验证安装 ==="
java -version
mvn -version

echo "=== 编译项目 ==="
cd ~/2025-12-05-java-demo
mvn clean package -DskipTests

echo "=== 启动应用 ==="
cd monitor-web
nohup mvn spring-boot:run > app.log 2>&1 &

echo "=== 等待应用启动 ==="
sleep 30

echo "=== 测试应用 ==="
PUBLIC_IP=$(curl -s http://169.254.169.254/latest/meta-data/public-ipv4)
echo "应用已启动,访问地址: http://${PUBLIC_IP}:8080"
echo "Swagger文档: http://${PUBLIC_IP}:8080/swagger-ui.html"
echo "H2控制台: http://${PUBLIC_IP}:8080/h2-console"

echo "=== 查看日志 ==="
tail -f monitor-web/app.log
```

执行:

```bash
chmod +x deploy.sh
./deploy.sh
```

## 七、常见问题

### 1. 端口被占用

```bash
# 查看8080端口占用
sudo lsof -i :8080
# 或
sudo netstat -tlnp | grep 8080

# 杀掉进程
sudo kill -9 <pid>
```

### 2. 内存不足

如果实例内存较小,可以限制JVM内存:

```bash
java -Xmx512m -Xms256m -jar monitor-web-1.0.0-SNAPSHOT.jar
```

### 3. 查看应用日志

```bash
# Maven运行方式
tail -f ~/2025-12-05-java-demo/monitor-web/app.log

# Systemd服务方式
sudo journalctl -u solar-monitor -f
```

### 4. Maven下载依赖很慢

配置阿里云Maven镜像:

```bash
mkdir -p ~/.m2
cat > ~/.m2/settings.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <name>Aliyun Maven</name>
      <url>https://maven.aliyun.com/repository/public</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
EOF
```

## 八、性能优化建议

### 推荐的EC2实例类型

- **开发测试**: t3.micro (1vCPU, 1GB) - 免费套餐
- **小规模演示**: t3.small (2vCPU, 2GB)
- **生产环境**: t3.medium (2vCPU, 4GB) 或更高

### JVM调优参数

```bash
java -Xmx1g -Xms512m \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar monitor-web-1.0.0-SNAPSHOT.jar
```

## 九、API测试示例

应用启动后测试:

```bash
# 获取所有设备列表
curl http://localhost:8080/api/devices

# 获取在线设备
curl http://localhost:8080/api/devices/online

# 获取特定设备
curl http://localhost:8080/api/devices/SP001

# 健康检查
curl http://localhost:8080/actuator/health
```

## 十、卸载清理

```bash
# 停止应用
sudo systemctl stop solar-monitor
sudo systemctl disable solar-monitor

# 删除服务文件
sudo rm /etc/systemd/system/solar-monitor.service
sudo systemctl daemon-reload

# 删除项目文件
rm -rf ~/2025-12-05-java-demo

# 卸载软件 (可选)
sudo dnf remove -y java-1.8.0-amazon-corretto-devel maven
```
