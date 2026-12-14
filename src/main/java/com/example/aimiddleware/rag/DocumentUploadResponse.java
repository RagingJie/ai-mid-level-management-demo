package com.example.aimiddleware.rag;

/**
 * 文档上传和向量索引完成后的响应。
 *
 * @param documentId 平台生成的文档 ID
 * @param fileName   过滤敏感信息后的文件名
 * @param chunkCount 文档切片并完成向量化的片段数量
 * @param status     当前索引状态
 */
public record DocumentUploadResponse(String documentId, String fileName, int chunkCount, String status) {
}
