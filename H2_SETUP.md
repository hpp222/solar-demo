# H2内嵌数据库配置说明

## 改造内容总结

已将项目从MySQL改造为H2内嵌数据库,**无需安装任何外部数据库组件**即可运行。

## 修改的文件

### 1. pom.xml (父POM)
- ✅ 移除了MySQL依赖
- ✅ 添加了H2数据库依赖 (版本 1.4.200)

### 2. monitor-web/src/main/resources/application.yml
- ✅ 数据库驱动改为 `org.h2.Driver`
- ✅ JDBC URL改为内存模式: `jdbc:h2:mem:solar_monitor`
- ✅ 启用了H2控制台,访问地址: `http://localhost:8080/h2-console`
- ✅ 配置了自动初始化脚本

### 3. 新增SQL初始化脚本
- ✅ `monitor-web/src/main/resources/schema.sql` - 表结构定义
- ✅ `monitor-web/src/main/resources/data.sql` - 示例数据(7条设备记录)

## 如何运行

在项目根目录执行:

```bash
cd monitor-web
mvn spring-boot:run
```

或者先编译再运行:

```bash
mvn clean package
cd monitor-web
mvn spring-boot:run
```

## 访问应用

- **API接口**: http://localhost:8080
- **Swagger文档**: http://localhost:8080/swagger-ui.html
- **H2数据库控制台**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:solar_monitor`
  - 用户名: `sa`
  - 密码: (留空)

## H2数据库特点

1. **无需安装**: H2是纯Java实现的内嵌数据库,随应用启动而启动
2. **兼容MySQL**: 配置了MySQL兼容模式,减少SQL语法差异
3. **内存模式**: 数据存储在内存中,应用重启后数据重新初始化(适合演示)
4. **可视化工具**: 内置Web控制台,可以直接查看和操作数据

## 适用场景

✅ **Java升级演示** - 无需外部依赖,快速启动演示
✅ **开发测试** - 轻量级,启动快速
✅ **CI/CD** - 无需配置数据库环境
✅ **培训教学** - 简化环境搭建

## 数据持久化(可选)

如需数据持久化到文件,修改 `application.yml` 中的URL:

```yaml
# 从内存模式
url: jdbc:h2:mem:solar_monitor

# 改为文件模式
url: jdbc:h2:file:./data/solar_monitor
```

## 切换回MySQL(如需要)

如果后续需要切换回MySQL,只需:

1. 恢复 pom.xml 中的 mysql-connector-java 依赖
2. 恢复 application.yml 中的MySQL配置
3. 注释掉 H2 相关配置

## 示例数据

应用启动后,数据库会自动初始化以下7个设备:

- 3个太阳能板 (Solar Panel): SP001, SP002, SP003
- 2个储能电池 (Battery): BT001, BT002
- 2个逆变器 (Inverter): IV001, IV002

状态分布: 5个ONLINE, 1个OFFLINE, 1个FAULT
