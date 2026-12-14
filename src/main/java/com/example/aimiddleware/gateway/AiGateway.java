package com.example.aimiddleware.gateway;

import java.util.List;

/**
 * 上层业务统一依赖此接口。切换底座时替换适配器或配置即可。
 */
public interface AiGateway {
    String chat(String systemPrompt, String userPrompt);
    List<Double> embed(String text);
    String providerName();
}
