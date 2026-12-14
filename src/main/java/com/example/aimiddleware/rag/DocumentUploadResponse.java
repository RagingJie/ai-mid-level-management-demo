package com.example.aimiddleware.rag;

public record DocumentUploadResponse(String documentId, String fileName, int chunkCount, String status) { }
