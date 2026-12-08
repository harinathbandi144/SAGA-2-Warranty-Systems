package com.saga2.rag_service.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final SemanticSearchService semanticSearchService;

    public AiService(ChatClient.Builder builder, SemanticSearchService semanticSearchService){
        this.chatClient = builder.build();
        this.semanticSearchService = semanticSearchService;
    }

    public String askQuestion(String question){
        List<Document> documents = semanticSearchService.search(question);

        if (documents.isEmpty()){
            return "I couldn't find relevant information in the uploaded documents.";
        }

        StringBuilder content = new StringBuilder();

        for(Document document : documents){
            content.append(document.getText())
                    .append("\n\n");
        }

        String prompt = """
                You are an assistant answering questions
                about the uploaded automotive warranty documents.

                Answer using ONLY the information provided
                in the context below.

                If the answer is not available in the context,
                clearly say that you don't have enough information.

                Do not invent facts or implementation details.

                CONTEXT:
                %s

                QUESTION:
                %s

                ANSWER:
                """.formatted(content, question);
        // 4. Send prompt to Qwen
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
