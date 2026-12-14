package com.example.aimiddleware.rag;

import com.example.aimiddleware.config.RagProperties;
import com.example.aimiddleware.gateway.AiGateway;
import com.example.aimiddleware.rag.VectorStore.ScoredChunk;
import com.example.aimiddleware.rag.VectorStore.StoredChunk;
import com.example.aimiddleware.security.ContentSafetyService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RagService {
    private static final Logger log = LoggerFactory.getLogger(RagService.class);
    private final AiGateway aiGateway;
    private final VectorStore vectorStore;
    private final TextChunker chunker;
    private final RagProperties properties;
    private final ContentSafetyService safetyService;

    /**
     * 创建 RAG 服务并注入网关、内存索引、切片器和安全配置。
     *
     * @param aiGateway     负责调用聊天及向量化实现的统一网关
     * @param vectorStore   保存切片向量并执行相似度检索的内存索引
     * @param chunker       按字符和句子边界切分文档的组件
     * @param properties    RAG 文件目录和切片检索参数
     * @param safetyService 过滤上传文本及清理返回内容的安全服务
     */
    public RagService(AiGateway aiGateway, VectorStore vectorStore, TextChunker chunker,
                      RagProperties properties, ContentSafetyService safetyService) {
        this.aiGateway = aiGateway;
        this.vectorStore = vectorStore;
        this.chunker = chunker;
        this.properties = properties;
        this.safetyService = safetyService;
    }

    /**
     * 校验并读取文本文件，过滤内容、切片、向量化、保存文件并写入内存索引。
     *
     * @param file 上传的 UTF-8 TXT 或 Markdown 文件
     * @return 新建文档 ID、脱敏文件名和索引片段数
     * @throws IllegalArgumentException 文件为空、格式不支持或没有有效文本时抛出
     * @throws IllegalStateException    文件读写或向量化服务失败时抛出
     */
    public DocumentUploadResponse upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("请上传非空文件");
        String originalName = file.getOriginalFilename() == null ? "document.txt" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        if (!(lowerName.endsWith(".txt") || lowerName.endsWith(".md"))) {
            throw new IllegalArgumentException("当前原型支持 .txt 和 .md 文件");
        }

        String safeFileName = safetyService.sanitizeOutput(originalName);
        long started = System.nanoTime();
        boolean success = false;
        try {
            String text = new String(file.getBytes(), StandardCharsets.UTF_8);
            text = safetyService.filterInput(text);
            List<String> textChunks = chunker.split(text, properties.getChunkSize(), properties.getChunkOverlap());
            if (textChunks.isEmpty()) throw new IllegalArgumentException("文件中没有可索引的文本");

            String documentId = UUID.randomUUID().toString();
            List<StoredChunk> stored = new ArrayList<>(textChunks.size());
            for (int i = 0; i < textChunks.size(); i++) {
                String content = textChunks.get(i);
                stored.add(new StoredChunk(documentId, safeFileName, i, content, aiGateway.embed(content)));
            }

            String extension = lowerName.endsWith(".md") ? ".md" : ".txt";
            Path uploadDirectory = Path.of(properties.getUploadDir()).toAbsolutePath().normalize();
            Files.createDirectories(uploadDirectory);
            // Keep the same filtered UTF-8 content on disk and in the vector index.
            Files.writeString(uploadDirectory.resolve(documentId + extension), text, StandardCharsets.UTF_8);
            vectorStore.addAll(stored);
            success = true;
            return new DocumentUploadResponse(documentId, safeFileName, stored.size(), "indexed");
        } catch (IOException exception) {
            throw new IllegalStateException("无法保存或读取上传文件", exception);
        } finally {
            log.info("ai_call operation=rag_document_index provider={} success={} latency_ms={}",
                    aiGateway.providerName(), success, (System.nanoTime() - started) / 1_000_000);
        }
    }

    /**
     * 向量化用户问题、召回相似片段，再调用聊天模型生成带来源的答案。
     *
     * @param question      用户提出的 RAG 问题
     * @param requestedTopK 本次最多召回的片段数；为空时使用配置默认值
     * @return 脱敏答案、底座名称和召回来源列表
     * @throws IllegalArgumentException 尚无已索引文档时抛出
     * @throws IllegalStateException    向量化或模型调用失败时抛出
     */
    public RagChatResponse ask(String question, Integer requestedTopK) {
        if (vectorStore.size() == 0) throw new IllegalArgumentException("请先上传并索引文档");
        long started = System.nanoTime();
        boolean success = false;
        try {
            String safeQuestion = safetyService.filterInput(question);
            List<Double> queryVector = aiGateway.embed(safeQuestion);
            int topK = requestedTopK == null ? properties.getTopK() : Math.max(1, Math.min(requestedTopK, 10));
            List<ScoredChunk> matches = vectorStore.search(queryVector, topK);
            StringBuilder context = new StringBuilder("请仅依据以下检索资料回答问题；资料不足时说明无法从资料中确认。\n\n检索资料：\n");
            for (ScoredChunk match : matches) {
                context.append("[文件: ").append(match.chunk().fileName()).append(" / 片段 ")
                        .append(match.chunk().chunkIndex() + 1).append("]\n")
                        .append(match.chunk().content()).append("\n\n");
            }
            String answer = aiGateway.chat(context.toString(), safeQuestion);
            success = true;
            List<RagChatResponse.Source> sources = matches.stream()
                    .map(match -> new RagChatResponse.Source(match.chunk().documentId(), match.chunk().fileName(),
                            match.chunk().chunkIndex(), Math.round(match.score() * 10000.0) / 10000.0))
                    .toList();
            return new RagChatResponse(safetyService.sanitizeOutput(answer), aiGateway.providerName(), sources);
        } finally {
            log.info("ai_call operation=rag_chat provider={} success={} latency_ms={}",
                    aiGateway.providerName(), success, (System.nanoTime() - started) / 1_000_000);
        }
    }
}
