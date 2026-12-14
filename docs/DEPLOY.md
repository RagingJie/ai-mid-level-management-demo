# 部署与配置

## 环境

- JDK 17 或更高版本。
- Maven 3.9 或更高版本；也可通过 IDE 的 Maven 集成启动。
- DeepSeek API Key，用于在线聊天回答。纯本地演示不需要外部服务。
- RAG 默认使用本地词面向量，不需要向量服务。若要语义向量召回，可单独接入任意 OpenAI 兼容 Embedding API。

应用服务器由 Spring Boot 内嵌，无需单独安装 Tomcat；无需 Python、数据库或 GPU 即可启动原型。

## 本地运行

Windows PowerShell 示例：

```powershell
$env:JAVA_HOME = 'D:\SoftWare\jdk\jdk-17.0.0.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:DEEPSEEK_API_KEY = '替换为你自己的 DeepSeek API Key'
mvn spring-boot:run
```

默认 `AI_PROVIDER=deepseek`、聊天地址为 `https://api.deepseek.com`、模型为 `deepseek-flash`。如果密钥已在 IntelliJ 的运行配置中注入，可直接从 IDE 启动。

打包并运行：

```powershell
mvn clean package
java -jar target/ai-adapter-hub-0.1.0.jar
```

应用默认端口为 `8080`，过滤后的 UTF-8 文本默认保存在进程工作目录下的 `data/uploads/`。

## DeepSeek 聊天配置

```powershell
$env:AI_PROVIDER = 'deepseek'
$env:DEEPSEEK_API_KEY = '替换为你自己的 DeepSeek API Key'
$env:AI_CHAT_BASE_URL = 'https://api.deepseek.com'
$env:AI_CHAT_MODEL = 'deepseek-flash'
mvn spring-boot:run
```

DeepSeek 官方 API 使用 OpenAI Chat Completions 请求格式，适配器请求 `/chat/completions`，实际聊天底座仍是 DeepSeek。可将 `AI_CHAT_MODEL` 改成账户当前可用的 DeepSeek 模型 ID，例如 `deepseek-v4-pro`。具体可用模型和账户权限以 [DeepSeek API 文档](https://api-docs.deepseek.com/) 为准。

## RAG 向量配置

DeepSeek 官方聊天接口不提供 `/embeddings` 向量化端点，因此项目默认 `AI_EMBEDDING_PROVIDER=local`，用本地词面哈希向量完成演示流程。它可以验证上传、切片、检索和回答链路，但召回质量不等同语义 Embedding。

如需语义向量，可接入单独提供 OpenAI 格式 Embedding API 的服务。这里的“兼容”指请求协议，聊天模型仍由 DeepSeek 提供：

```powershell
$env:AI_EMBEDDING_PROVIDER = 'openai-compatible'
$env:AI_EMBEDDING_BASE_URL = 'https://你的Embedding服务/v1'
$env:AI_EMBEDDING_API_KEY = '该Embedding服务的密钥'
$env:AI_EMBEDDING_MODEL = '该服务提供的向量模型名'
```

聊天仍使用 DeepSeek。索引文档和查询问题必须使用同一个 Embedding 模型及维度。已有索引中的文档需在切换模型后重新上传。

## 配置项

| 环境变量 | 默认值 | 用途 |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `AI_PROVIDER` | `deepseek` | `deepseek` 或 `demo` |
| `DEEPSEEK_API_KEY` | 空 | DeepSeek API 密钥；兼容旧变量 `AI_CHAT_API_KEY` |
| `AI_CHAT_BASE_URL` | `https://api.deepseek.com` | DeepSeek API 根地址 |
| `AI_CHAT_MODEL` | `deepseek-flash` | DeepSeek 聊天模型 ID |
| `AI_EMBEDDING_PROVIDER` | `local` | `local` 或 `openai-compatible` |
| `AI_EMBEDDING_BASE_URL` | 空 | 可选的兼容 Embedding API 根地址 |
| `AI_EMBEDDING_API_KEY` | 空 | 可选 Embedding 服务密钥 |
| `AI_EMBEDDING_MODEL` | 空 | 可选 Embedding 模型 ID |
| `RAG_UPLOAD_DIR` | `./data/uploads` | 过滤后的 UTF-8 文本保存目录 |
| `RAG_CHUNK_SIZE` | `800` | 切片字符数 |
| `RAG_CHUNK_OVERLAP` | `100` | 相邻切片重叠字符数 |
| `RAG_TOP_K` | `4` | 默认召回片段数 |
| `SENSITIVE_WORDS` | 演示词表 | 逗号分隔的过滤词 |

环境变量只影响当前 PowerShell 窗口；如需长期配置，可使用 Windows 环境变量设置页面、IntelliJ Run Configuration 或部署平台的密钥配置功能。API 密钥不得写入 `application.yml`、文档或 Git。

## 容器或服务器运行

在具备 JDK 17+ 的构建环境执行 `mvn clean package`，部署生成的 `target/ai-adapter-hub-0.1.0.jar`。运行机器只需兼容的 Java 17+ 运行时、网络访问权限和可写的上传目录。设置 `RAG_UPLOAD_DIR` 到持久化磁盘路径。当前向量索引在内存中，重启后需要重新上传文档。

日志输出到控制台，记录操作名、适配器、成功状态和耗时；不会记录消息正文。该原型没有 API 身份认证与角色授权，应限于本地或可信测试网络。
