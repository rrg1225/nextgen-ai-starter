package com.nextgen.ai.web.controller;

import com.nextgen.ai.core.model.ChatStreamRequest;
import com.nextgen.ai.core.service.AiChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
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

    private static final int MAX_PROMPT_CHARS = 8000;
    private static final int MAX_CONTEXT_MESSAGES = 12;

    private final AiChatService aiChatService;

    public ChatStreamController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> stream(@RequestBody ChatStreamRequest request) {
        validateRequest(request);
        return aiChatService.streamChat(request)
                .map(chunk -> ServerSentEvent.builder(chunk).build());
    }

    private void validateRequest(ChatStreamRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body is required");
        }
        boolean hasPrompt = StringUtils.hasText(request.getPrompt());
        boolean hasMessages = request.getMessages() != null && request.getMessages().stream()
                .anyMatch(message -> StringUtils.hasText(message.getContent()));
        if (!hasPrompt && !hasMessages) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "prompt or messages is required");
        }
        if (hasPrompt && request.getPrompt().length() > MAX_PROMPT_CHARS) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "prompt is too long");
        }
        if (request.getMessages() != null && request.getMessages().size() > MAX_CONTEXT_MESSAGES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "too many context messages");
        }
    }
}
