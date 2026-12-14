# API 文档

默认根地址：`http://localhost:8080`。所有 JSON 请求和响应均为 UTF-8。错误响应格式：

```json
{"timestamp":"2026-12-14T02:00:00Z","status":400,"message":"请求参数不合法"}
```

## Agent 统一调用

`POST /api/agent/chat`

请求：

```json
{"message":"请介绍一下课程补选流程"}
```

响应：

```json
{"answer":"真实模型生成的回答","provider":"deepseek"}
```

真实模型默认由 DeepSeek 提供。调用方只依赖该接口，不需要知道底层服务商；设置 `AI_PROVIDER=demo` 可切换到本地演示。

## 上传 RAG 文档

`POST /api/rag/documents`，`Content-Type: multipart/form-data`，字段名为 `file`。只接受 UTF-8 `.txt`、`.md` 文件，单文件最大 10 MB。

响应：

```json
{"documentId":"8fd1...","fileName":"school-guide.txt","chunkCount":2,"status":"indexed"}
```

每个片段经过安全过滤后调用 Embedding 适配器并加入进程内向量索引。索引在服务重启后清空。

## 基于文档提问

`POST /api/rag/ask`

请求：

```json
{"question":"课程补选什么时候截止？","topK":3}
```

`topK` 可选，范围 1–10，默认值由 `RAG_TOP_K` 设置。

响应：

```json
{
  "answer":"……",
  "provider":"demo",
  "sources":[{"documentId":"8fd1...","fileName":"school-guide.txt","chunkIndex":0,"score":0.74}]
}
```

没有已索引文档时返回 HTTP 400。回答会附带召回来源和相似度分数。DeepSeek 负责聊天生成；Embedding 默认使用本地词面向量。

## 学生模拟画像

`GET /api/students/{studentId}/profile`

支持模拟 ID：`S1001`、`S1002`、`S1003`。响应只返回模拟标签，学生 ID 固定返回脱敏标记：

```json
{
  "studentId":"已脱敏",
  "privacy":"模拟数据；不包含姓名、联系方式等身份信息",
  "tags":[
    {"category":"学习习惯","label":"作业完成稳定","level":"普通"},
    {"category":"学科表现","label":"数学需要巩固","level":"关注"}
  ]
}
```

未知 ID 返回 HTTP 404。
