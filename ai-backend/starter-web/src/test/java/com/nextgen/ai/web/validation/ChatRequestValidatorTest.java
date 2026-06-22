package com.nextgen.ai.web.validation;

import com.nextgen.ai.core.model.ChatMessage;
import com.nextgen.ai.core.model.ChatStreamRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatRequestValidatorTest {

    @Test
    void acceptsPromptOnlyRequests() {
        ChatStreamRequest request = new ChatStreamRequest();
        request.setPrompt("Explain SSE streaming.");

        assertDoesNotThrow(() -> ChatRequestValidator.validate(request));
    }

    @Test
    void rejectsEmptyRequests() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> ChatRequestValidator.validate(new ChatStreamRequest())
        );

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void rejectsOversizedPrompts() {
        ChatStreamRequest request = new ChatStreamRequest();
        request.setPrompt("x".repeat(ChatRequestValidator.MAX_PROMPT_CHARS + 1));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> ChatRequestValidator.validate(request)
        );

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, error.getStatusCode());
    }

    @Test
    void rejectsTooManyContextMessages() {
        ChatStreamRequest request = new ChatStreamRequest();
        request.setPrompt("hello");
        List<ChatMessage> messages = new ArrayList<>();
        for (int i = 0; i < ChatRequestValidator.MAX_CONTEXT_MESSAGES + 1; i += 1) {
            messages.add(ChatMessage.user("message " + i));
        }
        request.setMessages(messages);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> ChatRequestValidator.validate(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
