package com.example.aimiddleware.rag;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {
    /** 将文本按目标长度切片，并保留受限的相邻重叠文本。
     * @param text 待切分的原始文本
     * @param requestedSize 请求的目标切片字符数，最小按 100 处理
     * @param requestedOverlap 请求的相邻切片重叠字符数，最多不超过切片长度的一半
     * @return 按顺序排列的非空文本片段
     */
    public List<String> split(String text, int requestedSize, int requestedOverlap) {
        int size = Math.max(100, requestedSize);
        int overlap = Math.max(0, Math.min(requestedOverlap, size / 2));
        List<String> chunks = new ArrayList<>();
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').strip();
        if (normalized.isEmpty()) return chunks;

        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + size);
            if (end < normalized.length()) {
                int preferred = lastBoundary(normalized, start, end);
                if (preferred > start + size / 2) end = preferred;
            }
            String chunk = normalized.substring(start, end).strip();
            if (!chunk.isEmpty()) chunks.add(chunk);
            if (end >= normalized.length()) break;
            start = Math.max(start + 1, end - overlap);
        }
        return chunks;
    }

    /** 在切片范围内查找最后一个换行符或中英文句子结束符。
     * @param text 完整规范化文本
     * @param start 当前片段起点
     * @param end 当前片段最大结束位置
     * @return 最后一个自然边界之后的位置；没有边界时返回 -1
     */
    private int lastBoundary(String text, int start, int end) {
        int boundary = -1;
        for (int i = start; i < end; i++) {
            char value = text.charAt(i);
            if (value == '\n' || value == '。' || value == '！' || value == '？' || value == '；'
                    || value == '.' || value == '!' || value == '?' || value == ';') {
                boundary = i + 1;
            }
        }
        return boundary;
    }
}
