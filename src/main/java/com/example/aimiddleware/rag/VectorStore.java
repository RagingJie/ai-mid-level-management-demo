package com.example.aimiddleware.rag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class VectorStore {
    private final List<StoredChunk> chunks = new ArrayList<>();

    /** 将文档片段及其向量追加到进程内索引。
     * @param newChunks 完整计算好向量的文档片段
     */
    public synchronized void addAll(List<StoredChunk> newChunks) {
        chunks.addAll(newChunks);
    }

    /** 计算查询向量与每个片段的余弦相似度并返回得分最高的片段。
     * @param query 用户问题的向量
     * @param topK 最多返回的结果数量
     * @return 按相似度从高到低排序的片段及分数
     */
    public synchronized List<ScoredChunk> search(List<Double> query, int topK) {
        return chunks.stream()
                .map(chunk -> new ScoredChunk(chunk, cosine(query, chunk.embedding())))
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(Math.max(1, topK))
                .toList();
    }

    /** 返回当前索引中的片段总数。
     * @return 内存中已保存的文本片段数量
     */
    public synchronized int size() {
        return chunks.size();
    }

    /** 计算两个向量的余弦相似度；维度不一致或零向量时返回 0。
     * @param left 查询向量
     * @param right 文档片段向量
     * @return 余弦相似度分数
     */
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

    /** 存放一个已向量化文档片段的记录。
     * @param documentId 所属文档 ID
     * @param fileName 脱敏后的原始文件名
     * @param chunkIndex 该片段在文档中的零起始序号
     * @param content 经安全过滤后的原文片段
     * @param embedding 片段对应的向量
     */
    public record StoredChunk(String documentId, String fileName, int chunkIndex, String content,
                              List<Double> embedding) { }
    /** 相似度搜索结果。
     * @param chunk 命中的原始片段及向量信息
     * @param score 查询与片段之间的相似度
     */
    public record ScoredChunk(StoredChunk chunk, double score) { }
}
