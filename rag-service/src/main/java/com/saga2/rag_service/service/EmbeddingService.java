package com.saga2.rag_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public List<float[]> generateEmbeddings(List<String> chunks){

        List<float[]> embeddings = new ArrayList<>();

        for(String chunk: chunks){
            float[] vector = embeddingModel.embed(chunk);
            embeddings.add(vector);
        }
        return embeddings;
    }
}
