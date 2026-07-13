# ai-demo

基于 **Spring Boot 3**、**Spring AI** 与 **Ollama** 的智能客服示例：对话（含多会话历史）、RAG 检索、文档上传向量化、工具调用（订单/商品查询 demo）等。

## 技术栈

- Java 17、Maven
- Spring Boot 3.4.x、Spring AI 1.0（Ollama 对话 + Embedding）
- MySQL + MyBatis（会话与消息、演示订单/商品表）
- Redis（会话消息缓存）
- 向量存储：Spring AI 内置内存 VectorStore（与 RAG/上传共用）

## 环境准备

1. **JDK 17**、**Maven 3.8+**
2. **Ollama**：本地启动，并拉取与 `application.yml` 中一致的模型，例如：
   - 对话：`qwen2.5:3b`（可按需改名）
   - 向量：`nomic-embed-text`
3. **MySQL**：创建数据库（默认配置库名为 `mychat`），并执行项目内 SQL 建表（如 `chat_session`、`chat_message` 及 `src/main/resources/db/` 下 demo 脚本，按你实际使用的表为准）。
4. **Redis**：默认 `localhost:6379`。

## 配置说明

主要配置在 `src/main/resources/application.yml`：

| 配置项 | 说明 |
|--------|------|
| `spring.datasource.*` | MySQL 地址、库名、用户名、密码 |
| `spring.data.redis.*` | Redis 地址 |
| `spring.ai.ollama.*` | Ollama 地址与 chat/embedding 模型名 |
| `app.document.upload-dir` | 上传文件保存目录（默认 `./data/uploads`，已在 `.gitignore` 中忽略） |

> **安全提示**：若要将项目推到 GitHub，请勿把真实数据库密码、API Key 写进仓库。可改用环境变量或本地 `application-local.yml`（并加入 `.gitignore`）。

## 运行项目

```bash
cd ai-demo
mvn spring-boot:run
```

或在 IDE 中运行主类：`com.example.aidemo.AiDemoApplication`。

服务默认端口：**8080**。

## 主要接口速览

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/ai/chat?msg=你好` | 简单对话（默认会话，无 RAG） |
| POST | `/ai/chat` | JSON：`sessionId`、`message`、`userId`（可选），含 RAG |
| POST | `/ai/chat/detail` | 同上，响应 JSON：`reply` + `ragSources`（RAG 引用溯源） |
| GET | `/ai/chat/stream?msg=...` 或 `?message=...` | SSE 流式输出（UTF-8） |
| GET | `/ai/chat/history?sessionId=` | 历史记录 |
| DELETE | `/ai/chat/delete?sessionId=` | 清空会话 |
| POST | `/doc/upload` | `multipart/form-data`，字段名 **`file`**（可选文本字段 `category`） |
| GET | `/debug/vector/probe?query=&topK=` | 向量检索调试（具体以代码为准） |

Postman 测上传：Body 选 **form-data**，Key `file` 类型选 **File**，URL 使用 `http://localhost:8080/doc/upload`（不要在 URL 后加 `?file`）。

## 能力矩阵与典型问法

借鉴「商家 SKILL」类产品的表达方式：每种能力与入口、示例问题对应，便于自测与答辩说明。

| 能力 | 主要入口 | 是否 RAG | 是否工具 | 你可以问 |
|------|----------|:--------:|:--------:|----------|
| 简单多轮客服 | `GET /ai/chat?msg=` | 否 | 视模型而定 | 「你好」「退换货大概怎么说？」（无向量库时偏通用话术） |
| RAG + 多会话 | `POST /ai/chat` | 是 | 视模型而定 | 「根据文档说明退货要注意什么？」 |
| RAG + 引用溯源 | `POST /ai/chat/detail` | 是 | 视模型而定 | 前端/联调需要 `ragSources` 时用 |
| MCP 工具（外部客户端） | `POST/GET .../mcp` | 可由工具触发 | **queryOrder** 等 | 与上表能力等价，标准协议出口 |
| 流式 RAG + 历史 | `GET /ai/chat/stream?msg=` 或 `?message=` | 是 | 视模型而定 | 同上，SSE 逐字输出 |
| 订单状态（真实 demo 数据） | `POST /ai/chat` 等 | 可与 RAG 同轮 | **queryOrder** | 「订单号 JD001 什么状态？」 |
| 商品信息（真实 demo 数据） | 同上 | 可与 RAG 同轮 | **queryProduct** | 「iPhone16 多少钱、有货吗？」 |
| 会话历史 | `GET /ai/chat/history` | — | — | 调试用 |
| 清会话 | `DELETE /ai/chat/delete` | — | — | — |
| 文档入库 | `POST /doc/upload` | 写入向量侧 | — | 上传 PDF/Word/TXT 等（Tika 支持格式） |
| 检索自检 | `GET /debug/vector/probe` | 仅检索 | — | 确认某查询能否命中已入库片段 |

> **设计说明**：价格、库存、订单等**以工具查询结果为准**；政策、长文档类**以 RAG 检索片段 + 模型生成为准**；`GET /ai/chat` 不做 RAG，适合轻量试通。

## 信息架构（三层）

1. **工具层**（`CustomerServiceTool`）：MySQL 中 demo 订单/商品，模型通过 Spring AI `@Tool` 调用，减少编造。  
2. **RAG 层**（`RagService` + `VectorStore`）：上传或（可选）classpath 文档切块入库，对话时 topK 相似检索后拼入用户消息。  
3. **静态配置**：模型名、业务提示词等在 `application.yml` / `ChatService` 常量中，与「金谷园式」固定营业信息等可由配置承载的思路一致；需要时可再抽 small table / YAML。

## MCP（Model Context Protocol）

本仓库已启用 **Streamable HTTP** MCP 服务端（Spring AI），与 HTTP 接口复用同一套 `@Tool` 能力。

- **默认端点**：`http://localhost:8080/mcp`（见 `spring.ai.mcp.server.streamable-http.mcp-endpoint`）  
- **暴露工具**：`queryOrder`、`queryProduct`（`CustomerServiceTool`）、`searchKnowledgeBase`、`getShopOfficialBrief`（`AiDemoExtensionTools`）  
- **关闭 MCP**（若仅需 HTTP）：`spring.ai.mcp.server.enabled: false`

在支持 Streamable HTTP 的 MCP 客户端中配置 `url` 指向上述地址即可（具体 JSON 结构以客户端文档为准）。

## 演进思路（可选）

- ~~将现有 **HTTP API + Tool + RAG** 再封装为 **MCP Server**~~：**已实现** MCP，可与 Cursor / Claude Desktop 等对接。  
- 生产环境建议：鉴权、限流、向量库持久化（如 pgvector / 专用向量库）。当前 `SimpleVectorStore` 为**内存**实现，进程重启需重新入库或通过持久化向量库解决。

### 配置项：`app.shop`

`application.yml` 中 `app.shop` 为「官方说明」层：自动追加到 **System Prompt**，且可通过工具 **`getShopOfficialBrief`** / MCP 读取，用于固定服务边界（类比商家 SKILL 的权威说明）。

## 目录说明（简要）

- `src/main/java/com/example/aidemo/controller` — REST 接口
- `src/main/java/com/example/aidemo/service` — 对话、RAG、文档入库等
- `src/main/resources/mapper` — MyBatis XML
- `src/main/resources/db` — 示例 SQL（如有）

---
、

如有问题，可先确认：Ollama 已启动、MySQL/Redis 可连、模型名称与配置文件一致。
