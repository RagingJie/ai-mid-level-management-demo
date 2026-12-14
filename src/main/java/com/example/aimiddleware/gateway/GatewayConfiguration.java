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
    AiGateway demoAiGateway() {
        return new DemoAiGateway();
    }

    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "deepseek")
    AiGateway deepSeekAiGateway(RestClient.Builder restClientBuilder, AiProperties properties) {
        return new DeepSeekAiGateway(restClientBuilder, properties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "openai-compatible")
    AiGateway openAiCompatibleAiGateway(RestClient.Builder restClientBuilder, AiProperties properties) {
        return new OpenAiCompatibleAiGateway(restClientBuilder, properties);
    }
}
