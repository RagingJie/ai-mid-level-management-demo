# 手工调用示例

先按 [部署说明](DEPLOY.md) 启动服务。以下示例均在 Windows PowerShell 中执行。

## Agent 调用

```powershell
Invoke-RestMethod -Method Post `
  -Uri 'http://localhost:8080/api/agent/chat' `
  -ContentType 'application/json; charset=utf-8' `
  -Body ([Text.Encoding]::UTF8.GetBytes('{"message":"介绍一下选课流程"}'))
```

配置 DeepSeek API Key 后，响应中的 `provider` 应为 `deepseek`。设置 `AI_PROVIDER=demo` 时会返回标注为 `demo` 的演示结果。

## 上传并检索文档

```powershell
curl.exe -F "file=@samples/school-guide.txt" http://localhost:8080/api/rag/documents

Invoke-RestMethod -Method Post `
  -Uri 'http://localhost:8080/api/rag/ask' `
  -ContentType 'application/json; charset=utf-8' `
  -Body ([Text.Encoding]::UTF8.GetBytes('{"question":"课程补选什么时候截止？","topK":3}'))
```

上传返回的 `documentId`、`chunkCount` 应非空；提问响应包含回答和召回来源。

## 学生模拟画像

```powershell
Invoke-RestMethod -Method Get -Uri 'http://localhost:8080/api/students/S1001/profile'
```

响应应包含画像标签和 `studentId: 已脱敏`。对未知 ID（例如 `S9999`）应返回 HTTP 404。

## 过滤和脱敏

通过 Agent 接口发送包含词表中的敏感词或手机号的测试文本，确认传给适配器的内容已过滤，返回正文中的手机号、邮箱和身份证号已脱敏。日志中只检查操作名、provider、成功状态与耗时，不应出现原始提示词或回答正文。

## 样例文档

`samples/school-guide.txt` 为虚构流程说明，只用于检验 RAG 上传、切片、召回和回答链路。
