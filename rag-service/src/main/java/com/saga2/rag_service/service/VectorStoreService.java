package com.saga2.rag_service.service;


import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.EmbeddedDocument;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final VectorStore vectorStore;

    public int saveChunks(
            String documentId,
            String fileName,
            List<String> chunks,
            List<float[]> embeddings
    ){
        if (chunks.size() != embeddings.size()){
            throw new IllegalArgumentException("Chunks and embeddings count must match");
        }

        List<EmbeddedDocument> documents = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            // Generate a stable ID for each chunk
            String chunkId = UUID.nameUUIDFromBytes(
                    (documentId + ":" + i)
                            .getBytes(StandardCharsets.UTF_8)
            ).toString();
            // Create Spring AI Document
            Document document = new Document(
                    chunkId,
                    chunks.get(i),
                    Map.of(
                            "documentId", documentId,
                            "fileName", fileName,
                            "chunkIndex", i
                    )
            );

            // Pair document with its existing embedding
            EmbeddedDocument embeddedDocument =
                    new EmbeddedDocument(
                            document,
                            embeddings.get(i)
                    );

            documents.add(embeddedDocument);
        }

        // Save all chunks and embeddings to PostgreSQL
        vectorStore.upsert(documents);

        return documents.size();

    }
}
