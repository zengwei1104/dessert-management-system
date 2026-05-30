# 甜点管理系统 (Dessert Management System)

一个基于 **Spring Boot + Vue 3** 的全栈甜品管理 Web 应用，提供管理员后台管理和普通用户浏览购物的双重界面。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2.5 |
| Java 版本 | JDK 21 |
| 构建工具 | Maven（含 Maven Wrapper） |
| 安全认证 | Spring Security + JWT (jjwt 0.12.5) |
| 数据库 | MySQL 8+ (Spring Data JPA / Hibernate) |
| 前端框架 | Vue 3（Composition API + `<script setup>`） |
| 前端构建 | Vite 5 |
| UI 组件库 | Element Plus 2.3.9 |
| HTTP 客户端 | Axios 1.5.0 |
| 前端路由 | Vue Router 4 |

---

## 项目结构

```
dessert-management-system/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/dessert/
│   │   ├── DessertApplication.java   # 应用入口
│   │   ├── config/                   # 配置类
│   │   │   ├── CorsConfig.java       # CORS 跨域配置
│   │   │   ├── DataInitializer.java  # 启动时创建默认管理员 admin/admin123
│   │   │   ├── JwtAuthenticationFilter.java  # JWT 认证过滤器
│   │   │   ├── SecurityConfig.java   # Spring Security 安全配置
│   │   │   └── WebMvcConfig.java     # 静态资源映射 (/uploads/**)
│   │   ├── controller/               # REST 控制器
│   │   │   ├── AuthController.java   # 登录/注册
│   │   │   ├── AdminController.java  # 管理员权限管理
│   │   │   ├── DessertController.java    # 甜品 CRUD
│   │   │   ├── CategoryController.java   # 分类 CRUD
│   │   │   ├── UserController.java       # 用户信息/修改密码
│   │   │   └── FileUploadController.java # 图片上传
│   │   ├── dto/                      # 数据传输对象
│   │   ├── entity/                   # JPA 实体
│   │   │   ├── Dessert.java          # 甜品：名称、描述、价格、分类、图片
│   │   │   ├── Category.java         # 分类：名称、描述
│   │   │   ├── User.java             # 用户：用户名、密码、角色
│   │   │   └── Role.java             # 角色枚举：ROLE_USER / ROLE_ADMIN
│   │   ├── repository/               # JPA 数据仓库
│   │   ├── service/                  # 业务服务层
│   │   └── util/
│   │       └── JwtUtils.java         # JWT 工具类（生成/验证）
│   └── src/main/resources/
│       └── application.properties    # 数据库、JPA、JWT 配置
├── frontend/                         # Vue 3 前端
│   ├── src/
│   │   ├── main.js                   # 应用入口（挂载 Vue + Element Plus + Router）
│   │   ├── App.vue                   # 根组件
│   │   ├── api/                      # API 请求模块
│   │   │   ├── axios.js              # Axios 实例（JWT 拦截器）
│   │   │   ├── auth.js               # 登录/注册
│   │   │   ├── category.js           # 分类 CRUD
│   │   │   ├── dessert.js            # 甜品 CRUD + 图片上传
│   │   │   └── user.js               # 用户信息/修改密码
│   │   ├── router/index.js           # 路由配置
│   │   ├── stores/cart.js            # 购物车状态（localStorage 持久化）
│   │   ├── views/                    # 页面组件
│   │   │   ├── Login.vue             # 登录页
│   │   │   ├── Register.vue          # 注册页
│   │   │   ├── Home.vue              # 主页（管理员/用户双视图）
│   │   │   └── Profile.vue           # 个人中心
│   │   └── components/               # 业务组件
│   │       ├── CategoryManager.vue   # 分类管理表格
│   │       └── DessertManager.vue    # 甜品管理表格（含图片上传）
│   └── vite.config.js                # Vite 配置（代理到后端 8080）
└── uploads/                          # 上传的图片文件
```

---

## 数据库模型

### users 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 主键 |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(255) | 密码（BCrypt 加密） |
| role | VARCHAR(20) | 角色：ROLE_USER 或 ROLE_ADMIN |
| created_at | DATETIME | 创建时间 |

### category 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 主键 |
| name | VARCHAR(100) | 分类名称 |
| description | VARCHAR(500) | 分类描述 |

### dessert 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT (PK) | 主键 |
| name | VARCHAR(100) | 甜品名称 |
| description | TEXT | 甜品描述 |
| price | DECIMAL(10,2) | 价格 |
| category_id | BIGINT | 关联分类 |
| image_url | VARCHAR(500) | 图片路径 |
| publish_time | DATETIME | 发布时间 |

---

## API 接口一览

### 认证
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | `/api/auth/login` | 公开 | 用户登录，返回 JWT |
| POST | `/api/auth/register` | 公开 | 用户注册 |

### 甜品
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/desserts` | 已认证 | 获取甜品列表 |
| POST | `/api/desserts` | 管理员 | 新增甜品 |
| PUT | `/api/desserts/{id}` | 管理员 | 修改甜品 |
| DELETE | `/api/desserts/{id}` | 管理员 | 删除甜品 |

### 分类
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/categories` | 已认证 | 获取分类列表 |
| POST | `/api/categories` | 管理员 | 新增分类 |
| PUT | `/api/categories/{id}` | 管理员 | 修改分类 |
| DELETE | `/api/categories/{id}` | 管理员 | 删除分类 |

### 用户
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/api/user/info` | 已认证 | 获取当前用户信息 |
| POST | `/api/user/change-password` | 已认证 | 修改密码 |
| PUT | `/api/admin/set-admin/{userId}` | 管理员 | 提升用户为管理员 |

### 文件
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | `/api/upload` | 公开 | 上传图片（JPG/PNG/GIF/WebP, ≤5MB） |

---

## 功能模块

### 1. 认证与授权
- 用户注册/登录，默认注册角色为普通用户
- JWT Token 认证（24 小时有效期，HS512 签名）
- 基于角色的访问控制：管理员（ROLE_ADMIN）和普通用户（ROLE_USER）
- 系统首次启动自动创建默认管理员账户：`admin` / `admin123`

### 2. 管理员功能
- **分类管理**：增删改查分类，支持搜索、分页、批量删除
- **甜品管理**：增删改查甜品，支持搜索筛选、分页、批量删除、图片上传预览
- **权限管理**：可将普通用户提升为管理员

### 3. 普通用户功能
- **甜品浏览**：以卡片网格展示甜品，支持按分类筛选和关键词搜索
- **购物车**：侧边栏抽屉式购物车，支持添加/移除/增减数量，数据持久化到 localStorage
- **个人中心**：查看账户信息，修改密码

---

## 环境搭建

### 前置条件
- **JDK 21** 或更高版本
- **Maven**（或使用项目自带的 `mvnw`）
- **Node.js 18** 或更高版本
- **MySQL 8** 或更高版本

### 数据库配置
1. 确保 MySQL 在本地 3306 端口运行
2. 默认连接信息：`root` / `root123456`
3. Spring Boot 启动时自动建库（`createDatabaseIfNotExist=true`）和建表（`ddl-auto=update`）

可根据需要修改 [application.properties](backend/src/main/resources/application.properties) 中的数据库连接信息。

### 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

后端运行在 `http://localhost:8080`。

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`，开发模式下 API 请求和上传文件请求会自动代理到后端 8080 端口。

### 访问系统

浏览器打开 `http://localhost:5173`，使用 `admin` / `admin123` 以管理员身份登录，或注册新账户以普通用户身份体验。
