# 全渠道客户交互管理平台 (Omnichannel CRM Platform)

面向大型企业的全渠道客户交互管理平台，整合电话、邮件、在线聊天、社交媒体及短信等渠道，实现消息统一接入与智能路由。

---

## 📋 功能特性

### 🔐 系统权限管理 (RBAC)
- **用户/角色/菜单/部门/岗位** 完整CRUD
- **5级数据权限隔离**：全部 / 本部门及以下 / 本部门 / 仅本人 / 自定义
- **JWT双Token认证**：访问Token + 刷新Token + Redis管理
- **操作审计**：登录日志、操作日志完整记录
- **数据字典**：自定义业务字典，支持Redis缓存

### 👥 客户全生命周期管理
- **客户360°画像**：基本信息 + 标签 + 交互历史 + 情感趋势 + RFM消费模型
- **客户标签体系**：手动标签 / 自动规则标签 / 系统标签，支持颜色分类
- **多联系人管理**：支持企业客户多联系人、主要联系人设置
- **全渠道交互记录**：统一记录所有渠道的客户接触
- **情感分析跟踪**：每次交互的情感倾向评分，形成趋势曲线
- **生命周期阶段**：潜在 → 意向 → 成交 → 活跃 → 流失预警 → 已流失

### 📋 工单与多级审批流
- **工单全流程**：创建 → 提交审批 → 多级审批 → 处理 → 关闭 → 评价
- **灵活审批节点**：支持串行审批 / 并行会签 / 或签模式
- **加签转办会签**：动态前加签、后加签、转办他人、会签通过比例
- **完整审核轨迹**：每一次动作均记录操作人、时间、意见、附件（时间轴展示）
- **SLA管理**：工单时效等级、自动倒计时、超时预警
- **客户满意度评价**：5星评分 + 文字反馈

### 💬 全渠道消息与智能路由
- **8大渠道接入**：电话 / 邮件 / 在线聊天 / 短信 / 微信 / 微博 / 抖音 / APP
- **智能路由引擎**：按优先级匹配（VIP客户 → 投诉 → 售后 → 售前 → 默认）
- **技能组调度**：坐席加入多技能组，技能等级区分，负载均衡分配
- **NLU意图识别**：可插拔NLP服务（默认关键词+规则，可对接百度UNIT/阿里云NLP）
- **知识库与推荐**：实时搜索FAQ，意图匹配回复模板，智能推荐给坐席
- **实时会话工作台**：三栏布局（会话列表 + 聊天区 + 客户信息/推荐/知识库）
- **坐席工作台**：排队列表、我的会话、转接、结束、满意度评价

### 🎯 营销自动化
- **营销活动编排**：多步骤配置（基本信息 → 目标人群 → 内容 → 触发 → A/B测试）
- **优惠券体系**：代金券/折扣券/满减券/运费券/赠品券/积分券，批量发放核销
- **触发规则引擎**：基于客户行为事件自动触发（生日、沉睡、浏览未下单等）
- **A/B测试框架**：流量随机分配，多变体对比，显著性自动判断得出结论
- **营销漏斗分析**：目标 → 触达 → 送达 → 打开 → 点击 → 转化

### 📊 多维数据分析与监控大屏
- **综合KPI概览**：客户、会话、工单、满意度、同比环比
- **渠道报表**：各渠道流量折线、饼图占比、数据对比表、Excel导出
- **坐席报表**：工作时长分布、会话排行榜、5维能力雷达图、效率对比
- **工单报表**：工单漏斗、SLA达标仪表盘、类型分布、审批时效
- **客户分析**：RFM散点聚类、生命周期转化漏斗、地域热力图、等级分层
- **监控大屏**（深色科技风）：实时流量、坐席状态、新消息滚动、响应时效、满意度仪表盘、工单漏斗，3秒自动刷新

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                          前端 (Vue3 + Element Plus)                 │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐  │
│  │ 权限管理 │ │ 客户管理 │ │ 工单中心 │ │ 全渠道   │ │ 营销报表 │  │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘  │
│                    │ Vue Router + Pinia + Axios                    │
└────────────────────┼────────────────────────────────────────────────┘
                     │ HTTPS / WebSocket
┌────────────────────┼────────────────────────────────────────────────┐
│              后端 (Spring Boot 3.2 + Java 17)                      │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │ Spring Security + JWT 认证鉴权 + DataScope 数据权限切面     │   │
│  └──────────────────────────────────────────────────────────────┘   │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐  │
│  │ 系统模块 │ │ 客户模块 │ │ 工单模块 │ │ 渠道模块 │ │ 营销统计 │  │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘  │
│  ┌───────────────────────┐  ┌──────────────────────────────────┐    │
│  │ MyBatis Plus 持久层   │  │ 服务：Redis / RabbitMQ / NLU     │    │
│  └───────────────────────┘  └──────────────────────────────────┘    │
└────────────────────┼────────────────────────────────────────────────┘
                     │ JDBC
┌────────────────────┴────────────────────────────────────────────────┐
│                     MySQL 8.0  (40+ 张核心业务表)                   │
└─────────────────────────────────────────────────────────────────────┘
```

### 技术栈选型

| 层级 | 技术 | 版本 | 说明 |
|-----|-----|-----|-----|
| 前端 | Vue | 3.4+ | 组合式API + `<script setup>` |
| | Vite | 5.x | 构建工具，极速开发体验 |
| | Element Plus | 2.5+ | UI组件库 |
| | Pinia | 2.x | 状态管理 |
| | Vue Router | 4.x | 动态路由 + addRoutes |
| | ECharts | 5.5+ | 数据可视化 |
| | Axios | 1.6+ | HTTP客户端 |
| 后端 | Spring Boot | 3.2.x | 核心框架 |
| | Spring Security | 6.2 | 安全框架 |
| | MyBatis Plus | 3.5.5 | ORM框架 |
| | JWT (jjwt) | 0.12.x | Token认证 |
| | Redisson | 3.25 | Redis客户端 + 分布式锁 |
| | RabbitMQ | 3.12 | 消息队列（异步解耦） |
| | Knife4j | 4.4 | API文档（Swagger增强） |
| | EasyExcel | 3.3 | Excel导入导出 |
| | Hutool | 5.8 | 工具类库 |
| 数据库 | MySQL | 8.0+ | 关系型数据库 |
| | Redis | 7.0+ | 缓存 + 会话管理 |

---

## 📁 项目目录结构

```
539/
├── backend/                          # Spring Boot 后端项目
│   ├── src/main/java/com/omnichannel/crm/
│   │   ├── CrmApplication.java       # 启动类
│   │   ├── common/                   # 公共模块
│   │   │   ├── annotation/           # 自定义注解 (@DataScope, @Log)
│   │   │   ├── aspect/               # AOP切面 (数据权限、操作日志)
│   │   │   ├── config/               # 配置类 (MP、Redis、Security、线程池)
│   │   │   ├── dto/                  # 公共DTO (PageQuery)
│   │   │   ├── entity/               # 公共实体 (BaseEntity)
│   │   │   ├── exception/            # 全局异常处理
│   │   │   ├── result/               # 统一响应封装 (Result, PageResult, ResultCode)
│   │   │   └── util/                 # 工具类 (SecurityUtil等)
│   │   ├── security/                 # 安全模块
│   │   │   ├── JwtTokenProvider.java   # JWT工具
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   ├── LoginUser.java          # 登录用户信息
│   │   │   ├── SecurityConfig.java     # Security配置
│   │   │   └── UserDetailsServiceImpl.java
│   │   ├── controller/               # 控制器 (按模块分子包)
│   │   │   ├── system/               # 权限管理 8个Controller
│   │   │   ├── customer/             # 客户管理 4个Controller
│   │   │   ├── workorder/            # 工单审批 4个Controller
│   │   │   ├── channel/              # 全渠道 8个Controller
│   │   │   ├── marketing/            # 营销 4个Controller
│   │   │   ├── report/               # 报表 ReportController
│   │   │   └── AuthController.java   # 认证接口
│   │   ├── service/                  # 业务接口 + 实现
│   │   │   ├── system/impl/          # 系统模块 Service
│   │   │   ├── customer/impl/        # 客户模块 Service
│   │   │   ├── workorder/impl/       # 工单模块 Service
│   │   │   ├── channel/impl/         # 渠道模块 Service
│   │   │   ├── marketing/impl/       # 营销模块 Service
│   │   │   ├── statistics/impl/      # 统计 Service
│   │   │   └── impl/AuthServiceImpl.java
│   │   ├── mapper/                   # MyBatis Mapper接口 (40+)
│   │   ├── entity/                   # 数据库实体 (40+)
│   │   ├── dto/                      # 请求参数DTO (按模块分子包)
│   │   └── vo/                       # 返回视图VO (按模块分子包)
│   └── src/main/resources/
│       ├── application.yml           # 主配置
│       └── mapper/                   # Mapper XML映射文件
│
├── frontend/                         # Vue3 前端项目
│   ├── src/
│   │   ├── api/                      # API接口封装 (按模块)
│   │   │   ├── auth.js
│   │   │   ├── system/               # 系统 (user, role, menu, dept, post, dict, operlog, loginlog)
│   │   │   ├── customer/             # 客户 (customer, tag, contact, interaction)
│   │   │   ├── workorder/            # 工单 (workorder, approval, flow)
│   │   │   ├── channel/              # 渠道 (session, message, config, knowledge, skillgroup)
│   │   │   ├── marketing/            # 营销 (campaign, coupon, trigger, abtest)
│   │   │   └── report/               # 报表 (overview, channel, agent, workorder, customer, marketing)
│   │   ├── layout/                   # 后台布局组件
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   │       ├── Sidebar/          # 侧边栏 (递归菜单)
│   │   │       ├── Navbar.vue        # 顶部导航
│   │   │       └── Breadcrumb.vue    # 面包屑
│   │   ├── views/                    # 页面视图
│   │   │   ├── login/                # 登录页
│   │   │   ├── 404/                  # 404页面
│   │   │   ├── dashboard/            # 仪表盘 + 实时大屏
│   │   │   ├── system/               # 权限管理 (用户/角色/菜单/部门/岗位/字典/日志)
│   │   │   ├── customer/             # 客户管理 (客户列表/标签)
│   │   │   ├── workorder/            # 工单中心 (工单列表/待办审批)
│   │   │   ├── channel/              # 全渠道 (实时会话工作台)
│   │   │   ├── marketing/            # 营销 (活动/优惠券)
│   │   │   └── report/               # 报表 (坐席/客户)
│   │   ├── router/                   # 路由 (含动态加载)
│   │   ├── store/                    # Pinia状态 (user, app, permission)
│   │   ├── utils/                    # 工具 (request, auth, permission, 通用)
│   │   └── styles/                   # 全局样式
│   ├── index.html
│   ├── vite.config.js
│   ├── package.json
│   └── .env.*
│
└── sql/                              # 数据库脚本 (按模块分)
    ├── 01_schema_system.sql           # 系统权限 (12张表)
    ├── 02_schema_customer.sql        # 客户管理 (7张表)
    ├── 03_schema_workorder.sql       # 工单审批 (6张表)
    ├── 04_schema_channel.sql         # 全渠道 (9张表)
    ├── 05_schema_marketing.sql       # 营销统计 (11张表)
    └── 06_init_data.sql              # 初始化数据 (用户/角色/菜单/字典/渠道等)
```

---

## 🚀 快速启动

### 一、环境准备

| 软件 | 版本要求 | 说明 |
|-----|---------|-----|
| JDK | 17+ | Java运行环境 |
| Maven | 3.8+ | 后端构建工具 |
| Node.js | 18+ | 前端运行环境 |
| npm | 9+ / pnpm 8+ | 包管理器 |
| MySQL | 8.0+ | 数据库 |
| Redis | 7.0+ | 缓存服务 |
| RabbitMQ | 3.12+ | (可选) 消息队列 |

---

### 二、数据库初始化

```bash
# 1. 连接MySQL并执行脚本（顺序执行）
mysql -u root -p < sql/01_schema_system.sql
mysql -u root -p < sql/02_schema_customer.sql
mysql -u root -p < sql/03_schema_workorder.sql
mysql -u root -p < sql/04_schema_channel.sql
mysql -u root -p < sql/05_schema_marketing.sql
mysql -u root -p < sql/06_init_data.sql
```

> **默认账号**：`admin` / `admin123`（超级管理员）

数据库配置修改：编辑 `backend/src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/omnichannel_crm?...
    username: root
    password: 你的密码
  data:
    redis:
      host: localhost
      port: 6379
      password: 如有密码
```

---

### 三、启动后端

```bash
cd backend

# 方式一：Maven命令
mvn clean install -DskipTests
mvn spring-boot:run

# 方式二：打包后运行
mvn clean package -DskipTests
java -jar target/crm-platform-1.0.0.jar
```

后端启动成功后访问：
- **API文档 (Knife4j)**：http://localhost:8080/api/doc.html
- **健康检查**：http://localhost:8080/api/actuator/health

---

### 四、启动前端

```bash
cd frontend

# 1. 安装依赖 (建议使用国内镜像)
npm install --registry=https://registry.npmmirror.com
# 或 pnpm install

# 2. 启动开发服务器
npm run dev
```

前端启动成功后访问：**http://localhost:5173**

> 代理配置：Vite已配置 `/api` 请求自动转发到 `http://localhost:8080`

---

## 🧪 内置测试账号

| 用户名 | 密码 | 角色 | 数据权限 | 说明 |
|-------|-----|-----|---------|-----|
| admin | admin123 | 超级管理员 | 全部 | 拥有所有权限 |
| system | admin123 | 系统管理员 | 本部门及以下 | 管理系统用户/角色/菜单 |
| cs_manager | admin123 | 客服主管 | 本部门及以下 | 客服全模块 + 报表 |
| agent001 | admin123 | 客服坐席 | 仅本人 | 客户查看+工单创建 |
| agent002 | admin123 | 客服坐席 | 仅本人 | 同上 |
| agent003 | admin123 | 客服坐席 | 仅本人 | 电话客服组 |
| marketing | admin123 | 市场经理 | 本部门及以下 | 客户+营销模块 |
| approver | admin123 | 审批人 | 本部门+市场部 | 工单审批 |
| analyst | admin123 | 数据分析师 | 全部 | 所有报表+监控 |

---

## 🔌 核心API接口示例

### 认证接口
```
POST   /api/auth/login           # 登录
POST   /api/auth/logout          # 登出
GET    /api/auth/getInfo         # 获取当前用户信息
GET    /api/auth/getRouters      # 获取用户菜单路由
GET    /api/auth/captcha         # 获取验证码
```

### 通用响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": 1718000000000
}
```

---

## ⚠️ 注意事项

1. **NLU服务**：当前意图识别使用关键词+正则规则实现，如需接入真实NLP服务，请实现 `NluService` 接口并替换 `KeywordRuleNluServiceImpl`
2. **WebSocket**：实时消息推送接口框架已配置，可在 `WebSocketConfig` 中扩展
3. **数据权限**：查询方法上添加 `@DataScope(deptAlias = "d", userAlias = "u")` 注解即可自动生效
4. **分布式部署**：已集成 Redisson 分布式锁，可直接集群部署，登录状态基于Redis共享
5. **最终一致性**：所有写操作支持事务，跨服务异步操作通过 RabbitMQ 实现最终一致

---

## 📄 License

本项目仅作为企业级应用架构示例和学习参考。

---

**Made with ❤️ | Spring Boot 3 + Vue 3**
