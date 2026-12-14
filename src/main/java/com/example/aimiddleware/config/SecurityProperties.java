package com.example.aimiddleware.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    private List<String> sensitiveWords = new ArrayList<>();

    /**
     * @return 请求和回答中需要过滤的词语列表
     */
    public List<String> getSensitiveWords() {
        return sensitiveWords;
    }

    /**
     * @param sensitiveWords 替换安全过滤词表
     */
    public void setSensitiveWords(List<String> sensitiveWords) {
        this.sensitiveWords = sensitiveWords;
    }
}
