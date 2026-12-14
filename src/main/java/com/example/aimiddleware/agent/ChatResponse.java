package com.example.aimiddleware.agent;

/** Agent 对话响应。
 * @param answer 经安全处理后的模型回答
 * @param provider 生成回答所使用的适配器名称
 */
public record ChatResponse(String answer, String provider) { }
