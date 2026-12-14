package com.example.aimiddleware.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Agent 对话请求。
 * @param message 必填的用户问题，最多 10000 个字符
 */
public record ChatRequest(@NotBlank(message = "不能为空") @Size(max = 10000, message = "不能超过 10000 个字符") String message) {
}
