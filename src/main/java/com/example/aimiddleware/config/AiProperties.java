package com.example.aimiddleware.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai")
public class AiProperties {
    private String provider = "deepseek";
    private Chat chat = new Chat();
    private Embedding embedding = new Embedding();

    /** @return 当前聊天模型适配器名称，例如 deepseek 或 demo */
    public String getProvider() { return provider; }
    /** @param provider 设置要启用的聊天模型适配器名称 */
    public void setProvider(String provider) { this.provider = provider; }
    /** @return 聊天模型的地址、密钥和模型名配置 */
    public Chat getChat() { return chat; }
    /** @param chat 替换聊天模型连接配置 */
    public void setChat(Chat chat) { this.chat = chat; }
    /** @return Embedding 提供方及其接口连接配置 */
    public Embedding getEmbedding() { return embedding; }
    /** @param embedding 替换 Embedding 配置 */
    public void setEmbedding(Embedding embedding) { this.embedding = embedding; }

    public static class Chat {
        private String baseUrl;
        private String apiKey;
        private String model;
        /** @return 聊天 API 的根地址 */
        public String getBaseUrl() { return baseUrl; }
        /** @param baseUrl 设置聊天 API 的根地址 */
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        /** @return 用于授权聊天请求的密钥 */
        public String getApiKey() { return apiKey; }
        /** @param apiKey 设置聊天 API 密钥 */
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        /** @return 请求中指定的聊天模型名称 */
        public String getModel() { return model; }
        /** @param model 设置请求中使用的聊天模型名称 */
        public void setModel(String model) { this.model = model; }
    }

    public static class Embedding {
        private String provider = "local";
        private String baseUrl;
        private String apiKey;
        private String model;
        /** @return 向量化实现类型，local 表示本地向量，openai-compatible 表示远端接口 */
        public String getProvider() { return provider; }
        /** @param provider 设置向量化实现类型 */
        public void setProvider(String provider) { this.provider = provider; }
        /** @return 外部 Embedding API 的根地址 */
        public String getBaseUrl() { return baseUrl; }
        /** @param baseUrl 设置外部 Embedding API 根地址 */
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        /** @return 外部 Embedding API 的授权密钥 */
        public String getApiKey() { return apiKey; }
        /** @param apiKey 设置外部 Embedding API 密钥 */
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        /** @return 外部 Embedding API 使用的模型名称 */
        public String getModel() { return model; }
        /** @param model 设置外部 Embedding API 的模型名称 */
        public void setModel(String model) { this.model = model; }
    }
}
