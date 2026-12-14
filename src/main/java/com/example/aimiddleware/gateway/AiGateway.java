package com.example.aimiddleware.gateway;

import java.util.List;

/**
 * 上层业务统一依赖此接口。切换底座时替换适配器或配置即可。
 */
public interface AiGateway {
    /** 按统一接口向聊天底座发送系统提示和用户问题。
     * @param systemPrompt 用于约束模型行为的系统提示，可为空
     * @param userPrompt 本次用户输入或 RAG 问题
     * @return 模型返回的文本回答
     */
    String chat(String systemPrompt, String userPrompt);

    /** 将输入文本编码为用于相似度检索的数值向量。
     * @param text 要转换的文本
     * @return 向量的浮点数分量列表
     */
    List<Double> embed(String text);

    /** 返回当前实现对应的底座或适配器名称，供响应和日志标识使用。
     * @return 适配器名称
     */
    String providerName();
}
