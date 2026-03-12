# 药材管理系统 (Medicine Management System)

一个基于 Spring Boot 3 + Vue 3 的现代化药材全流程管理系统，涵盖商户管理、药材信息管理、库存进销存及全链路质量追溯功能。

## 🛠 技术栈

### Frontend (前端)
- **Framework**: Vue 3 + Script Setup
- **Language**: TypeScript
- **UI Library**: Element Plus
- **Build Tool**: Vite
- **State/Router**: Vue Router

### Backend (后端)
- **Framework**: Spring Boot 3.x
- **ORM**: MyBatis-Plus
- **Database**: MySQL 8.0
- **Security**: Spring Security + JWT (Stateless Auth)
- **Build Tool**: Maven

## 🚀 快速启动 (Docker)

本系统支持一键容器化部署，无需本地配置 Java/Node 环境。

### 前置要求
- 确保已安装并运行 [Docker Desktop](https://www.docker.com/products/docker-desktop/)

### 启动步骤
1. 打开终端，进入项目根目录。
2. 执行以下命令构建并启动服务：
   ```bash
   docker compose up --build -d
   ```
   > 首次运行可能需要几分钟下载镜像和编译代码。

3. 等待所有容器启动（frontend, backend, db）。
4. **访问前端页面**：
   - 地址: [http://localhost:31137](http://localhost:31137)
   
5. **后端 API 地址** (供参考):
   - 地址: [http://localhost:18080/api/v1](http://localhost:18080/api/v1)

## 🧪 测试账号

系统预置了不同角色的测试账号，密码统一为 `123456`。

| 角色 | 用户名 | 密码 | 权限说明 |
| :--- | :--- | :--- | :--- |
| **超级管理员** | `admin` | `123456` | 拥有所有权限，可管理商户、审核入驻、管理所有药材 |
| **同仁堂管理员** | `trt_admin` | `123456` | 商户角色，仅管理同仁堂的药材与库存 |
| **云南白药管理员** | `ynyb_admin` | `123456` | 商户角色，仅管理云南白药的药材与库存 |
| **德仁堂管理员** | `drt_admin` | `123456` | 待审核商户，测试审核流程用 |

## 📸 功能介绍

### 1. 🔐 权限控制 (RBAC)
- 基于角色的访问控制，确保商户只能看到自己的数据。
- 实现了 Token 自动续期与过期自动登出机制。
- **商户隔离**：商户登录后无法访问“商户管理”板块，仅能操作归属自己的药材与库存。

### 2. 🏬 商户管理 (Admin Only)
- 商户入驻审核（通过/拒绝）。
- 商户信息编辑与删除（级联删除关联用户）。
- 状态可视化展示（已审核/待审核）。

### 3. 💊 药材基础信息管理
- 药材 CRUD 操作。
- **业务规则**：
  - 未审核通过的商户禁止新增药材。
  - 已关联库存的药材禁止修改关键信息（名称、产地）。
  - 已上架的药材禁止删除。

### 4. 📦 库存管理
- 药材入库与库存调整。
- **库存预警**：低于阈值自动红色高亮显示。
- **校验规则**：仅“审核通过”的药材可入库；库存数量不可为负。

### 5. 🔍 质量追溯 (Traceability)
- 全生命周期追踪：种植 -> 采收 -> 加工 -> 检测 -> 入库 -> 销售。
- 自动生成追溯编码（Trace No.）。
- 可视化时间轴展示流转记录。

---

## 🔧 联调排查指南

在开发或部署过程中遇到问题，请参考以下常见解决方案。

### 1. 跨域问题 (CORS) / 接口 404
- **现象**: 前端请求报错 `Network Error` 或 `404 Not Found`。
- **原因**: 
  - 本地开发 (`npm run dev`) 未配置 Vite Proxy。
  - Docker 部署时 Nginx 配置未正确转发 `/api`。
- **解决**:
  - **本地开发**: 检查 `frontend/vite.config.ts` 中的 `server.proxy` 配置。
  - **Docker**: 检查 `frontend/nginx.conf` 是否包含 `location /api/ { proxy_pass ... }`。

### 2. Token 失效 / 401 Unauthorized
- **现象**: 页面频繁弹出“登录过期”或接口返回 401。
- **原因**: Token 过期（默认 24 小时）或后端密钥变更。
- **解决**: 
  - 点击退出登录，清除 LocalStorage 后重新登录。
  - 检查 `frontend/src/utils/request.ts` 中的拦截器逻辑。

### 3. 数据库连接失败
- **现象**: 后端容器启动失败，日志显示 `Connection refused`。
- **原因**: MySQL 容器尚未完全初始化，后端即尝试连接。
- **解决**: 
  - Docker Compose 已配置 `depends_on`，但若 MySQL 初始化慢，需手动重启后端：
    ```bash
    docker restart medicine_backend
    ```
  - 检查 JDBC URL 是否包含 `allowPublicKeyRetrieval=true` (MySQL 8.0 必需)。

### 4. 中文乱码
- **现象**: 数据库插入的中文显示为 `???`。
- **原因**: MySQL 字符集未设置为 UTF-8。
- **解决**: 
  - 检查 `docker-compose.yml` 中 db 服务的 command: `--character-set-server=utf8mb4`。
  - 首次启动前需清空旧的 Docker Volume 数据。

### 5. 权限异常
- **现象**: 商户能看到不该看的菜单，或管理员无法操作。
- **解决**:
  - 检查 `Layout.vue` 中的菜单 `v-if` 判断逻辑。
  - 检查后端 Controller 方法上的 `@PreAuthorize` 注解。

### 6. 参数不匹配 / 400 Bad Request
- **现象**: 接口返回 400，提示中文错误（如“库存数量不可为负”“商户未审核通过”“追溯编号已存在”）。
- **原因**: 前端字段名/类型/格式与后端校验不一致；时间格式不符。
- **解决**:
  - 对照前端表单规则与后端 JSR380 注解（必填、最小值、正则等）。
  - 时间字段统一使用 `yyyy-MM-dd HH:mm:ss`，确保 `value-format` 与后端一致。
  - 检查请求体/查询参数是否命名正确（大小写一致）。

### 7. 接口基础 URL / 代理配置
- **现象**: 请求 404 或跨域失败，基础地址不一致。
- **解决**:
  - 前端使用统一 `/api` 前缀并通过 Nginx 反向代理到后端。
  - 如需直连后端，调整 `frontend/src/utils/request.ts` 的 `baseURL` 与环境变量。

## 🈶 中文化规范

- 所有界面文本（按钮、标签、弹窗、表单、错误提示）必须为简体中文
- 统一中文提示：
  - 登录失败：提示“用户名不存在/密码错误”
  - Token 失效：提示“登录过期，请重新登录”
  - 权限不足：提示“权限不足”
  - 网络异常：提示“网络错误”
- 相关文件：
  - 全局拦截器与中文提示：[frontend/src/utils/request.ts](frontend/src/utils/request.ts)
  - Element Plus 中文本地化：[frontend/src/main.ts](frontend/src/main.ts)
  - 登录页中文文案：[frontend/src/views/LoginView.vue](frontend/src/views/LoginView.vue)

### 文案检查清单
- 登录页：标题、占位符、按钮文字均为中文
- 商户页：审核弹窗、校验提示为中文
- 药材页：表单标签（名称/规格/产地/单位/价格）、校验提示为中文
- 库存页：数量非负提示、入库时间选择为中文
- 追溯页：新增提示、时间线节点名称为中文

---

## 🧭 本地开发启动（非 Docker）

> 适合想在本机调试与二次开发的同学

- 环境要求
  - Node.js ≥ 18
  - Java ≥ 17
  - MySQL ≥ 8.0
- 数据库准备
  - 创建数据库：`medicine_db`，字符集设为 `utf8mb4`
  - 导入初始化 SQL（如有），或直接使用 Docker 启动的预置数据
- 启动前端
  ```bash
  cd frontend
  npm ci
  npm run dev
  # 访问 http://localhost:5173 （Vite 默认端口）
  ```
- 启动后端
  ```bash
  cd backend
  ./mvnw spring-boot:run
  # 后端默认端口 18080
  ```
- 配置说明
  - 前端接口代理在生产由 Nginx 统一转发为 `/api` 前缀
  - 本地开发可在 `vite.config.ts` 增加 `server.proxy` 将 `/api` 代理到 `http://localhost:18080`

---

## 🔌 接口速览与示例

- 登录
  - `POST /api/v1/auth/login`
  - 请求体：`{ "username": "admin", "password": "123456" }`
  - 返回：`{ code: 200, data: { token, username, role, merchantId?, merchantStatus? } }`
- 商户
  - 列表：`GET /api/v1/merchant?pageNum=1&pageSize=10&name=&status=`
  - 审核：`PUT /api/v1/merchant/{id}/audit`（管理员）
- 药材
  - 列表：`GET /api/v1/medicine?pageNum=1&pageSize=10&name=&status=`
  - 新增：`POST /api/v1/medicine`（管理员/商户）
- 库存
  - 新增：`POST /api/v1/inventory`（数量不可为负）
  - 列表：`GET /api/v1/inventory?...`
- 质量追溯
  - 列表：`GET /api/v1/trace/{medicineId}`
  - 新增：`POST /api/v1/trace`（追溯编号唯一）

示例（使用 curl）：
```bash
# 登录获取 token
TOKEN=$(curl -s -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  http://localhost:18080/api/v1/auth/login | jq -r .data.token)

# 查询药材列表（分页）
curl -s -H "Authorization: Bearer $TOKEN" \
  "http://localhost:18080/api/v1/medicine?pageNum=1&pageSize=10" | jq .
```

---

## 🎨 UI 设计规范总览

- 色彩系统
  - 主色：`#2C5AA0`（深海蓝，权威/信任）
  - 辅色：`#5D9CEC`（天蓝，高亮/选中）
  - 成功：`#4CAF50`，警告：`#FFC107`，危险：`#F44336`
  - 背景：`#F8F9FA`（浅灰，禁止纯白）
  - 位置：[frontend/src/styles/theme.css](frontend/src/styles/theme.css)
- 字体与排版
  - 全局中文字体："PingFang SC", "Microsoft YaHei"
  - 标题（20/28 加粗）、子标题（16/24 加粗）、正文（14/22）、辅助（12/18）
  - 表格：文字左对齐，数字右对齐（`class-name="col-right"`）
- 布局与间距
  - 页面边距：上 20、左右 24、下 40（`.page-main`）
  - 模块间距：20（`.module-gap`）
  - 表单项垂直间距：16；标签与输入框：8（`.form-vertical`）
- 交互与动效
  - 按钮：点击微缩、loading 旋转、禁用降透明；主色悬停加深
  - 表单：焦点边框高亮、错误红色、成功显示 ✓
  - 表格：行悬停浅蓝；表头排序图标平滑过渡；列宽固定不自动拉伸
- 登录页规范
  - 居中卡片（480×最小高 420），边框/圆角/淡阴影、品牌 SVG、中文标签与占位符
  - 位置：[frontend/src/views/LoginView.vue](frontend/src/views/LoginView.vue)

---


## 📁 目录结构（简要）

```
frontend/
  src/
    views/            # 页面
    api/              # 接口封装
    utils/request.ts  # Axios 拦截器
    styles/theme.css  # 主题与规范样式
backend/
  src/main/java/com/medicine/system
    controller/       # 控制器
    service/          # 业务逻辑
    entity/           # 数据实体
    security/         # 安全与 JWT
docker-compose.yml
```

---

## 📦 轻量打包说明（不含自动化测试）

- 目标：剔除与运行无关的文件（node_modules、venv、target、dist、.git、测试用例与脚本等），保持包体积轻量
- 使用方法：
  ```bash
  # 生成 medicine-management-release.tar.gz 于项目根目录
  bash scripts/package.sh
  ```
- 打包包含：
  - frontend、backend、sql、docker-compose.yml、README.md
- 打包剔除：
  - node_modules、dist、target、build、venv/.venv、.git、IDE 配置
  - 测试目录与文件：tests、__tests__、*.spec.*、*.test.* 等
  - 覆盖率/缓存：coverage、.nyc_output、__pycache__、.pytest_cache

> Docker 构建上下文也已通过 .dockerignore 剔除上述无关内容，进一步缩小镜像构建体积。

---

## 🤝 贡献与建议

- 欢迎提交 Issue 与 PR，建议遵循：
  - 前端：统一中文文案、遵循 UI 规范类（theme.css）
  - 后端：返回结构统一 `Result{ code, msg, data }`，错误信息中文
- 如需加入更多示例数据或接口文档，请联系维护者补充。
