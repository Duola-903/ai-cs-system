# AI Customer Service System

基于 Spring Boot + MyBatis-Plus + WebSocket + DeepSeek 大模型的**多智能体电商客服系统**，支持商品咨询、订单查询、物流追踪、人工客服接管等核心功能。

---

## 一、项目简介

### 1.1 背景与目标

传统电商客服系统面临以下痛点：

- **人力成本高**：高峰时段需要大量客服人员，且响应速度不稳定
- **知识库维护难**：FAQ 更新的及时性和准确性难以保证
- **跨系统协同复杂**：订单、物流、商品信息分散在不同模块

本项目通过 **AI 多智能体架构**，实现客服请求的**自动意图识别 + 智能路由**，同时保留人工客服接管能力，兼顾效率与体验。

### 1.2 核心功能

#### 用户端（user.html）

| 功能 | 说明 |
|------|------|
| AI 智能问答 | 用户以自然语言提问，AI 自动回答商品信息、订单状态、物流进度 |
| 意图自动识别 | 基于 DeepSeek 模型识别用户意图（物流查询 / 商品咨询 / 闲聊） |
| 人工客服接管 | AI 无法处理时，无缝切换至人工客服模式 |

#### 商家端（merchant.html / merchant-web.html）

| 功能 | 说明 |
|------|------|
| 实时消息接收 | WebSocket 推送，用户消息即时可见，无需刷新页面 |
| 会话接管 | 商家可随时接管会话，转为人工服务 |
| 订单管理 | 查看订单列表、修改状态、确认发货 |

---

## 二、技术架构

### 2.1 AI 多智能体设计

本系统的 AI 层采用**多智能体（Multi-Agent）架构**：

1. **RouterAgent** — 入口，负责意图识别
   - 将用户消息发给 DeepSeek，分类为 `LOGISTICS` / `GUIDE` / `CHITCHAT`

2. **LogisticsAgent** — 物流查询智能体
   - 可调用工具：`queryUserOrders`、`queryOrderLogistics`

3. **GuideAgent** — 商品导购智能体
   - 可调用工具：`searchProducts`、`getProductDetail`、`listAllProducts`

4. **ChitchatAgent** — 闲聊兜底
   - 不调用工具，直接由 LLM 生成回复

### 2.2 工具调用机制（Function Calling）

LogisticsAgent 和 GuideAgent 使用 **DeepSeek Function Calling**：

```
用户提问 → DeepSeek 返回 tool_calls → 执行工具获取真实数据 → DeepSeek 生成最终回复
```

这一机制保证了 AI 回答的**信息准确性**（来自真实数据库），而非幻觉回答。

### 2.3 系统架构图

```
                        ┌──────────────────┐
                        │   user.html      │  用户端前端
                        └────────┬─────────┘
                                 │ HTTP / WebSocket
                                 ▼
┌────────────────────────────────────────────────────────────────────────┐
│                        AiAgentEngine（核心调度引擎）                     │
│  ┌─────────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────────┐   │
│  │ RouterAgent │──│Logistics │  │  Guide   │  │   ChitchatAgent   │   │
│  │  (意图识别) │  │  Agent   │  │  Agent   │  │     (闲聊兜底)    │   │
│  └──────┬──────┘  └────┬─────┘  └────┬─────┘  └────────┬─────────┘   │
│         │             │             │                  │              │
│         ▼             ▼             ▼                  │              │
│  ┌──────────────┐  ┌───────────────────────────────────────────────┐  │
│  │ DeepSeek API │  │              ToolService                       │  │
│  │ (意图分类)   │  │  queryUserOrders  queryOrderLogistics          │  │
│  └──────────────┘  │  searchProducts  getProductDetail            │  │
│                    │  listAllProducts                              │  │
│                    └───────────────────────────────────────────────┘  │
│                                │                                      │
│                                ▼                                      │
│                         ┌───────────┐                                  │
│                         │   MySQL   │                                  │
│                         └───────────┘                                  │
└────────────────────────────────────────────────────────────────────────┘
                                 │
                                 │ WebSocket 推送
                                 ▼
                        ┌──────────────────┐
                        │ merchant.html    │  商家端前端
                        │ merchant-web.html│
                        └──────────────────┘
```

### 2.4 消息处理流程

```
用户发送消息
       │
       ▼
┌─────────────────────────┐
│ 检查会话状态             │
└────┬──────────────┬─────┘
     │             │
     ▼             ▼
 HUMAN_TAKEOVER  AI_AUTO
（人工客服）    （AI 自动回复）
     │             │
     │             ▼
     │    ┌───────────────┐
     │    │ RouterAgent   │
     │    │ 意图识别       │
     │    │ LOGISTICS /   │
     │    │ GUIDE /       │
     │    │ CHITCHAT      │
     │    └───────┬───────┘
     │            │
     │   ┌────────┼────────┐
     │   ▼        ▼        ▼
     │ Logist.   Guide   Chitchat
     │  Agent    Agent    Agent
     │   │        │        │
     │   ▼        ▼        │
     │ ToolService 查询数据库│
     │   │        │        │
     │   └────────┼────────┘
     │            ▼
     │    ┌───────────────┐
     │    │ DeepSeek 生成 │
     │    │ 最终回复      │
     │    └───────────────┘
     │            │
     └────────────┼──────────────► 回复用户

商家接管 ─────────► HUMAN_TAKEOVER ─────────► 商家发送消息 ─────────► 回复用户
                                     │
                                     ▼
                              商家释放会话
                                     │
                                     ▼
                                AI_AUTO（循环）
```

### 2.6 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.3.5 | 生态成熟，starter 丰富 |
| ORM | MyBatis-Plus 3.5.7 | 减少 SQL 代码，支持条件构造器 |
| 数据库 | MySQL 8.0 | 关系型数据存储 |
| AI | DeepSeek Chat API | 支持 Function Calling，成本低 |
| 实时通信 | WebSocket | 商家端消息实时推送 |
| JSON | Jackson | Spring Boot 内置 |
| 工具库 | Lombok | 减少样板代码 |

---

## 三、数据库设计

### 3.1 核心表

| 表名 | 说明 |
|------|------|
| cs_user | 用户信息（userId, userName, merchantId） |
| cs_session | 会话信息（sessionId, userId, status, lastQuestionTime） |
| cs_message | 消息记录（messageId, sessionId, senderType, content, intentTag） |
| cs_order | 订单信息（orderId, orderNo, userId, productId, quantity, status...） |
| cs_product | 商品信息（productId, name, category, price, stock...） |

### 3.2 会话状态流转

```
AI_AUTO（AI 自动回复）
       │
       ├── 用户发消息 → AI 处理 → AI 回复
       │
       └── 商家接管 → HUMAN_TAKEOVER（人工客服）
                          │
                     商家回复 → 商家释放 → AI_AUTO
```

---

## 四、环境要求

- JDK 24+
- MySQL 8.0+
- Maven 3.9+

---

## 五、快速开始

### Step 1：创建数据库

```sql
CREATE DATABASE ai_cs DEFAULT CHARACTER SET utf8mb4;
```

### Step 2：初始化数据

```bash
mysql -u root -p ai_cs < sql/schema.sql
mysql -u root -p ai_cs < sql/data.sql
```

### Step 3：修改配置

编辑 `src/main/resources/application.yml`，填入真实值：

```yaml
spring:
  datasource:
    password: 你的数据库密码

deepseek:
  api-key: 你的DeepSeek API Key
```

> ⚠️ 上线时请使用环境变量替代硬编码，不要将含真实密钥的配置文件提交到仓库。

### Step 4：启动

```bash
mvn spring-boot:run
```

### Step 5：访问

- 用户端：http://localhost:8080/user.html
- 商家端：http://localhost:8080/merchant.html

---

## 六、项目结构

```
src/main/java/com/example/aics/
├── AiCsApplication.java          # 启动入口
├── agent/                        # AI 智能体层
│   ├── BaseAgent.java            # 抽象基类（LLM 调用、工具调用）
│   ├── RouterAgent.java          # 意图识别路由
│   ├── LogisticsAgent.java       # 物流查询
│   ├── GuideAgent.java           # 商品导购
│   ├── ChitchatAgent.java        # 闲聊兜底
│   └── ToolExecutor.java         # 工具执行器
├── config/
│   ├── RestClientConfig.java     # HTTP 客户端配置
│   ├── WebSocketConfig.java      # WebSocket 配置
│   └── OpenAiProperties.java     # DeepSeek 配置属性
├── controller/
│   ├── LoginController.java      # 登录
│   ├── UserController.java       # 用户消息处理
│   ├── MerchantController.java   # 商家端 API
│   ├── OrderController.java      # 订单管理
│   └── ProductController.java    # 商品管理
├── dto/                           # 数据传输对象
├── entity/                        # 实体类
├── enums/
│   ├── IntentTag.java            # LOGISTICS / GUIDE / CHITCHAT
│   ├── SenderType.java          # USER / AI / MERCHANT
│   └── SessionStatus.java       # AI_AUTO / HUMAN_TAKEOVER
├── mapper/                       # MyBatis-Plus Mapper
└── service/
    ├── AiAgentEngine.java        # 核心调度引擎
    ├── ToolService.java          # 工具服务层
    ├── UserService.java          # 用户服务
    └── WebSocketNotificationService.java  # WebSocket 推送
```

---

## 七、接口说明

### 7.1 用户端

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/user/login` | POST | 用户登录 |
| `/api/user/chat` | POST | 发送消息，获取 AI 回复 |
| `/api/user/history/{sessionId}` | GET | 获取聊天历史 |
| `/api/user/session` | GET | 获取或创建会话 |

### 7.2 商家端

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/merchant/login` | POST | 商家登录 |
| `/api/merchant/sessions` | GET | 获取商家所有会话 |
| `/api/merchant/history/{sessionId}` | GET | 获取会话聊天历史 |
| `/api/merchant/takeover/{sessionId}` | POST | 接管会话 |
| `/api/merchant/release/{sessionId}` | POST | 释放会话 |
| `/api/merchant/reply` | POST | 商家发送消息 |

### 7.3 订单与商品

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/products` | GET | 商品列表 |
| `/api/products/search` | GET | 搜索商品 |
| `/api/orders` | GET | 用户订单列表 |
| `/api/orders/{orderNo}/logistics` | GET | 查询物流 |
| `/api/merchant/orders` | GET | 商家订单列表 |
| `/api/merchant/orders/{orderId}/status` | PUT | 修改订单状态 |
| `/api/merchant/orders/{orderId}/ship` | POST | 发货 |