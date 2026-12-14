package com.example.aimiddleware.rag;

import java.util.List;

public record RagChatResponse(String answer, String provider, List<Source> sources) {
    public record Source(String documentId, String fileName, int chunkIndex, double score) { }
}
