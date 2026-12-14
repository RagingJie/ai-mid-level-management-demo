package com.example.aimiddleware.gateway;

import com.example.aimiddleware.config.AiProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class GatewayConfiguration {
    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "demo", matchIfMissing = true)
    /** 在 provider=demo 时注册本地演示网关。
     * @return 无需密钥的本地网关实现
     */
    AiGateway demoAiGateway() {
        return new DemoAiGateway();
    }

    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "deepseek")
    /** 在 provider=deepseek 时注册 DeepSeek 聊天适配器。
     * @param restClientBuilder Spring HTTP 客户端构造器
     * @param properties AI 底座配置
     * @return DeepSeek 网关实现
     */
    AiGateway deepSeekAiGateway(RestClient.Builder restClientBuilder, AiProperties properties) {
        return new DeepSeekAiGateway(restClientBuilder, properties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "openai-compatible")
    /** 在 provider=openai-compatible 时注册通用兼容 API 适配器。
     * @param restClientBuilder Spring HTTP 客户端构造器
     * @param properties AI 底座配置
     * @return 兼容 API 网关实现
     */
    AiGateway openAiCompatibleAiGateway(RestClient.Builder restClientBuilder, AiProperties properties) {
        return new OpenAiCompatibleAiGateway(restClientBuilder, properties);
    }
}
