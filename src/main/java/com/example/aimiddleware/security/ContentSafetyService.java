package com.example.aimiddleware.security;

import com.example.aimiddleware.config.SecurityProperties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class ContentSafetyService {
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)(1[3-9]\\d)\\d{4}(\\d{4})(?!\\d)");
    private static final Pattern EMAIL = Pattern.compile("([A-Za-z0-9._%+-])[A-Za-z0-9._%+-]*(@[A-Za-z0-9.-]+\\.[A-Za-z]{2,})");
    private static final Pattern CHINA_ID = Pattern.compile("(?<!\\d)\\d{17}[\\dXx](?!\\d)");
    private static final Pattern LONG_NUMBER = Pattern.compile("(?<!\\d)\\d{16,19}(?!\\d)");

    private final SecurityProperties properties;

    /** 创建安全处理服务并注入敏感词配置。
     * @param properties 敏感词过滤配置
     */
    public ContentSafetyService(SecurityProperties properties) {
        this.properties = properties;
    }

    /** 在把文本发送给模型前过滤敏感词并遮盖常见个人信息。
     * @param text 原始用户输入或待索引文档内容
     * @return 经过敏感词替换和个人信息脱敏的文本
     */
    public String filterInput(String text) {
        return maskPersonalData(maskSensitiveWords(text));
    }

    /** 在内容返回客户端前过滤敏感词并遮盖常见个人信息。
     * @param text 模型回答、文件名或业务标签
     * @return 安全处理后的文本
     */
    public String sanitizeOutput(String text) {
        return maskPersonalData(maskSensitiveWords(text));
    }

    /** 按配置词表将敏感词替换为统一占位符。
     * @param text 待处理文本
     * @return 敏感词被替换后的文本
     */
    private String maskSensitiveWords(String text) {
        if (text == null) return "";
        String result = text;
        for (String word : properties.getSensitiveWords()) {
            if (word != null && !word.isBlank()) result = result.replace(word, "[已过滤]");
        }
        return result;
    }

    /** 依次遮盖手机号、邮箱、身份证号和长数字串。
     * @param text 待处理文本
     * @return 个人信息被部分遮盖后的文本
     */
    private String maskPersonalData(String text) {
        String result = replace(PHONE, text, matcher -> matcher.group(1) + "****" + matcher.group(2));
        result = replace(EMAIL, result, matcher -> matcher.group(1) + "***" + matcher.group(2));
        result = replace(CHINA_ID, result, matcher -> "**************" + matcher.group().substring(14));
        return replace(LONG_NUMBER, result, matcher -> "************" + matcher.group().substring(matcher.group().length() - 4));
    }

    /** 对输入中的每个正则匹配项应用替换规则。
     * @param pattern 用于查找待遮盖内容的正则表达式
     * @param input 原始文本
     * @param replacement 根据匹配结果生成替换文本的函数
     * @return 替换所有匹配项后的文本
     */
    private String replace(Pattern pattern, String input, java.util.function.Function<Matcher, String> replacement) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) matcher.appendReplacement(output, Matcher.quoteReplacement(replacement.apply(matcher)));
        matcher.appendTail(output);
        return output.toString();
    }
}
