package com.example.aimiddleware.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    private List<String> sensitiveWords = new ArrayList<>();

    public List<String> getSensitiveWords() { return sensitiveWords; }
    public void setSensitiveWords(List<String> sensitiveWords) { this.sensitiveWords = sensitiveWords; }
}
