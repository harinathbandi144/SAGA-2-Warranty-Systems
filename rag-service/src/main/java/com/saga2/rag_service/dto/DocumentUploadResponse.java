package com.saga2.rag_service.dto;

import java.util.List;

public record DocumentUploadResponse(
        String fileName,
        String documentId,
        long fileSize,
        int characterCount,
        int chunkCount,
        int embeddingCount,
        int embeddingDimension,
        int storedChunkCount,
        List<Float> firstEmbeddingPreview
) {
}
