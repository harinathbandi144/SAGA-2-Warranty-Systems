
package com.saga2.rag_service.controller;

import com.saga2.rag_service.dto.AskQuestionRequest;
import com.saga2.rag_service.service.AiService;
import com.saga2.rag_service.service.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/ask")
    public String askQuestion(@RequestBody AskQuestionRequest request) {
        return aiService.askQuestion(request.question());
    }
}