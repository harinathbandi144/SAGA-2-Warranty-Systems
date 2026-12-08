
package com.saga2.rag_service.controller;

import com.saga2.rag_service.dto.DocumentUploadResponse;
import com.saga2.rag_service.ingestion.DocumentIngestionService;
import com.saga2.rag_service.service.EmbeddingService;
import com.saga2.rag_service.service.TextChunkingService;
import com.saga2.rag_service.service.VectorStoreService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentIngestionService documentIngestionService;
    private final TextChunkingService textChunkingService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    public DocumentController(
            DocumentIngestionService documentIngestionService,
            TextChunkingService textChunkingService,
            EmbeddingService embeddingService,
            VectorStoreService vectorStoreService) {

        this.documentIngestionService = documentIngestionService;
        this.textChunkingService = textChunkingService;
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public DocumentUploadResponse uploadDocument(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        // Step 1: Extract PDF text
        String extractedText =
                documentIngestionService.extractFile(file);

        // Step 2: Split text into chunks
        List<String> chunks =
                textChunkingService.splitText(extractedText);

        // Step 3: Generate embeddings
        List<float[]> embeddings =
                embeddingService.generateEmbeddings(chunks);

        // Step 4: Generate a consistent document ID
        String documentId = UUID.nameUUIDFromBytes(
                file.getBytes()
        ).toString();

        // Step 5: Save chunks and embeddings to PostgreSQL
        int storedChunkCount = vectorStoreService.saveChunks(
                documentId,
                file.getOriginalFilename(),
                chunks,
                embeddings
        );

        // Step 6: Get embedding dimension
        int embeddingDimension = embeddings.isEmpty()
                ? 0
                : embeddings.get(0).length;

        // Step 7: Get first embedding preview
        List<Float> preview = new ArrayList<>();

        if (!embeddings.isEmpty()) {

            float[] firstEmbedding = embeddings.get(0);

            for (int i = 0;
                 i < Math.min(5, firstEmbedding.length);
                 i++) {

                preview.add(firstEmbedding[i]);
            }
        }

        // Step 8: Return response
        return new DocumentUploadResponse(
                file.getOriginalFilename(),
                documentId,
                file.getSize(),
                extractedText.length(),
                chunks.size(),
                embeddings.size(),
                embeddingDimension,
                storedChunkCount,
                preview
        );
    }
}
