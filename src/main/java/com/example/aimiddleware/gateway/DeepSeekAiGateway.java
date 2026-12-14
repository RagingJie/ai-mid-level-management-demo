package com.example.aimiddleware.gateway;

import com.example.aimiddleware.config.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * DeepSeek chat adapter. Embeddings use local vectors by default because DeepSeek exposes chat, not embeddings.
 */
public class DeepSeekAiGateway implements AiGateway {
    private final RestClient.Builder clientBuilder;
    private final AiProperties properties;
    private final DemoAiGateway localEmbedding = new DemoAiGateway();

    public DeepSeekAiGateway(RestClient.Builder clientBuilder, AiProperties properties) {
        this.clientBuilder = clientBuilder;
        this.properties = properties;
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        AiProperties.Chat config = properties.getChat();
        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
            throw new IllegalStateException("DeepSeek API 密钥未配置，请设置 DEEPSEEK_API_KEY");
        }
        if (config.getModel() == null || config.getModel().isBlank()) {
            throw new IllegalStateException("DeepSeek 模型名称未配置");
        }
        List<Map<String, String>> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank())
            messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        JsonNode response = post(config.getBaseUrl(), config.getApiKey(), "/chat/completions",
                Map.of("model", config.getModel(), "messages", messages));
        JsonNode content = response.path("choices").path(0).path("message").path("content");
        if (content.isTextual()) return content.asText();
        throw new IllegalStateException("DeepSeek 响应中没有 choices[0].message.content");
    }

    @Override
    public List<Double> embed(String text) {
        AiProperties.Embedding config = properties.getEmbedding();
        if ("local".equalsIgnoreCase(config.getProvider())) return localEmbedding.embed(text);
        if (!"openai-compatible".equalsIgnoreCase(config.getProvider())) {
            throw new IllegalStateException("AI_EMBEDDING_PROVIDER 仅支持 local 或 openai-compatible");
        }
        if (config.getApiKey() == null || config.getApiKey().isBlank()
                || config.getModel() == null || config.getModel().isBlank()) {
            throw new IllegalStateException("外部 Embedding API 需要配置 AI_EMBEDDING_API_KEY 和 AI_EMBEDDING_MODEL");
        }
        JsonNode response = post(config.getBaseUrl(), config.getApiKey(), "/embeddings",
                Map.of("model", config.getModel(), "input", text));
        JsonNode values = response.path("data").path(0).path("embedding");
        if (!values.isArray() || values.isEmpty())
            throw new IllegalStateException("Embedding 响应中没有 data[0].embedding");
        List<Double> vector = new ArrayList<>(values.size());
        values.forEach(value -> vector.add(value.asDouble()));
        return vector;
    }

    @Override
    public String providerName() {
        return "deepseek";
    }

    private JsonNode post(String baseUrl, String apiKey, String path, Object body) {
        if (baseUrl == null || baseUrl.isBlank()) throw new IllegalStateException("AI 接口地址未配置");
        String url = baseUrl.replaceAll("/+$", "") + path;
        try {
            return clientBuilder.build().post().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("AI 服务返回 HTTP " + ex.getStatusCode().value(), ex);
        } catch (RestClientException ex) {
            throw new IllegalStateException("无法连接 AI 服务，请检查地址、网络和证书", ex);
        }
    }
}
