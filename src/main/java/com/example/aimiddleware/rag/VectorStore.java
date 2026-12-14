package com.example.aimiddleware.rag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class VectorStore {
    private final List<StoredChunk> chunks = new ArrayList<>();

    public synchronized void addAll(List<StoredChunk> newChunks) {
        chunks.addAll(newChunks);
    }

    public synchronized List<ScoredChunk> search(List<Double> query, int topK) {
        return chunks.stream()
                .map(chunk -> new ScoredChunk(chunk, cosine(query, chunk.embedding())))
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(Math.max(1, topK))
                .toList();
    }

    public synchronized int size() {
        return chunks.size();
    }

    private double cosine(List<Double> left, List<Double> right) {
        if (left == null || right == null || left.isEmpty() || left.size() != right.size()) return 0;
        double dot = 0;
        double leftNorm = 0;
        double rightNorm = 0;
        for (int i = 0; i < left.size(); i++) {
            double a = left.get(i);
            double b = right.get(i);
            dot += a * b;
            leftNorm += a * a;
            rightNorm += b * b;
        }
        if (leftNorm == 0 || rightNorm == 0) return 0;
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    public record StoredChunk(String documentId, String fileName, int chunkIndex, String content,
                              List<Double> embedding) { }
    public record ScoredChunk(StoredChunk chunk, double score) { }
}
