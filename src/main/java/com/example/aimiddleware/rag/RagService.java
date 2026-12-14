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

    public RagService(AiGateway aiGateway, VectorStore vectorStore, TextChunker chunker,
                      RagProperties properties, ContentSafetyService safetyService) {
        this.aiGateway = aiGateway;
        this.vectorStore = vectorStore;
        this.chunker = chunker;
        this.properties = properties;
        this.safetyService = safetyService;
    }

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
