package com.nextgen.ai.web.validation;

import com.nextgen.ai.core.model.ChatStreamRequest;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

public final class ChatRequestValidator {

    public static final int MAX_PROMPT_CHARS = 8000;
    public static final int MAX_CONTEXT_MESSAGES = 12;

    private ChatRequestValidator() {
    }

    public static void validate(ChatStreamRequest request) {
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
