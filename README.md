# 📚 图书管理借阅系统

基于 Spring Boot + MyBatis + Thymeleaf 的图书管理借阅系统，支持图书 CRUD、借阅归还、用户认证与权限控制。

## 技术栈

- **后端**: Java 8 / Spring Boot 2.7.18 / MyBatis / Spring Security Crypto (BCrypt)
- **前端**: Thymeleaf + CSS
- **数据库**: MySQL 8.x
- **构建工具**: Maven

## 功能特性

- ✅ 用户注册/登录（BCrypt 加密）
- ✅ 管理员/用户双角色权限控制
- ✅ Spring 拦截器登录认证
- ✅ 图书 CRUD（增删改查 + 搜索）
- ✅ 借阅归还（事务保证 + 防超借原子更新）
- ✅ 库存自动管理（借阅递减，归还恢复）
- ✅ 借阅历史记录查询
- ✅ 响应式管理后台界面

## 快速开始

### 1. 环境要求

- JDK 1.8+
- MySQL 8.x
- Maven 3.6+

### 2. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

或在 MySQL 客户端中执行 `sql/init.sql` 脚本。

### 3. 修改数据库配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/library_db?...
    username: root        # 改为你的数据库用户名
    password: root        # 改为你的数据库密码
```

### 4. 启动项目

```bash
cd library-management
mvn spring-boot:run
```

### 5. 访问系统

打开浏览器访问: **http://localhost:8080**

### 6. 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## 项目结构

```
library-management/
├── sql/init.sql                    # 数据库初始化脚本
├── src/main/java/com/library/
│   ├── LibraryApplication.java     # 启动类
│   ├── config/WebConfig.java       # 拦截器配置
│   ├── interceptor/                # 登录拦截器
│   ├── controller/                 # 控制器层
│   ├── service/                    # 业务逻辑层
│   ├── mapper/                     # MyBatis 数据访问层
│   └── entity/                     # 实体类
└── src/main/resources/
    ├── application.yml             # 应用配置
    ├── mybatis/mapper/             # SQL 映射文件
    ├── static/css/                 # 样式文件
    └── templates/                  # Thymeleaf 页面模板
```

## 核心设计

### 防超借机制

借阅时使用 SQL 原子更新：

```sql
UPDATE books SET available_copies = available_copies - 1
WHERE id = ? AND available_copies > 0
```

通过 `@Transactional` 注解确保借阅（减库存+创建记录）和归还（更新记录+恢复库存）的数据一致性。

### 权限控制

- **Spring Interceptor**: 拦截所有请求，未登录重定向到登录页
- **角色校验**: Controller 层校验 `user.isAdmin()`，普通用户无法访问管理功能
- **BCrypt**: 密码加密存储，安全验证
