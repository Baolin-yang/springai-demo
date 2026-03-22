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
| GET | `/ai/chat/stream?msg=...` 或 `?message=...` | SSE 流式输出（UTF-8） |
| GET | `/ai/chat/history?sessionId=` | 历史记录 |
| DELETE | `/ai/chat/delete?sessionId=` | 清空会话 |
| POST | `/doc/upload` | `multipart/form-data`，字段名 **`file`**（可选文本字段 `category`） |
| GET | `/debug/vector/probe?query=&topK=` | 向量检索调试（具体以代码为准） |

Postman 测上传：Body 选 **form-data**，Key `file` 类型选 **File**，URL 使用 `http://localhost:8080/doc/upload`（不要在 URL 后加 `?file`）。

## 目录说明（简要）

- `src/main/java/com/example/aidemo/controller` — REST 接口
- `src/main/java/com/example/aidemo/service` — 对话、RAG、文档入库等
- `src/main/resources/mapper` — MyBatis XML
- `src/main/resources/db` — 示例 SQL（如有）

---

## 如何把项目上传到 GitHub

下面假设你已在 [GitHub](https://github.com) 注册账号。

### 1. 在 GitHub 上新建仓库

1. 登录 GitHub → 右上角 **+** → **New repository**。
2. 填写 **Repository name**（例如 `ai-demo`），可选 **Description**。
3. 建议先 **不要** 勾选 “Add a README”（本地已有 README 时再推上去即可）。
4. 点击 **Create repository**。创建完成后页面会显示仓库地址，形如：
   - HTTPS：`https://github.com/你的用户名/ai-demo.git`
   - SSH：`git@github.com:你的用户名/ai-demo.git`

### 2. 在本地初始化 Git 并提交（若尚未初始化）

在项目根目录（与 `pom.xml` 同级）打开终端或 PowerShell：

```bash
git init
git add .
git commit -m "Initial commit: Spring AI demo"
```

若 `git commit` 提示需要配置用户名邮箱：

```bash
git config --global user.name "你的名字"
git config --global user.email "你的邮箱@example.com"
```

### 3. 关联远程仓库并推送

把下面地址换成 **你自己的** 仓库地址：

```bash
git branch -M main
git remote add origin https://github.com/你的用户名/ai-demo.git
git push -u origin main
```

- 首次 `git push` 时，GitHub 可能要求登录：可用 **Personal Access Token（PAT）** 代替密码，或在 GitHub Desktop / Cursor 内置 Git 中完成授权。
- 若使用 **SSH**，请先把本机 SSH 公钥添加到 GitHub（Settings → SSH and GPG keys），并把 `remote` 设为 `git@github.com:用户名/仓库名.git`。

### 4. 以后修改了代码再上传

```bash
git add .
git commit -m "描述本次修改"
git push
```

### 5. 推送前建议再检查

- `application.yml` 里是否含有 **密码、Token**（若有，改为环境变量或私有配置，勿提交）。
- `.gitignore` 已忽略 `target/`、`data/`、`.idea` 等，一般无需把编译产物和本地上传目录推到 GitHub。

---

如有问题，可先确认：Ollama 已启动、MySQL/Redis 可连、模型名称与配置文件一致。
