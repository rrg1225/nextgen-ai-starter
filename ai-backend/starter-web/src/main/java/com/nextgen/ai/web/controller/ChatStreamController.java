package com.nextgen.ai.web.controller;

import com.nextgen.ai.core.model.ChatStreamRequest;
import com.nextgen.ai.core.service.AiChatService;
import com.nextgen.ai.web.validation.ChatRequestValidator;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 将 starter-core 的文本增量流封装为 SSE 推送给前端。
 * <p>
 * 前端 {@code streamChat} 约定：每条 SSE 的 data 为纯文本片段。
 */
@CrossOrigin(
        origins = {
                "http://localhost:5173",
                "http://127.0.0.1:5173"
        },
        allowedHeaders = "*",
        allowCredentials = "true"
)
@RestController
@RequestMapping("/api/chat")
public class ChatStreamController {

    private final AiChatService aiChatService;

    public ChatStreamController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> stream(@RequestBody ChatStreamRequest request) {
        ChatRequestValidator.validate(request);
        return aiChatService.streamChat(request)
                .map(chunk -> ServerSentEvent.builder(chunk).build());
    }
}
