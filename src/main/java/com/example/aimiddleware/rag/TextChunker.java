package com.example.aimiddleware.rag;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {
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
