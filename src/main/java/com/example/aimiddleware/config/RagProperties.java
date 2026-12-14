package com.example.aimiddleware.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rag")
public class RagProperties {
    private String uploadDir = "./data/uploads";
    private int chunkSize = 800;
    private int chunkOverlap = 100;
    private int topK = 4;

    /** @return 过滤后文档的本地保存目录 */
    public String getUploadDir() { return uploadDir; }
    /** @param uploadDir 设置过滤后文档的本地保存目录 */
    public void setUploadDir(String uploadDir) { this.uploadDir = uploadDir; }
    /** @return 每个文本片段目标字符数 */
    public int getChunkSize() { return chunkSize; }
    /** @param chunkSize 设置文本切片的目标字符数 */
    public void setChunkSize(int chunkSize) { this.chunkSize = chunkSize; }
    /** @return 相邻切片之间重复保留的字符数 */
    public int getChunkOverlap() { return chunkOverlap; }
    /** @param chunkOverlap 设置相邻切片的重叠字符数 */
    public void setChunkOverlap(int chunkOverlap) { this.chunkOverlap = chunkOverlap; }
    /** @return 未在请求中指定 topK 时默认召回的片段数 */
    public int getTopK() { return topK; }
    /** @param topK 设置默认召回片段数 */
    public void setTopK(int topK) { this.topK = topK; }
}
