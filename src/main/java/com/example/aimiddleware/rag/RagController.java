package com.example.aimiddleware.rag;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/rag")
public class RagController {
    private final RagService ragService;

    /** 创建 RAG HTTP 控制器。
     * @param ragService 负责文档索引和检索问答的服务
     */
    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    /** 接收 multipart/form-data 上传文件并建立文档索引。
     * @param file 名为 file 的 UTF-8 TXT 或 Markdown 文件
     * @return 新建索引的文档信息
     */
    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentUploadResponse upload(@RequestPart("file") MultipartFile file) {
        return ragService.upload(file);
    }

    /** 接收问题并执行检索增强回答。
     * @param request 包含问题文本和可选召回数量的请求
     * @return 模型回答及相关文档片段来源
     */
    @PostMapping("/ask")
    public RagChatResponse ask(@Valid @RequestBody RagChatRequest request) {
        return ragService.ask(request.question(), request.topK());
    }
}
