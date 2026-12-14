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

    /** 根据系统提示选择普通演示回复或回显检索片段。
     * @param systemPrompt 系统提示；包含检索资料时会回显其中的资料
     * @param userPrompt 用户输入；仅用于普通聊天演示
     * @return 标注为本地演示模式的文本
     */
    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if (systemPrompt != null && systemPrompt.contains("检索资料：")) {
            String context = systemPrompt.substring(systemPrompt.indexOf("检索资料：") + "检索资料：".length()).trim();
            if (context.length() > 360) context = context.substring(0, 360) + "…";
            return "【本地演示回答】以下是检索到的相关资料，真实模型可据此生成自然语言答案：\n" + context;
        }
        return "【本地演示模式】已收到问题：“" + shorten(userPrompt, 160) + "”。配置 DeepSeek API Key 并使用 AI_PROVIDER=deepseek 后将由 DeepSeek 生成回答。";
    }

    /** 使用确定性的词面哈希特征生成归一化向量，便于无外部服务时演示检索。
     * @param text 要编码的文本
     * @return 固定为 256 维的归一化向量
     */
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

    /** 标识当前适配器为本地演示实现。
     * @return 固定字符串 demo
     */
    @Override
    public String providerName() {
        return "demo";
    }

    /** 将过长的演示输入截断，避免回显内容占用过多响应空间。
     * @param value 待截断文本
     * @param maxLength 最大保留字符数
     * @return 原文本或截断后附省略号的文本
     */
    private String shorten(String value, int maxLength) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "…";
    }
}
