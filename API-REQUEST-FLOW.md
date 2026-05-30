# 前端 API 请求到后端的完整链路

## 总体流程

```
浏览器 (localhost:5173)
    │  axios.get('/api/desserts')
    ▼
Vite Dev Server (本地代理)
    │  转发 /api → localhost:8080
    ▼
Spring Boot (localhost:8080)
    │
    ├── ① CORS 校验 (CorsConfig)
    ├── ② Security 过滤链 (SecurityConfig)
    ├── ③ JWT 认证 (JwtAuthenticationFilter)
    └── ④ Controller 处理请求
```

---

## 第一步：前端发起请求

Axios 实例（[axios.js](frontend/src/api/axios.js)）配置了 `baseURL: '/api'`，并自动在请求头中携带 JWT Token：

```js
const instance = axios.create({
  baseURL: '/api',       // 所有请求统一前缀
  timeout: 10000
})

// 请求拦截器：自动附加 JWT
instance.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
```

各 API 模块调用示例：
- `auth.js` 调用 `axios.post('/auth/login')` → 实际请求 `/api/auth/login`
- `dessert.js` 调用 `axios.get('/desserts')` → 实际请求 `/api/desserts`

---

## 第二步：Vite 代理转发

Vite 开发服务器（[vite.config.js](frontend/vite.config.js)）将匹配的路径代理到后端：

```js
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    },
    '/uploads': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

| 前端请求路径 | 代理转发到 |
|-------------|-----------|
| `/api/**` | `http://localhost:8080/api/**` |
| `/uploads/**` | `http://localhost:8080/uploads/**` |

---

## 第三步：后端接收与处理链

请求到达 Spring Boot（8080 端口）后，依次经过以下处理：

### 3.1 CORS 校验

[CorsConfig.java](backend/src/main/java/com/dessert/config/CorsConfig.java) 允许来自前端开发服务器的跨域请求：

```java
registry.addMapping("/api/**")
        .allowedOrigins("http://localhost:5173")  // 只允许前端地址
        .allowedMethods("GET", "POST", "PUT", "DELETE")
        .allowCredentials(true);
```

### 3.2 Security 过滤链

[SecurityConfig.java](backend/src/main/java/com/dessert/config/SecurityConfig.java) 配置了无状态的 JWT 认证模式：

```java
http
    .csrf(csrf -> csrf.disable())          // 前后端分离，关闭 CSRF
    .sessionManagement(session -> session
        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // 无会话模式
    .authorizeHttpRequests(auth -> auth
        // 以下路径无需登录
        .requestMatchers("/api/auth/**", "/api/upload/**", "/uploads/**").permitAll()
        // 其他所有路径需要认证
        .anyRequest().authenticated()
    );
```

| URL 路径 | 是否需要登录 |
|----------|-------------|
| `/api/auth/login` | 否（公开） |
| `/api/auth/register` | 否（公开） |
| `/api/upload/**` | 否（公开） |
| `/uploads/**` | 否（公开，静态文件） |
| `/api/desserts/**` | 是 |
| `/api/categories/**` | 是 |
| `/api/user/**` | 是 |
| `/api/admin/**` | 是 |

### 3.3 JWT 认证过滤器

[JwtAuthenticationFilter](backend/src/main/java/com/dessert/config/JwtAuthenticationFilter.java) 在 `UsernamePasswordAuthenticationFilter` 之前执行：

1. 从请求头提取 `Authorization: Bearer <token>`
2. 使用 [JwtUtils](backend/src/main/java/com/dessert/util/JwtUtils.java) 验证 Token（HS512 签名，24 小时有效期）
3. 解析出用户名，通过 [CustomUserDetailsService](backend/src/main/java/com/dessert/service/CustomUserDetailsService.java) 查询用户
4. 将认证信息存入 `SecurityContextHolder`，后续 Controller 可通过 `@AuthenticationPrincipal` 或 Security 上下文获取当前用户

### 3.4 Controller 处理请求

认证通过后，Spring MVC 根据 URL 路由到对应 Controller：

| 请求路径 | Controller | 方法示例 |
|----------|-----------|---------|
| `POST /api/auth/login` | `AuthController` | `authenticateUser()` |
| `POST /api/auth/register` | `AuthController` | `registerUser()` |
| `GET /api/desserts` | `DessertController` | `getAllDesserts()` |
| `POST /api/desserts` | `DessertController` | `createDessert()` |
| `PUT /api/desserts/{id}` | `DessertController` | `updateDessert()` |
| `DELETE /api/desserts/{id}` | `DessertController` | `deleteDessert()` |
| `GET /api/categories` | `CategoryController` | `getAllCategories()` |
| `POST /api/categories` | `CategoryController` | `createCategory()` |
| `PUT /api/categories/{id}` | `CategoryController` | `updateCategory()` |
| `DELETE /api/categories/{id}` | `CategoryController` | `deleteCategory()` |
| `GET /api/user/info` | `UserController` | `getUserInfo()` |
| `POST /api/user/change-password` | `UserController` | `changePassword()` |
| `PUT /api/admin/set-admin/{userId}` | `AdminController` | `setAdmin()` |
| `POST /api/upload` | `FileUploadController` | `uploadFile()` |

---

## 第四步：静态资源访问

[WebMvcConfig.java](backend/src/main/java/com/dessert/config/WebMvcConfig.java) 将 `/uploads/**` URL 映射到本地文件系统：

```java
registry.addResourceHandler("/uploads/**")
        .addResourceLocations("file:uploads/");
```

上传的图片文件（如 `uploads/abc.jpg`）可直接通过 `http://localhost:8080/uploads/abc.jpg` 访问。

---

## 完整请求示例

以"获取甜品列表"为例，一个完整的请求链路：

```
1. 浏览器 (Vue)
   axios.get('/desserts')
   → 请求 URL: /api/desserts
   → 请求头: Authorization: Bearer eyJhbGciOi...

2. Vite 代理 (5173)
   → 转发到 http://localhost:8080/api/desserts

3. Spring Boot (8080)
   → CorsConfig: 校验来源 localhost:5173 ✓
   → SecurityConfig: /api/desserts 需要认证 ✓
   → JwtAuthenticationFilter: 提取并验证 Token ✓
   → SecurityContextHolder: 设置当前用户角色 ✓
   → DessertController.getAllDesserts()
   → DessertService → DessertRepository → MySQL
   → 返回 JSON: [{id:1, name:"提拉米苏", ...}]

4. 浏览器 (Vue)
   → 收到 JSON 数据 → 渲染页面
```
