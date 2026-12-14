package com.example.aimiddleware.rag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RagChatRequest(
        @NotBlank(message = "不能为空") @Size(max = 4000, message = "不能超过 4000 个字符") String question,
        Integer topK) { }
