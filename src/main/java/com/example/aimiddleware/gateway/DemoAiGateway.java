package com.example.aimiddleware.gateway;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 本地演示适配器：无需密钥，可验证切片、召回和统一调用流程。 */
public class DemoAiGateway implements AiGateway {
    private static final int DIMENSIONS = 256;
    private static final Pattern TOKEN_PATTERN = Pattern.compile("[\\p{IsHan}]|[\\p{L}\\p{N}]+");

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if (systemPrompt != null && systemPrompt.contains("检索资料：")) {
            String context = systemPrompt.substring(systemPrompt.indexOf("检索资料：") + "检索资料：".length()).trim();
            if (context.length() > 360) context = context.substring(0, 360) + "…";
            return "【本地演示回答】以下是检索到的相关资料，真实模型可据此生成自然语言答案：\n" + context;
        }
        return "【本地演示模式】已收到问题：“" + shorten(userPrompt, 160) + "”。配置 DeepSeek API Key 并使用 AI_PROVIDER=deepseek 后将由 DeepSeek 生成回答。";
    }

    @Override
    public List<Double> embed(String text) {
        double[] vector = new double[DIMENSIONS];
        Matcher matcher = TOKEN_PATTERN.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String token = matcher.group();
            int index = Math.floorMod(token.hashCode(), DIMENSIONS);
            vector[index] += 1.0;
            // 把相邻汉字和词片加入特征，便于本地小样例按词面召回。
            if (token.length() > 2 && token.matches("[\\p{IsHan}]+")) {
                for (int i = 0; i < token.length() - 1; i++) {
                    int biGram = Math.floorMod((token.substring(i, i + 2) + "#").hashCode(), DIMENSIONS);
                    vector[biGram] += 0.5;
                }
            }
        }
        double norm = 0;
        for (double value : vector) norm += value * value;
        norm = Math.sqrt(norm);
        List<Double> result = new ArrayList<>(DIMENSIONS);
        for (double value : vector) result.add(norm == 0 ? 0.0 : value / norm);
        return result;
    }

    @Override
    public String providerName() {
        return "demo";
    }

    private String shorten(String value, int maxLength) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "…";
    }
}
