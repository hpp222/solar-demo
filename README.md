# Solar Monitor Demo - Java 21 SpringBoot 项目

这是一个基于Java 21和SpringBoot 3.2的阳台光伏储能监控平台演示项目。

## 项目特点

- ✅ **Java 21 + SpringBoot 3.2** - 现代化技术栈
- ✅ **多模块父子工程** - 真实项目结构(common/service/web)
- ✅ **内嵌H2数据库** - 无需安装MySQL,开箱即用
- ✅ **完整的REST API** - 包含SpringDoc OpenAPI 3文档
- ✅ **一键启动** - `mvn spring-boot:run` 即可运行
- ✅ **已从 Java 8 成功升级** - 参见 RUNTIME_TEST_REPORT.md

## 项目结构

```
.
├── pom.xml                  # 父POM - 定义依赖版本
├── monitor-common/          # 公共模块 - 实体类、工具类
├── monitor-service/         # 服务模块 - 业务逻辑、数据访问
├── monitor-web/             # Web模块 - REST API、配置
│   ├── src/main/resources/
│   │   ├── application.yml  # H2数据库配置
│   │   ├── schema.sql       # 表结构
│   │   └── data.sql         # 示例数据
│   └── pom.xml
├── H2_SETUP.md              # H2数据库配置说明
└── DEPLOY_AL2023.md         # Amazon Linux 2023部署指南
```

## 快速开始

### 前置要求

- Java 21 (Amazon Corretto 21 或 OpenJDK 21)
- Maven 3.8+

### 本地运行

```bash
# 克隆项目
cd 2025-12-05-java-demo

# 编译打包
mvn clean package -DskipTests

# 启动应用
cd monitor-web
mvn spring-boot:run
```

访问:
- API: http://localhost:8080
- SpringDoc UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs
- H2控制台: http://localhost:8080/h2-console

### Amazon Linux 2023 部署

详见 [DEPLOY_AL2023.md](DEPLOY_AL2023.md)

快速部署命令:

```bash
# 安装依赖
sudo dnf install -y java-21-amazon-corretto-devel maven

# 运行应用
mvn clean package -DskipTests
cd monitor-web
mvn spring-boot:run
```

## 业务场景

模拟一个阳台光伏储能监控平台,监控以下设备:

- **太阳能板 (Solar Panel)** - 发电设备
- **储能电池 (Battery)** - 储能设备
- **逆变器 (Inverter)** - 转换设备

### 示例数据

系统预装7个设备:
- 3个太阳能板: SP001, SP002, SP003
- 2个储能电池: BT001, BT002
- 2个逆变器: IV001, IV002

### API示例

```bash
# 获取所有设备
curl http://localhost:8080/api/devices

# 获取在线设备
curl http://localhost:8080/api/devices/online

# 获取特定设备
curl http://localhost:8080/api/devices/SP001

# 更新设备状态
curl -X PUT http://localhost:8080/api/devices/SP001/status \
  -H "Content-Type: application/json" \
  -d '{"status": "ONLINE", "currentPower": 6.5}'
```

## 适用于演示的升级场景

### 1. 依赖包升级后方法过期

**问题示例**:
- Guava 23.0 → 32.x: `com.google.common.base.Objects` 已弃用
- Commons Lang3 3.8 → 3.14: 某些方法签名变化

**代码位置**: `monitor-common/src/main/java/com/solar/monitor/common/util/`

### 2. 不同版本依赖的参数兼容性

**问题示例**:
- Jackson 2.11 → 2.15+: 日期序列化行为变化
- MyBatis参数绑定方式变化

**代码位置**: `monitor-service/src/main/java/`

### 3. JDK 21 + SpringBoot 3.x 语法调用报错

**升级路径**:
```
Java 8 + SpringBoot 2.3
  ↓
Java 17 + SpringBoot 3.0 (中间版本)
  ↓
Java 21 + SpringBoot 3.2+
```

**主要变化**:
- javax.* → jakarta.*
- Spring Boot配置属性变化
- Hibernate Validator变化
- Tomcat配置属性变化

## 使用 Amazon Q Developer 升级

### 推荐流程

1. **环境准备**
   ```bash
   # 安装Amazon Q Developer CLI
   # 配置AWS凭证
   ```

2. **分析项目**
   ```bash
   q analyze --type java-upgrade --from java8 --to java21
   ```

3. **生成升级计划**
   ```bash
   q upgrade plan
   ```

4. **执行升级**
   ```bash
   q upgrade apply --step-by-step
   ```

5. **测试验证**
   ```bash
   mvn clean test
   mvn spring-boot:run
   ```

### 升级要点

- ✅ 先升级到Java 11 + SpringBoot 2.7 (过渡版本)
- ✅ 再升级到Java 17 + SpringBoot 3.0
- ✅ 最后升级到Java 21 + SpringBoot 3.2+
- ✅ 每步都要充分测试

## H2数据库说明

项目使用H2内嵌数据库,特点:

- **内存模式**: 数据存储在内存,应用重启后重新初始化
- **MySQL兼容**: 配置了MySQL兼容模式
- **Web控制台**: 可视化管理数据

**访问H2控制台**:
1. 浏览器打开: http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:mem:solar_monitor`
3. 用户名: `sa`
4. 密码: (留空)

## 故障排查

### Maven依赖下载慢

配置阿里云镜像:

```bash
mkdir -p ~/.m2
cat > ~/.m2/settings.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <url>https://maven.aliyun.com/repository/public</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
EOF
```

### 端口被占用

```bash
# 查看占用
lsof -i :8080

# 更改端口 (修改application.yml)
server:
  port: 8081
```

### 日志级别调整

修改 `application.yml`:

```yaml
logging:
  level:
    com.solar.monitor: DEBUG  # 改为INFO或ERROR
```

## 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 现代 LTS 版本 |
| SpringBoot | 3.2.1 | 最新稳定版 |
| MyBatis | 3.0.3 | Spring Boot 3 兼容 |
| Guava | 33.0.0-jre | 最新版本 |
| Jackson | 2.16.1 | 支持 java.time |
| Lombok | 1.18.30 | Java 21 支持 |
| SpringDoc | 2.3.0 | OpenAPI 3 文档 |
| H2 Database | 2.2.224 | 内嵌数据库 |

## 许可证

本项目仅用于教学和演示目的。

## 联系方式

如有问题,请联系AWS解决方案架构师团队。
