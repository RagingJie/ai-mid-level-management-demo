# 极简 AI 应用适配中台原型

基于 Java 17 和 Spring Boot 的 REST API 原型，包含统一 Agent 网关、DeepSeek 聊天适配层、可选 OpenAI 兼容 Embedding 适配、本地演示适配层、简易 RAG、模拟学生画像、敏感词过滤、个人信息脱敏和调用日志。

## 快速启动

需要 JDK 17+ 和 Maven 3.9+。默认接入 DeepSeek；如需无需密钥的本地演示，请设置 `AI_PROVIDER=demo`：

```powershell
# 按本机安装位置调整。确保 Maven 也使用这个 JDK。
$env:JAVA_HOME = 'D:\SoftWare\jdk\jdk-17.0.0.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:DEEPSEEK_API_KEY = '替换成你的 DeepSeek API Key'
java -version
javac -version
mvn -v

mvn spring-boot:run
```

只想本地演示时，可在启动前设置 `$env:AI_PROVIDER = 'demo'`。

服务默认监听 `http://localhost:8080`。API 说明见 [docs/API.md](docs/API.md)，部署配置见 [docs/DEPLOY.md](docs/DEPLOY.md)，可复制执行的请求见 [docs/TESTING.md](docs/TESTING.md)。

## 模块说明

- `AiGateway` 是业务统一调用接口；默认 `DeepSeekAiGateway` 对接 DeepSeek 聊天 API；`DemoAiGateway` 可用于本地演示。
- Agent、RAG 业务只依赖 `AiGateway`。聊天模型默认使用 DeepSeek；RAG 默认使用本地词面向量，也可配置提供 Embedding 接口的兼容服务。兼容接口描述的是 API 格式，不代表使用 OpenAI 的模型。
- RAG 接收 UTF-8 `.txt`、`.md` 文件，按字符切片，调用 Embedding 接口生成向量，再以余弦相似度召回片段。
- 学生画像使用固定模拟数据，支持 `S1001`、`S1002`、`S1003`，响应不包含真实学生 ID。
- 请求和响应会按演示词表过滤敏感词，常见手机号、邮箱、身份证号和长数字会脱敏。日志只记操作、模型适配器、成功状态和耗时，不记录提示词或回答正文。

## 原型边界

- DeepSeek 官方 API 用于真实聊天回答；默认 RAG 向量使用本地词面哈希特征。需要语义向量时，请额外配置兼容 Embedding 服务。
- `AI_PROVIDER=demo` 可切换为完全本地演示模式；回答会明确标记为演示回答。
- 向量索引保存在内存，应用重启后需重新上传文档；上传的原始文件保存在 `RAG_UPLOAD_DIR`。
- 经过过滤的 UTF-8 文本会保存在本机目录，敏感词表和正则脱敏仅供原型演示。请使用虚构文档和模拟学生信息。
- 此原型尚未实现用户认证、权限控制、持久化向量数据库和生产级密钥管理。
