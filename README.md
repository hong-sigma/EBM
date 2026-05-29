# EBM 企业级权限管理后台系统

前后端分离的 RBAC 权限管理系统。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.3、MyBatis-Plus、Sa-Token、MySQL、Redis、Knife4j、Hutool、EasyExcel |
| 前端 | Vue 3、TypeScript、Vite、Element Plus、Pinia、Vue Router |

## 功能模块

- **用户管理**：CRUD、启用/禁用、重置密码、Excel 导入导出
- **角色管理**：CRUD、菜单权限分配
- **菜单管理**：目录 / 菜单 / 按钮三级
- **文件管理**：本地上传、列表、删除
- **操作日志**：AOP 自动记录、查询、删除、清空
- **权限控制**：Sa-Token 接口鉴权、前端按钮级 `v-permission`、动态路由

## 数据库（5 张表）

- `sys_user` - 用户表
- `sys_role` - 角色表（`menu_ids` 存储菜单权限）
- `sys_user_role` - 用户角色关联
- `sys_menu` - 菜单表
- `sys_log` - 操作日志

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

### 2. 初始化数据库

```bash
mysql -u root -p < sql/init.sql
```

修改 `src/main/resources/application.yml` 中的数据库和 Redis 连接信息。

### 3. 启动后端

```bash
mvn spring-boot:run
```

- 服务地址：http://localhost:9191
- API 文档：http://localhost:9191/doc.html

### 4. 启动前端

```bash
cd ebm-admin
npm install
npm run dev
```

- 前端地址：http://localhost:5173

### 5. 默认账号

| 用户名 | 密码 |
|--------|------|
| admin | admin123 |

## 项目结构

```
EBM/
├── src/main/java/com/ebm/
│   ├── common/          # 通用模块（返回体、异常、注解、工具）
│   ├── config/          # 配置类
│   ├── controller/      # 控制器
│   ├── service/         # 服务层
│   ├── mapper/          # 数据访问
│   ├── entity/          # 实体
│   ├── dto/             # 请求参数
│   ├── vo/              # 响应对象
│   └── aspect/          # 切面（操作日志）
├── src/main/resources/
│   ├── application.yml
│   └── mapper/          # MyBatis XML
├── sql/init.sql
├── ebm-admin/           # Vue3 前端
└── pom.xml
```

## API 说明

| 模块 | 路径前缀 |
|------|----------|
| 认证 | `/auth` |
| 用户 | `/system/user` |
| 角色 | `/system/role` |
| 菜单 | `/system/menu` |
| 日志 | `/monitor/log` |
| 文件 | `/file` |

请求头携带 Token：`Authorization: Bearer {token}`
