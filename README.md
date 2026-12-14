# 极简 AI 应用适配中台原型

基于 Java 17 和 Spring Boot 的 REST API 原型，包含统一 Agent 网关、OpenAI 兼容适配层、本地演示适配层、简易 RAG、模拟学生画像、敏感词过滤、个人信息脱敏和调用日志。

## 快速启动

需要 JDK 17+ 和 Maven 3.9+。项目默认使用无需密钥的 `demo` 适配器：

```powershell
# 按本机安装位置调整。确保 Maven 也使用这个 JDK。
$env:JAVA_HOME = 'D:\SoftWare\jdk\jdk-17.0.0.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
javac -version
mvn -v

mvn spring-boot:run
```

服务默认监听 `http://localhost:8080`。API 说明见 [docs/API.md](docs/API.md)，部署配置见 [docs/DEPLOY.md](docs/DEPLOY.md)，可复制执行的请求见 [docs/TESTING.md](docs/TESTING.md)。

## 模块说明

- `AiGateway` 是业务统一调用接口；`OpenAiCompatibleAiGateway` 对接兼容聊天与 Embedding API；`DemoAiGateway` 用于无密钥本地演示。
- Agent、RAG 业务只依赖 `AiGateway`。切换兼容服务商时通过环境变量配置底座地址、模型和密钥，无需修改业务类。
- RAG 接收 UTF-8 `.txt`、`.md` 文件，按字符切片，调用 Embedding 接口生成向量，再以余弦相似度召回片段。
- 学生画像使用固定模拟数据，支持 `S1001`、`S1002`、`S1003`，响应不包含真实学生 ID。
- 请求和响应会按演示词表过滤敏感词，常见手机号、邮箱、身份证号和长数字会脱敏。日志只记操作、模型适配器、成功状态和耗时，不记录提示词或回答正文。

## 原型边界

- `demo` 模式的向量是本地词面哈希特征，回答也会明确标记为演示回答；要使用真实模型，需设置 `AI_PROVIDER=openai-compatible` 并配置 API。
- 向量索引保存在内存，应用重启后需重新上传文档；上传的原始文件保存在 `RAG_UPLOAD_DIR`。
- 经过过滤的 UTF-8 文本会保存在本机目录，敏感词表和正则脱敏仅供原型演示。请使用虚构文档和模拟学生信息。
- 此原型尚未实现用户认证、权限控制、持久化向量数据库和生产级密钥管理。
