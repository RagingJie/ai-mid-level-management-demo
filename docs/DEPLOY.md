# 部署与配置

## 环境

- JDK 17 或更高版本。
- Maven 3.9 或更高版本；也可通过 IDE 的 Maven 集成启动。
- 接入真实底座时，需要可访问的 OpenAI 兼容 API，同时提供聊天和 Embedding 接口。纯本地演示不需要外部服务、数据库或 GPU。

Spring Boot 及依赖由 Maven 下载；无需单独安装应用服务器。

## 本地运行

Windows PowerShell 示例：

```powershell
$env:JAVA_HOME = 'D:\SoftWare\jdk\jdk-17.0.0.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

打包并运行：

```powershell
mvn clean package
java -jar target/ai-adapter-hub-0.1.0.jar
```

应用默认端口为 `8080`，上传文件默认保存在进程工作目录下的 `data/uploads/`。

## 接入 OpenAI 兼容 API

同一服务商提供聊天和向量化接口时，PowerShell 配置示例：

```powershell
$env:AI_PROVIDER = 'openai-compatible'
$env:AI_CHAT_BASE_URL = 'https://api.openai.com/v1'
$env:AI_CHAT_API_KEY = '替换为真实密钥'
$env:AI_CHAT_MODEL = 'gpt-4o-mini'
$env:AI_EMBEDDING_BASE_URL = 'https://api.openai.com/v1'
$env:AI_EMBEDDING_API_KEY = $env:AI_CHAT_API_KEY
$env:AI_EMBEDDING_MODEL = 'text-embedding-3-small'
mvn spring-boot:run
```

地址填写到 `/v1` 这一层，适配器会追加 `/chat/completions` 和 `/embeddings`。服务商的模型名称、兼容范围和密钥权限以其 API 文档为准。密钥仅通过环境变量注入，不要写进 Git、文档或 `application.yml`。

## 配置项

| 环境变量 | 默认值 | 用途 |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `AI_PROVIDER` | `demo` | `demo` 或 `openai-compatible` |
| `AI_CHAT_BASE_URL` | OpenAI 兼容默认地址 | 聊天接口根地址 |
| `AI_CHAT_API_KEY` | 空 | 聊天 API 密钥 |
| `AI_CHAT_MODEL` | `gpt-4o-mini` | 聊天模型名称 |
| `AI_EMBEDDING_BASE_URL` | OpenAI 兼容默认地址 | Embedding 接口根地址 |
| `AI_EMBEDDING_API_KEY` | 使用聊天密钥 | Embedding API 密钥 |
| `AI_EMBEDDING_MODEL` | `text-embedding-3-small` | 向量化模型名称 |
| `RAG_UPLOAD_DIR` | `./data/uploads` | 过滤后的 UTF-8 文本保存目录 |
| `RAG_CHUNK_SIZE` | `800` | 切片字符数 |
| `RAG_CHUNK_OVERLAP` | `100` | 相邻切片重叠字符数 |
| `RAG_TOP_K` | `4` | 默认召回片段数 |
| `SENSITIVE_WORDS` | 演示词表 | 逗号分隔的过滤词 |

环境变量只影响当前 PowerShell 窗口；如需长期配置，可使用 Windows 环境变量设置页面或部署平台的密钥配置功能。

## 容器或服务器运行

在具备 JDK 17+ 的构建环境执行 `mvn clean package`，部署生成的 `target/ai-adapter-hub-0.1.0.jar`。运行机器只需兼容的 Java 17+ 运行时、网络访问权限和可写的上传目录。设置 `RAG_UPLOAD_DIR` 到持久化磁盘路径。当前向量索引在内存中，重启后需要重新上传文档。

日志输出到控制台，记录操作名、适配器、成功状态和耗时；不会记录消息正文。该原型没有 API 身份认证与角色授权，应限于本地或可信测试网络。
