# 实习生-导师内部任务管理系统 设计文档

## 1. 项目概述

### 1.1 项目简介
一套面向企业内部实习生与导师的任务管理MVP系统，支持任务全生命周期管理、角色权限控制、数据可视化及第三方资讯集成。

### 1.2 技术选型

| 层级 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 后端框架 | Spring Boot | 3.2.5 | 主框架，自动配置 |
| ORM | Spring Data JPA | - | 数据持久化 |
| 安全框架 | Spring Security + JWT | - | 认证鉴权 |
| 数据库 | MySQL | 8.0+ | 生产数据库 |
| 备选数据库 | H2 | - | 开发/测试用嵌入式数据库 |
| 前端框架 | Vue3 | 3.4.x | Composition API |
| 构建工具 | Vite | 5.x | 快速构建 |
| UI组件库 | Element Plus | 2.6.x | 企业级UI组件 |
| 状态管理 | Pinia | 2.x | Vue3官方推荐 |
| 图表库 | ECharts + vue-echarts | 5.x | 数据可视化 |
| Excel导出 | Apache POI | 5.2.x | 服务端生成Excel |
| 前端Excel | xlsx | 0.18.x | 备选前端导出 |
| HTTP客户端 | Axios | 1.6.x | 前端请求 |
| JWT库 | jjwt | 0.12.5 | Token生成与验证 |

---

## 2. 系统架构

### 2.1 整体架构

```
┌──────────────────────────────────────────────────────┐
│                    前端 (Vue3 + Vite)                 │
│  ┌──────────┬──────────┬──────────┬────────────────┐ │
│  │ 登录注册  │ 任务管理  │ 数据仪表盘 │ 技术资讯     │ │
│  └──────────┴──────────┴──────────┴────────────────┘ │
│              │ Axios (REST API)                        │
└──────────────┼───────────────────────────────────────┘
               │ HTTP (JSON)
┌──────────────┼───────────────────────────────────────┐
│              ▼     后端 (Spring Boot 3.x)              │
│  ┌────────────────────────────────────────────────┐  │
│  │           Controller 层 (REST API)              │  │
│  ├────────────────────────────────────────────────┤  │
│  │           Service 层 (业务逻辑)                  │  │
│  ├────────────────────────────────────────────────┤  │
│  │           Repository 层 (JPA)                   │  │
│  ├────────────────────────────────────────────────┤  │
│  │  Spring Security + JWT    定时任务    Excel导出  │  │
│  └────────────────────────────────────────────────┘  │
│              │                                         │
│         ┌────┴────┐                                   │
│         │ MySQL   │  ← 也可切换 H2                     │
│         └─────────┘                                   │
│                                                        │
│    外部API: Hacker News API (技术资讯)                   │
└────────────────────────────────────────────────────────┘
```

### 2.2 后端包结构

```
com.taskmgmt/
├── config/          # 配置类 (Security, CORS, 全局异常处理)
├── controller/      # REST控制器
│   ├── AuthController       # 认证接口
│   ├── TaskController       # 任务接口
│   ├── CommentController    # 评论接口
│   ├── DashboardController  # 仪表盘接口
│   ├── NewsController       # 资讯接口
│   └── UserController       # 用户接口
├── dto/             # 数据传输对象
├── entity/          # JPA实体
├── repository/      # 数据访问层
├── security/        # JWT安全组件
├── service/         # 业务逻辑层
└── util/            # 工具类 (Excel导出, 当前用户获取)
```

### 2.3 前端目录结构

```
src/
├── api/             # API请求封装
├── assets/styles/   # 全局样式
├── components/      # 公共组件
├── composables/     # 组合式函数
├── router/          # 路由配置
├── stores/          # Pinia状态管理
├── utils/           # 工具函数和常量
└── views/           # 页面组件
    ├── auth/        # 登录注册
    ├── dashboard/   # 仪表盘
    ├── task/        # 任务管理
    └── news/        # 技术资讯
```

---

## 3. 数据库设计

### 3.1 ER图

```
┌──────────────┐       ┌──────────────────┐
│    users     │       │      tasks       │
├──────────────┤       ├──────────────────┤
│ id (PK)      │◄──┐   │ id (PK)          │
│ username     │   │   │ title            │
│ password     │   │   │ description      │
│ name         │   └───│ creator_id (FK)  │
│ email        │   ┌───│ assignee_id (FK) │
│ phone        │   │   │ status           │
│ role         │   │   │ priority         │
│ mentor_id(FK)│───┘   │ deadline         │
│ created_at   │       │ related_news_url │
│ updated_at   │       │ related_news_title│
└──────────────┘       │ tags             │
                       │ created_at       │
                       │ updated_at       │
                       └────────┬─────────┘
                                │
               ┌────────────────┼────────────────┐
               │                │                │
    ┌──────────▼──────┐  ┌─────▼───────────┐
    │ task_comments   │  │status_change_log│
    ├─────────────────┤  ├─────────────────┤
    │ id (PK)         │  │ id (PK)         │
    │ task_id (FK)    │  │ task_id (FK)    │
    │ user_id (FK)    │  │ from_status     │
    │ content         │  │ to_status       │
    │ created_at      │  │ changed_by      │
    └─────────────────┘  │ changed_at      │
                         │ remark          │
                         └─────────────────┘
```

### 3.2 表设计详情

| 表名 | 说明 | 关键字段 |
|------|------|---------|
| users | 用户表 | role(MENTOR/INTERN), mentor_id(实习生关联导师) |
| tasks | 任务表 | status(5种状态), priority(4级), deadline, creator_id, assignee_id |
| task_comments | 评论表 | task_id, user_id, content |
| status_change_log | 状态变更日志 | from_status, to_status, changed_by |

### 3.3 状态流转规则

```
TODO(待办) ──→ IN_PROGRESS(进行中) ──→ IN_REVIEW(待审核) ──→ DONE(已完成)
  │                   │                     │
  │                   │                     │
  └──→ CANCELLED ←────┘←────────────────────┘  (仅导师可取消)
        (已取消)

IN_REVIEW ──→ IN_PROGRESS (审核不通过打回)
IN_PROGRESS ──→ TODO (退回待办)
```

---

## 4. API接口说明

### 4.1 认证接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 公开 |
| POST | /api/auth/login | 用户登录 | 公开 |
| GET | /api/auth/mentors | 获取导师列表 | 公开 |
| GET | /api/auth/interns | 获取实习生列表 | 公开 |

### 4.2 任务接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/tasks | 创建任务 | 登录用户 |
| GET | /api/tasks | 任务列表(分页/筛选) | 登录用户 |
| GET | /api/tasks/{id} | 任务详情 | 登录用户 |
| PUT | /api/tasks/{id} | 更新任务 | 创建者/导师 |
| DELETE | /api/tasks/{id} | 删除任务 | 创建者/导师 |
| PUT | /api/tasks/{id}/status | 状态流转 | 登录用户 |
| GET | /api/tasks/{id}/status-log | 状态变更记录 | 登录用户 |
| GET | /api/tasks/overdue | 逾期任务 | 登录用户 |
| GET | /api/tasks/near-deadline | 临近截止任务 | 登录用户 |
| GET | /api/tasks/export | 导出Excel | 登录用户 |

### 4.3 评论接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /api/tasks/{taskId}/comments | 添加评论 | 登录用户 |
| GET | /api/tasks/{taskId}/comments | 获取评论列表 | 登录用户 |

### 4.4 仪表盘接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/dashboard | 获取仪表盘数据 | 登录用户 |

### 4.5 资讯接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/news/top | 获取热门资讯 | 公开 |
| GET | /api/news/search?keyword= | 搜索资讯 | 公开 |

### 4.6 用户接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/users/me | 当前用户信息 | 登录用户 |
| GET | /api/users/mentors | 导师列表 | 登录用户 |
| GET | /api/users/interns | 实习生列表 | 登录用户 |

### 4.7 通用响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 4.8 分页请求参数

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| page | int | 0 | 页码（从0开始） |
| size | int | 10 | 每页条数 |
| sortBy | string | createdAt | 排序字段 |
| sortDir | string | desc | 排序方向 |
| keyword | string | - | 关键词搜索 |
| status | string | - | 状态筛选 |
| priority | string | - | 优先级筛选 |
| assigneeId | long | - | 指派人ID |
| deadlineFrom | date | - | 截止日期起始 |
| deadlineTo | date | - | 截止日期截止 |

---

## 5. 权限设计

### 5.1 角色权限矩阵

| 功能 | 导师(MENTOR) | 实习生(INTERN) |
|------|:------------:|:--------------:|
| 创建任务 | ✅ | ✅ |
| 查看所有任务 | ✅ | ❌ (仅看自己被指派的) |
| 编辑任务 | ✅ (所有可见) | ✅ (仅被指派的) |
| 删除任务 | ✅ | ✅ (仅自己创建的) |
| 取消任务 | ✅ | ❌ |
| 指派任务给实习生 | ✅ | ❌ |
| 查看仪表盘 | ✅ | ✅ (仅自己的数据) |
| 管理实习生 | ✅ | ❌ |

### 5.2 数据可见性

- **导师**: 可见自己创建的任务 + 其实习生被指派的任务
- **实习生**: 仅可见自己被指派的任务

---

## 6. 特色功能

### 6.1 第三方资讯集成
- 数据源: Hacker News API (https://hacker-news.firebaseio.com/v0)
- 缓存策略: 30分钟本地缓存，减少API调用
- 关联能力: 任务可关联资讯文章，在任务详情中展示

### 6.2 优先级颜色区分
| 优先级 | 颜色 | CSS类 |
|--------|------|-------|
| LOW(低) | 绿色 #67c23a | .priority-low |
| MEDIUM(中) | 橙色 #e6a23c | .priority-medium |
| HIGH(高) | 红色 #f56c6c | .priority-high |
| URGENT(紧急) | 紫色 #e040fb | .priority-urgent |

### 6.3 截止日期提醒
- 定时任务: 每天早上9点自动检查（@Scheduled）
- 逾期任务: 红色标识 + 左边框高亮
- 3天内到期: 橙色标识 + 左边框高亮
- 前端铃铛提醒弹窗

### 6.4 Excel导出
- 服务端生成: Apache POI 生成 .xlsx 文件
- 包含字段: ID、标题、描述、状态、优先级、截止日期、创建人、指派人、关联资讯、标签、创建时间、更新时间
- 中文表头 + 自动列宽

---

## 7. 启动与部署

### 7.1 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+ (或使用H2)
- Maven 3.8+

### 7.2 后端启动

```bash
# 1. 创建数据库
mysql -u root -p < docs/init.sql

# 2. 修改配置 (如需)
# 编辑 backend/src/main/resources/application.yml

# 3. 启动后端
cd backend
mvn spring-boot:run

# 或使用H2模式：修改application.yml中datasource配置后启动
```

### 7.3 前端启动

```bash
# 1. 安装依赖
cd frontend
npm install

# 2. 启动开发服务器
npm run dev

# 3. 构建生产版本
npm run build
```

### 7.4 默认账号
| 角色 | 用户名 | 密码 |
|------|--------|------|
| 导师 | mentor1 | 123456 |
| 实习生 | intern1 | 123456 |
| 实习生 | intern2 | 123456 |

> 注意: init.sql中的密码需要在首次启动后通过注册接口创建用户，BCrypt密码会自动加密。

---

## 8. 常见问题排查

### 8.1 后端启动失败

| 问题 | 原因 | 解决方案 |
|------|------|---------|
| 数据库连接失败 | MySQL未启动或密码错误 | 检查MySQL服务状态和application.yml配置 |
| 端口8080被占用 | 其他程序占用 | 修改server.port或关闭占用程序 |
| H2 Console无法访问 | 未启用H2 | 设置spring.h2.console.enabled=true |
| JWT签名失败 | secret长度不足 | 确保jwt.secret足够长(256位以上) |

- 以上是claude认为的常见问题，实际上我遇到的问题一共有四个

| 问题 | 原因 | 解决方案 |
|------|------|---------|
|数据库连接失败|密码错误|application.yml中password修改为自己的密码|
|编译错误|`news.cache-minutes` 占位符路径错误|cache-minutes 嵌套在 news.api 下所以改成news.api.cache-minutes|
|编译错误|jwt库方法不兼容Jwts.parserBuilder() 被废除|改用Jwts.parser() |
|编译错误|找不到TaskComment类|不再直接引用 Entity 的 TaskComment，所有 API 输入输出都走 DTO 层|

### 8.2 前端问题

| 问题 | 原因 | 解决方案 |
|------|------|---------|
| API请求404 | 后端未启动或代理配置错误 | 确认后端运行在8080端口 |
| 登录后跳转空白 | Token存储失败 | 检查浏览器localStorage |
| 图表不显示 | ECharts未正确注册 | 检查vue-echarts的use()配置 |
| 资讯加载失败 | 外部API不可达 | 检查网络，设置news.api.enabled=false |

### 8.3 数据库切换 (MySQL ↔ H2)

**切换到H2:**
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:h2:file:./data/task_mgmt
    username: sa
    password:
    driver-class-name: org.h2.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.H2Dialect
```

**切换回MySQL:**
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/task_mgmt?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4&allowPublicKeyRetrieval=true
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
```

---

## 9. 项目目录总览

```
task-management-system/
├── backend/                          # 后端项目
│   ├── pom.xml                       # Maven配置
│   └── src/main/
│       ├── java/com/taskmgmt/
│       │   ├── TaskManagementApplication.java
│       │   ├── config/               # 配置
│       │   ├── controller/           # 控制器
│       │   ├── dto/                  # 数据传输对象
│       │   ├── entity/               # 实体类
│       │   ├── repository/           # 数据访问
│       │   ├── security/             # 安全组件
│       │   ├── service/              # 业务逻辑
│       │   └── util/                 # 工具类
│       └── resources/
│           └── application.yml       # 配置文件
├── frontend/                         # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/                      # API封装
│       ├── assets/styles/            # 样式
│       ├── router/                   # 路由
│       ├── stores/                   # 状态管理
│       ├── utils/                    # 工具
│       └── views/                    # 页面
│           ├── auth/                 # 登录注册
│           ├── dashboard/            # 仪表盘
│           ├── task/                 # 任务管理
│           └── news/                 # 技术资讯
└── docs/                             # 文档
    ├── init.sql                      # 数据库脚本
    └── DESIGN.md                     # 本设计文档
```
