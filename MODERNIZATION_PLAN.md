# Java 8 → Java 21 现代化计划
## Solar Monitor Demo 项目

**创建时间:** 2025-12-06  
**状态:** 草案 - 等待审批  
**升级策略:** 直接从 Java 8 升级到 Java 21（单步升级）

---

## 项目概况

### 当前状态
- **Java 版本:** 1.8
- **Spring Boot 版本:** 2.3.12.RELEASE
- **项目结构:** 3模块 Maven 父子工程
- **代码规模:** 13个Java文件，约931行代码
- **Git状态:** main分支，工作区干净
- **测试覆盖率:** 0%（无测试文件）

### 目标状态
- **Java 版本:** 21
- **Spring Boot 版本:** 3.2.x
- **包命名空间:** javax.* → jakarta.*
- **API文档:** Swagger 2 → SpringDoc OpenAPI 3

### 项目模块
```
solar-monitor-parent
├── monitor-common    (6个文件: 工具类、模型、异常)
├── monitor-service   (2个文件: 服务层、MyBatis映射器)
└── monitor-web       (5个文件: REST控制器、配置、主应用)
```

---

## 关键依赖升级映射

| 组件 | Java 8 版本 | Java 21 版本 | 主要变化 |
|------|------------|-------------|---------|
| Spring Boot | 2.3.12 | 3.2.x | javax→jakarta, 配置属性变化 |
| Guava | 23.0 | 33.0.0 | Objects类弃用 |
| Commons Lang3 | 3.8.1 | 3.14.0 | 方法签名变化 |
| Jackson | 2.11.4 | 2.16.x | 日期序列化行为 |
| MyBatis | 2.1.4 | 3.0.3 | Spring Boot 3兼容 |
| Lombok | 1.18.12 | 1.18.30 | Java 21支持 |
| H2 Database | 1.4.200 | 2.2.224 | SQL兼容性 |
| Swagger 2 | 2.9.2 | SpringDoc 2.3.0 | 完全重写 |

---

## 已识别的升级问题

### 1. Guava 弃用方法 (monitor-common/utils/StringUtils.java)
```java
// 问题代码
import com.google.common.base.Objects;  // 已弃用
import com.google.common.base.Strings;

// 需要迁移到
import java.util.Objects;
```

### 2. Date API 弃用 (monitor-common/utils/DateUtils.java)
```java
// 问题代码
@SuppressWarnings("deprecation")
newDate.setDate(newDate.getDate() + days);  // Date.setDate() 已弃用

// 需要迁移到 java.time API
```

### 3. javax.* → jakarta.* (所有模块)
- `javax.annotation.PostConstruct` → `jakarta.annotation.PostConstruct`
- `javax.validation.*` → `jakarta.validation.*`
- `javax.servlet.*` → `jakarta.servlet.*`

### 4. Swagger 2 → SpringDoc (monitor-web/config/SwaggerConfig.java)
- 完全不同的API和注解
- `@EnableSwagger2` → `@OpenAPIDefinition`
- `@Api` → `@Tag`
- `@ApiOperation` → `@Operation`

### 5. MyBatis 参数绑定
- Spring Boot 3 下参数绑定方式可能变化

---

## 升级阶段

## 阶段 1: 环境准备与分支策略

**状态:** ❌ 未开始  
**分支:** `feature/java21-upgrade`  
**预计时间:** 1小时

### 任务清单:
- [ ] 创建升级分支: `git checkout -b feature/java21-upgrade`
- [ ] 安装 Java 21 (Amazon Corretto 21)
- [ ] 验证 Maven 版本 (需要 3.8.1+)
- [ ] 备份当前工作状态: `git tag v1.0.0-java8-baseline`
- [ ] 创建进度跟踪文件: `UPGRADE_PROGRESS.md`

### 验证命令:
```bash
java -version  # 应显示 Java 21
mvn -version   # 应显示 Maven 3.8+
git tag        # 应看到 v1.0.0-java8-baseline
```

### 交付物:
- [ ] Java 21 已安装
- [ ] 升级分支已创建
- [ ] 基线标签已创建
- [ ] 进度跟踪文件已创建

---

## 阶段 2: 父 POM 升级

**状态:** ❌ 未开始  
**文件:** `pom.xml`  
**预计时间:** 2-3小时  
**依赖:** 阶段 1

### 任务清单:
- [ ] 更新 Java 版本属性
  ```xml
  <maven.compiler.source>21</maven.compiler.source>
  <maven.compiler.target>21</maven.compiler.target>
  <java.version>21</java.version>
  ```
- [ ] 升级 Spring Boot 版本
  ```xml
  <spring-boot.version>3.2.1</spring-boot.version>
  ```
- [ ] 升级所有依赖版本
  - [ ] Guava: 23.0 → 33.0.0
  - [ ] Commons Lang3: 3.8.1 → 3.14.0
  - [ ] Jackson: 2.11.4 → 2.16.1
  - [ ] H2: 1.4.200 → 2.2.224
  - [ ] MyBatis: 2.1.4 → 3.0.3
  - [ ] Lombok: 1.18.12 → 1.18.30
- [ ] 移除 Swagger 2 依赖
- [ ] 添加 SpringDoc OpenAPI 依赖
  ```xml
  <springdoc.version>2.3.0</springdoc.version>
  ```
- [ ] 更新 Maven 编译器插件版本
  ```xml
  <maven-compiler-plugin.version>3.11.0</maven-compiler-plugin.version>
  ```

### 验证命令:
```bash
mvn clean compile -DskipTests
# 预期: 编译失败，但能看到依赖下载
```

### 交付物:
- [ ] `pom.xml` 已更新
- [ ] 所有依赖版本已升级
- [ ] 提交: `git commit -m "chore: upgrade parent POM to Java 21 and Spring Boot 3.2"`

---

## 阶段 3: monitor-common 模块代码迁移

**状态:** ❌ 未开始  
**模块:** `monitor-common`  
**预计时间:** 4-5小时  
**依赖:** 阶段 2

### 3.1 修复 StringUtils.java

**文件:** `monitor-common/src/main/java/com/solar/monitor/common/utils/StringUtils.java`

- [ ] 移除 Guava 的 `com.google.common.base.Objects` 导入
- [ ] 保留 Guava 的 `Strings`, `Joiner`, `Splitter`（这些未弃用）
- [ ] 验证所有方法仍然工作

### 3.2 修复 DateUtils.java

**文件:** `monitor-common/src/main/java/com/solar/monitor/common/utils/DateUtils.java`

- [ ] 迁移到 `java.time` API
- [ ] 替换 `Date` 为 `LocalDateTime` / `Instant`
- [ ] 替换 `SimpleDateFormat` 为 `DateTimeFormatter`
- [ ] 重写 `addDays()` 方法使用 `LocalDateTime.plusDays()`
- [ ] 更新所有调用方

**重构示例:**
```java
// 旧代码
public static Date addDays(Date date, int days) {
    Date newDate = new Date(date.getTime());
    newDate.setDate(newDate.getDate() + days);
    return newDate;
}

// 新代码
public static LocalDateTime addDays(LocalDateTime dateTime, int days) {
    return dateTime.plusDays(days);
}
```

### 3.3 修复 JsonUtils.java

**文件:** `monitor-common/src/main/java/com/solar/monitor/common/utils/JsonUtils.java`

- [ ] 配置 ObjectMapper 支持 Java 8+ 日期类型
  ```java
  objectMapper.registerModule(new JavaTimeModule());
  ```
- [ ] 验证 JSON 序列化/反序列化

### 3.4 更新 Device.java

**文件:** `monitor-common/src/main/java/com/solar/monitor/common/model/Device.java`

- [ ] 将 `Date` 类型字段改为 `LocalDateTime`
  ```java
  private LocalDateTime installDate;
  private LocalDateTime lastUpdateTime;
  ```
- [ ] 验证 Lombok 注解兼容性

### 3.5 更新 javax → jakarta

- [ ] 搜索所有 `javax.validation.*` 导入
- [ ] 替换为 `jakarta.validation.*`
- [ ] 验证注解: `@NotNull`, `@Valid`, `@NotBlank` 等

### 验证命令:
```bash
cd monitor-common
mvn clean compile
# 预期: 编译成功
```

### 交付物:
- [ ] 4个工具类已迁移
- [ ] 所有 javax 导入已替换
- [ ] 编译成功
- [ ] 提交: `git commit -m "refactor(common): migrate to Java 21 and jakarta namespace"`

---

## 阶段 4: monitor-service 模块代码迁移

**状态:** ❌ 未开始  
**模块:** `monitor-service`  
**预计时间:** 3-4小时  
**依赖:** 阶段 3

### 4.1 修复 DeviceService.java

**文件:** `monitor-service/src/main/java/com/solar/monitor/service/service/DeviceService.java`

- [ ] 更新 `javax.annotation.PostConstruct` → `jakarta.annotation.PostConstruct`
- [ ] 验证 Guava Cache API 兼容性
- [ ] 更新 `DateUtils` 调用（从 Date 改为 LocalDateTime）
- [ ] 验证 `Lists.newArrayList()` 仍然可用

### 4.2 更新 DeviceMapper.java

**文件:** `monitor-service/src/main/java/com/solar/monitor/service/mapper/DeviceMapper.java`

- [ ] 验证 MyBatis 3.0.3 注解兼容性
- [ ] 检查 SQL 映射文件（如果有）
- [ ] 验证参数绑定方式

### 4.3 更新 application.yml

**文件:** `monitor-service/src/main/resources/application.yml`

- [ ] 更新 MyBatis 配置属性（如果有 Spring Boot 3 变化）

### 验证命令:
```bash
cd monitor-service
mvn clean compile
# 预期: 编译成功
```

### 交付物:
- [ ] DeviceService 已迁移
- [ ] MyBatis 映射器已验证
- [ ] 编译成功
- [ ] 提交: `git commit -m "refactor(service): migrate to Java 21 and jakarta namespace"`

---

## 阶段 5: monitor-web 模块代码迁移

**状态:** ❌ 未开始  
**模块:** `monitor-web`  
**预计时间:** 5-6小时  
**依赖:** 阶段 4

### 5.1 修复 DeviceController.java

**文件:** `monitor-web/src/main/java/com/solar/monitor/web/controller/DeviceController.java`

- [ ] 替换 Swagger 2 注解为 SpringDoc 注解
  - `@Api` → `@Tag`
  - `@ApiOperation` → `@Operation`
  - `@ApiParam` → `@Parameter`
- [ ] 更新 `javax.validation.*` → `jakarta.validation.*`
- [ ] 验证 `@Valid`, `@NotNull` 注解

**注解迁移示例:**
```java
// 旧代码
@Api(tags = "Device Management")
@ApiOperation("Get all devices")

// 新代码
@Tag(name = "Device Management")
@Operation(summary = "Get all devices")
```

### 5.2 重写 SwaggerConfig.java → OpenApiConfig.java

**文件:** `monitor-web/src/main/java/com/solar/monitor/web/config/SwaggerConfig.java`

- [ ] 删除旧的 SwaggerConfig.java
- [ ] 创建新的 OpenApiConfig.java
- [ ] 使用 SpringDoc 配置

**新配置示例:**
```java
@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Solar Monitor API")
                .version("1.0.0")
                .description("API documentation for Solar Panel Monitoring System"));
    }
}
```

### 5.3 更新 GlobalExceptionHandler.java

**文件:** `monitor-web/src/main/java/com/solar/monitor/web/config/GlobalExceptionHandler.java`

- [ ] 更新 `javax.servlet.*` → `jakarta.servlet.*`（如果使用）
- [ ] 验证异常处理逻辑

### 5.4 更新 MonitorApplication.java

**文件:** `monitor-web/src/main/java/com/solar/monitor/web/MonitorApplication.java`

- [ ] 验证 Spring Boot 3 主类兼容性
- [ ] 移除 `@EnableSwagger2` 注解（如果有）

### 5.5 更新 application.yml

**文件:** `monitor-web/src/main/resources/application.yml`

- [ ] 更新 Spring Boot 3 配置属性
- [ ] 更新 H2 控制台配置
  ```yaml
  spring:
    h2:
      console:
        enabled: true
        path: /h2-console
  ```
- [ ] 更新 SpringDoc 配置
  ```yaml
  springdoc:
    api-docs:
      path: /v3/api-docs
    swagger-ui:
      path: /swagger-ui.html
  ```

### 5.6 更新 schema.sql 和 data.sql

**文件:** `monitor-web/src/main/resources/schema.sql`, `data.sql`

- [ ] 验证 H2 2.x SQL 兼容性
- [ ] 测试数据库初始化

### 验证命令:
```bash
cd monitor-web
mvn clean compile
# 预期: 编译成功
```

### 交付物:
- [ ] 所有控制器已迁移
- [ ] Swagger 2 已替换为 SpringDoc
- [ ] 配置文件已更新
- [ ] 编译成功
- [ ] 提交: `git commit -m "refactor(web): migrate to Java 21, jakarta, and SpringDoc"`

---

## 阶段 6: 完整构建与验证

**状态:** ❌ 未开始  
**预计时间:** 2-3小时  
**依赖:** 阶段 5

### 任务清单:
- [ ] 在项目根目录执行完整构建
  ```bash
  mvn clean package -DskipTests
  ```
- [ ] 解决所有编译错误
- [ ] 验证 JAR 文件生成
- [ ] 检查依赖冲突
  ```bash
  mvn dependency:tree
  ```

### 验证命令:
```bash
mvn clean package -DskipTests
ls -lh monitor-web/target/*.jar
# 预期: 看到 monitor-web-1.0.0-SNAPSHOT.jar
```

### 交付物:
- [ ] 所有模块编译成功
- [ ] JAR 文件已生成
- [ ] 无依赖冲突
- [ ] 提交: `git commit -m "build: successful Java 21 compilation"`

---

## 阶段 7: 运行时测试

**状态:** ❌ 未开始  
**预计时间:** 3-4小时  
**依赖:** 阶段 6

### 7.1 启动应用

- [ ] 启动 Spring Boot 应用
  ```bash
  cd monitor-web
  mvn spring-boot:run
  ```
- [ ] 验证应用启动成功
- [ ] 检查启动日志无错误

### 7.2 验证 H2 数据库

- [ ] 访问 H2 控制台: http://localhost:8080/h2-console
- [ ] 连接数据库
  - JDBC URL: `jdbc:h2:mem:solar_monitor`
  - 用户名: `sa`
  - 密码: (空)
- [ ] 验证表结构已创建
- [ ] 验证示例数据已加载

### 7.3 验证 REST API

- [ ] 测试所有 API 端点
  ```bash
  # 获取所有设备
  curl http://localhost:8080/api/devices
  
  # 获取在线设备
  curl http://localhost:8080/api/devices/online
  
  # 获取特定设备
  curl http://localhost:8080/api/devices/device/SP001
  
  # 获取统计信息
  curl http://localhost:8080/api/devices/statistics
  ```
- [ ] 验证响应格式正确
- [ ] 验证数据正确

### 7.4 验证 API 文档

- [ ] 访问 SpringDoc UI: http://localhost:8080/swagger-ui.html
- [ ] 验证所有端点已列出
- [ ] 验证 API 描述正确
- [ ] 测试 "Try it out" 功能

### 7.5 验证 Actuator

- [ ] 访问健康检查: http://localhost:8080/actuator/health
- [ ] 验证响应: `{"status":"UP"}`

### 验证清单:
- [ ] 应用启动无错误
- [ ] H2 数据库可访问
- [ ] 所有 REST API 正常工作
- [ ] SpringDoc UI 可访问
- [ ] Actuator 端点正常

### 交付物:
- [ ] 运行时验证报告
- [ ] API 测试结果截图
- [ ] 提交: `git commit -m "docs: add runtime verification results"`

---

## 阶段 8: 性能与兼容性验证

**状态:** ❌ 未开始  
**预计时间:** 2-3小时  
**依赖:** 阶段 7

### 任务清单:
- [ ] 验证 Guava Cache 性能
- [ ] 验证 Jackson 序列化性能
- [ ] 验证 MyBatis 查询性能
- [ ] 检查内存使用情况
- [ ] 检查启动时间
- [ ] 验证 Java 21 新特性可用性（可选）
  - Virtual Threads
  - Pattern Matching
  - Record Classes

### 性能基准:
- [ ] 启动时间: < 10秒
- [ ] API 响应时间: < 100ms
- [ ] 内存占用: < 512MB

### 交付物:
- [ ] 性能测试报告
- [ ] 提交: `git commit -m "docs: add performance benchmarks"`

---

## 阶段 9: 文档更新

**状态:** ❌ 未开始  
**预计时间:** 2小时  
**依赖:** 阶段 8

### 任务清单:
- [ ] 更新 README.md
  - [ ] 更新技术栈表格
  - [ ] 更新前置要求（Java 21）
  - [ ] 更新 Swagger URL 为 SpringDoc URL
  - [ ] 更新部署指南
- [ ] 更新 DEPLOY_AL2023.md
  - [ ] 更新 Java 安装命令（Corretto 21）
  - [ ] 更新 Maven 版本要求
- [ ] 创建 UPGRADE_NOTES.md
  - [ ] 记录所有重大变更
  - [ ] 记录 API 变化
  - [ ] 记录配置变化
- [ ] 更新 H2_SETUP.md（如果需要）

### 交付物:
- [ ] README.md 已更新
- [ ] DEPLOY_AL2023.md 已更新
- [ ] UPGRADE_NOTES.md 已创建
- [ ] 提交: `git commit -m "docs: update documentation for Java 21"`

---

## 阶段 10: 清理与合并

**状态:** ❌ 未开始  
**预计时间:** 1-2小时  
**依赖:** 阶段 9

### 任务清单:
- [ ] 清理临时文件和注释
- [ ] 移除未使用的导入
- [ ] 格式化代码
- [ ] 最终代码审查
- [ ] 创建升级完成标签
  ```bash
  git tag v2.0.0-java21
  ```
- [ ] 合并到 main 分支
  ```bash
  git checkout main
  git merge feature/java21-upgrade
  ```
- [ ] 推送到远程仓库
  ```bash
  git push origin main
  git push origin v2.0.0-java21
  ```

### 交付物:
- [ ] 代码已清理
- [ ] 标签已创建
- [ ] 已合并到 main
- [ ] 已推送到远程

---

## 进度跟踪

### 总体进度
- [ ] 阶段 1: 环境准备 (0/4 任务)
- [ ] 阶段 2: 父 POM 升级 (0/8 任务)
- [ ] 阶段 3: monitor-common 迁移 (0/5 子阶段)
- [ ] 阶段 4: monitor-service 迁移 (0/3 子阶段)
- [ ] 阶段 5: monitor-web 迁移 (0/6 子阶段)
- [ ] 阶段 6: 完整构建 (0/4 任务)
- [ ] 阶段 7: 运行时测试 (0/5 子阶段)
- [ ] 阶段 8: 性能验证 (0/6 任务)
- [ ] 阶段 9: 文档更新 (0/4 任务)
- [ ] 阶段 10: 清理合并 (0/6 任务)

**总计:** 0/10 阶段完成

### 预计总时间
- **最少:** 25 小时
- **最多:** 33 小时
- **平均:** 29 小时

---

## 风险与缓解措施

### 高风险项
1. **无测试覆盖**
   - 风险: 无法自动检测回归问题
   - 缓解: 详细的手动测试清单，每个 API 端点都要验证

2. **Date → LocalDateTime 迁移**
   - 风险: 日期处理逻辑可能出错
   - 缓解: 仔细验证所有日期相关功能

3. **Swagger → SpringDoc 迁移**
   - 风险: API 文档可能不完整
   - 缓解: 逐个端点验证文档

4. **H2 数据库版本跳跃**
   - 风险: SQL 兼容性问题
   - 缓解: 测试所有数据库操作

### 中风险项
1. **MyBatis 参数绑定变化**
   - 缓解: 测试所有 Mapper 方法

2. **Jackson 序列化行为变化**
   - 缓解: 验证 JSON 响应格式

3. **Guava Cache API 变化**
   - 缓解: 验证缓存功能

---

## 回滚计划

如果升级失败，可以快速回滚：

```bash
# 回滚到 Java 8 基线
git checkout v1.0.0-java8-baseline

# 或者放弃升级分支
git checkout main
git branch -D feature/java21-upgrade
```

---

## 成功标准

升级被认为成功当且仅当:

✅ 所有模块编译成功  
✅ 应用启动无错误  
✅ 所有 REST API 端点正常工作  
✅ H2 数据库正常工作  
✅ SpringDoc API 文档可访问  
✅ 所有手动测试通过  
✅ 性能指标在可接受范围内  
✅ 文档已更新  

---

## 附录

### A. 关键文件清单

**需要修改的文件 (18个):**
1. `pom.xml` (父POM)
2. `monitor-common/pom.xml`
3. `monitor-service/pom.xml`
4. `monitor-web/pom.xml`
5. `monitor-common/src/main/java/com/solar/monitor/common/utils/StringUtils.java`
6. `monitor-common/src/main/java/com/solar/monitor/common/utils/DateUtils.java`
7. `monitor-common/src/main/java/com/solar/monitor/common/utils/JsonUtils.java`
8. `monitor-common/src/main/java/com/solar/monitor/common/model/Device.java`
9. `monitor-service/src/main/java/com/solar/monitor/service/service/DeviceService.java`
10. `monitor-service/src/main/java/com/solar/monitor/service/mapper/DeviceMapper.java`
11. `monitor-web/src/main/java/com/solar/monitor/web/controller/DeviceController.java`
12. `monitor-web/src/main/java/com/solar/monitor/web/config/SwaggerConfig.java` (删除)
13. `monitor-web/src/main/java/com/solar/monitor/web/config/OpenApiConfig.java` (新建)
14. `monitor-web/src/main/java/com/solar/monitor/web/config/GlobalExceptionHandler.java`
15. `monitor-web/src/main/java/com/solar/monitor/web/MonitorApplication.java`
16. `monitor-web/src/main/resources/application.yml`
17. `README.md`
18. `DEPLOY_AL2023.md`

### B. 依赖版本参考

```xml
<!-- Java 21 + Spring Boot 3.2 推荐版本 -->
<java.version>21</java.version>
<spring-boot.version>3.2.1</spring-boot.version>
<guava.version>33.0.0-jre</guava.version>
<commons-lang3.version>3.14.0</commons-lang3.version>
<jackson.version>2.16.1</jackson.version>
<h2.version>2.2.224</h2.version>
<mybatis-spring-boot.version>3.0.3</mybatis-spring-boot.version>
<lombok.version>1.18.30</lombok.version>
<springdoc.version>2.3.0</springdoc.version>
```

### C. 有用的命令

```bash
# 检查依赖树
mvn dependency:tree

# 查找过时的依赖
mvn versions:display-dependency-updates

# 清理并重新构建
mvn clean install -DskipTests

# 运行应用
cd monitor-web && mvn spring-boot:run

# 查看有效 POM
mvn help:effective-pom

# 分析依赖
mvn dependency:analyze
```

---

**计划状态:** 等待审批  
**下一步:** 审查此计划，提出修改建议，批准后开始执行

