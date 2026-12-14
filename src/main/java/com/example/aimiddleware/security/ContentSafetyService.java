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

    public ContentSafetyService(SecurityProperties properties) {
        this.properties = properties;
    }

    /** 在上游调用前屏蔽配置的敏感词和常见个人信息。 */
    public String filterInput(String text) {
        return maskPersonalData(maskSensitiveWords(text));
    }

    /** 在结果返回前执行同一套词表过滤和个人信息脱敏。 */
    public String sanitizeOutput(String text) {
        return maskPersonalData(maskSensitiveWords(text));
    }

    private String maskSensitiveWords(String text) {
        if (text == null) return "";
        String result = text;
        for (String word : properties.getSensitiveWords()) {
            if (word != null && !word.isBlank()) result = result.replace(word, "[已过滤]");
        }
        return result;
    }

    private String maskPersonalData(String text) {
        String result = replace(PHONE, text, matcher -> matcher.group(1) + "****" + matcher.group(2));
        result = replace(EMAIL, result, matcher -> matcher.group(1) + "***" + matcher.group(2));
        result = replace(CHINA_ID, result, matcher -> "**************" + matcher.group().substring(14));
        return replace(LONG_NUMBER, result, matcher -> "************" + matcher.group().substring(matcher.group().length() - 4));
    }

    private String replace(Pattern pattern, String input, java.util.function.Function<Matcher, String> replacement) {
        Matcher matcher = pattern.matcher(input);
        StringBuffer output = new StringBuffer();
        while (matcher.find()) matcher.appendReplacement(output, Matcher.quoteReplacement(replacement.apply(matcher)));
        matcher.appendTail(output);
        return output.toString();
    }
}
