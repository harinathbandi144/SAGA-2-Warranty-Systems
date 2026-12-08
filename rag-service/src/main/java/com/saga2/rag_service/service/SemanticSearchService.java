package com.saga2.rag_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SemanticSearchService {

    private final VectorStore vectorStore;

    public List<Document> search(String question){
        SearchRequest searchRequest = SearchRequest.builder().query(question).topK(4).build();

        return vectorStore.similaritySearch(searchRequest);
    }
}
