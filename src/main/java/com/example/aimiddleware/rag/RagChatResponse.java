package com.example.aimiddleware.rag;

import java.util.List;

/** RAG 检索问答响应。
 * @param answer 经脱敏的模型回答
 * @param provider 生成回答时使用的聊天适配器
 * @param sources 被召回并提供给模型的文档片段
 */
public record RagChatResponse(String answer, String provider, List<Source> sources) {
    /** 被召回文档片段的来源信息。
     * @param documentId 来源文档 ID
     * @param fileName 脱敏后的文件名
     * @param chunkIndex 来源片段的零起始序号
     * @param score 与用户问题的相似度分数
     */
    public record Source(String documentId, String fileName, int chunkIndex, double score) { }
}
