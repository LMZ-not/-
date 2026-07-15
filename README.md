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

## 系统架构

```mermaid
graph TD
    A[浏览器] --> B[Thymeleaf 模板引擎]
    B --> C[Spring Boot Controllers]
    C --> D[Service 业务层]
    D --> E[MyBatis Mapper]
    E --> F[(MySQL 8.0)]

    C --> G[LoginInterceptor<br/>Session 认证]
    C --> H[角色校验<br/>admin / user]
```

## 核心设计亮点

### 🔒 防超借机制（原子 UPDATE）

借阅不使用 `SELECT + UPDATE` 两步操作（存在并发竞态），而是将"检查+扣减"合并为一条原子 SQL：

```sql
UPDATE books SET available_copies = available_copies - 1
WHERE id = ? AND available_copies > 0
-- 受影响行数 = 0 → 库存不足
```

配合 `@Transactional` 保证借阅（减库存 + 创建记录）和归还（更新记录 + 恢复库存）的强一致性：

```java
@Transactional(rollbackFor = Exception.class)
public BorrowRecord borrow(Long userId, Long bookId) {
    int affected = bookMapper.decreaseAvailableCopies(bookId);  // 原子扣减
    if (affected == 0) throw new RuntimeException("库存不足");
    borrowMapper.insert(record);  // 创建借阅记录
    return record;
}
```

### 🛡️ 权限控制

| 机制 | 实现 |
|------|------|
| 登录认证 | `HandlerInterceptor#preHandle()` → Session 校验 → 未登录跳转 `/login` |
| 密码安全 | BCrypt 加密存储，`BCryptPasswordEncoder.matches()` 验证 |
| 角色控制 | Controller 层 `user.isAdmin()` 判断 → 普通用户无法访问管理接口 |
| 路径白名单 | `/login`, `/register`, `/css/**` 排除拦截 |

### 📊 数据库设计（3 表 + 索引）

- `users` — 用户表（`UNIQUE KEY(username)`）
- `books` — 图书表（`UNIQUE KEY(isbn)`，`total_copies` 总库存 / `available_copies` 可借数量分离）
- `borrow_records` — 借阅记录（`INDEX(user_id, book_id, status)` 加速查询）

## 页面截图

> 💡 启动项目后截图替换以下占位，提升简历效果

| 登录页 | 图书列表 | 我的借阅 |
|--------|----------|----------|
| 登录表单 + 注册入口 | 搜索框 + 库存状态 + 借阅按钮 | 借阅历史 + 归还操作 |
