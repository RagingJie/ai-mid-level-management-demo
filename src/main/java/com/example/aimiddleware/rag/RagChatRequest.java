package com.example.aimiddleware.rag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** RAG 检索问答请求。
 * @param question 必填问题文本，最多 4000 个字符
 * @param topK 可选召回片段数，服务端限制在 1 到 10
 */
public record RagChatRequest(
        @NotBlank(message = "不能为空") @Size(max = 4000, message = "不能超过 4000 个字符") String question,
        Integer topK) { }
