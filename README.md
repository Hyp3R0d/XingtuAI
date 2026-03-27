# 星图 AI 平台

星图AI是一个功能完整的互联网AI平台，支持文生图、图生图、姿势生图、图片高清修复、文生视频、图生视频等功能。

## 功能特性

- ✅ 用户注册/登录与JWT鉴权
- ✅ 积分管理系统（含乐观锁保护）
- ✅ 六大AI任务类型支持
- ✅ ComfyUI工作流集成
- ✅ Ollama提示词增强
- ✅ Redis ZSet任务队列
- ✅ Redisson分布式锁
- ✅ WebSocket实时推送
- ✅ 管理后台
- ✅ Docker容器化部署

## 技术栈

### 后端
- Java 17
- Spring Boot 3
- MyBatis-Plus
- MySQL 8
- Redis
- Redisson
- Retrofit
- WebSocket

### 前端
- React 18
- TypeScript
- Vite
- Axios
- React Router

## 快速开始

### 1. 环境准备

确保系统已安装：
- Docker & Docker Compose
- Java 17 (可选，用于本地开发)
- Node.js 18+ (可选，用于本地开发)

### 2. 一键启动

```bash
# 克隆项目
git clone <repository-url>
cd XingtuAI

# 启动所有服务
docker-compose up --build
```

### 3. 访问应用

- 前端界面：http://localhost:8081
- 后端API：http://localhost:8080
- 默认管理员账号：`admin` / `admin123`

## 项目结构

```
XingtuAI/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/xingtuai/
│   │   ├── controller/      # 控制器层
│   │   ├── service/         # 服务层
│   │   ├── mapper/          # 数据访问层
│   │   ├── entity/          # 实体类
│   │   ├── dto/             # 数据传输对象
│   │   ├── vo/              # 视图对象
│   │   ├── client/          # 外部服务客户端
│   │   ├── config/          # 配置类
│   │   └── utils/           # 工具类
│   └── pom.xml
├── frontend/                # React 前端
│   ├── src/
│   │   ├── components/      # 组件
│   │   ├── pages/           # 页面
│   │   ├── contexts/        # 上下文
│   │   └── utils/           # 工具函数
│   ├── package.json
│   └── vite.config.ts
├── deploy/                  # 部署相关
├── docs/                    # 文档
└── docker-compose.yml       # Docker编排
```

## 核心模块说明

### 1. 用户与积分系统
- 用户注册/登录/权限管理
- 积分扣减/退回（乐观锁保护）
- 积分流水记录

### 2. AI任务系统
- 支持6种任务类型：text2img, img2img, pose2img, upscale, text2video, img2video
- 统一任务实体与状态管理
- 任务提交/查询/取消/重试

### 3. ComfyUI工作流
- 内置多种工作流模板
- 参数动态注入
- Mock模式支持（无需真实ComfyUI服务）

### 4. Ollama提示词增强
- 智能提示词优化
- Mock模式支持（无需真实Ollama服务）

### 5. 队列与调度系统
- 基于Redis ZSet的任务队列
- 基于Redisson的分布式锁
- 优先级调度支持

### 6. WebSocket实时推送
- 任务状态实时更新
- 按用户维度订阅

## 开发指南

### 本地开发后端
```bash
cd backend
./mvnw spring-boot:run
```

### 本地开发前端
```bash
cd frontend
npm install
npm run dev
```

### 测试
```bash
# 后端单元测试
cd backend
./mvnw test

# 前端测试（待实现）
cd frontend
npm run test
```

## 配置说明

### 环境变量
参考 `.env.example` 文件配置相应环境变量

### 核心配置
- `COMFYUI_MOCK_MODE=true` - 启用Mock模式（推荐首次运行）
- `OLLAMA_MOCK_MODE=true` - 启用Mock模式（推荐首次运行）
- `APP_MAX_CONCURRENT_TASKS=3` - 最大并发任务数

## 部署说明

### 生产环境部署
```bash
# 构建并启动生产环境
docker-compose -f docker-compose.yml up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 自定义配置
在生产环境中，可以通过环境变量自定义配置：
```bash
COMFYUI_URL=https://your-comfyui-service
OLLAMA_URL=https://your-ollama-service
COMFYUI_MOCK_MODE=false
OLLAMA_MOCK_MODE=false
```

## API 接口

### 认证
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册

### 任务管理
- `POST /api/tasks/submit` - 提交AI任务
- `GET /api/tasks/user` - 获取用户任务列表
- `PUT /api/tasks/{id}/cancel` - 取消任务
- `PUT /api/tasks/{id}/retry` - 重试任务

### 管理员
- `GET /api/admin/users` - 获取用户列表
- `PUT /api/admin/users/{id}/points` - 修改用户积分

## WebSocket 连接

连接路径：`ws://localhost:8080/ws/task/{userId}`

消息格式：
```json
{
  "userId": 1,
  "taskId": "TASK_20231201000001",
  "status": 3,
  "message": "任务已完成",
  "resultUrl": "http://..."
}
```

## 常见问题

### 1. 首次启动时间较长？
是正常现象，因为需要下载Docker镜像和初始化数据库。

### 2. 如何自定义ComfyUI/Ollama服务？
修改环境变量 `COMFYUI_URL` 和 `OLLAMA_URL`，并将 `*_MOCK_MODE` 设为 `false`。

### 3. 如何扩展工作流模板？
通过管理后台或直接在数据库中添加 `t_workflow_template` 记录。

## 许可证

MIT License