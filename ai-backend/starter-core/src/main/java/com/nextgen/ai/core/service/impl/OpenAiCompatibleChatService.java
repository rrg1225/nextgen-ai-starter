package com.nextgen.ai.core.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nextgen.ai.core.config.AiProperties;
import com.nextgen.ai.core.model.ChatMessage;
import com.nextgen.ai.core.model.ChatStreamRequest;
import com.nextgen.ai.core.service.AiChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * OpenAI Chat Completions 兼容协议的流式实现。
 * <p>
 * 通过 WebClient 消费厂商 SSE，解析 {@code data: {...}} 行并提取 delta.content，
 * 再向上游（Controller）透传为纯文本增量。
 */
public class OpenAiCompatibleChatService implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleChatService.class);
    private static final String SSE_DONE = "[DONE]";
    
    // 重试配置常量
    private static final int RETRY_MAX_ATTEMPTS = 3;
    private static final int RETRY_DELAY_SECONDS = 2;
    private static final int HTTP_BAD_GATEWAY = 502;
    private static final int HTTP_SERVICE_UNAVAILABLE = 503;

    private final WebClient webClient;
    private final AiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OpenAiCompatibleChatService(WebClient webClient, AiProperties properties) {
        this.webClient = webClient;
        this.properties = properties;
    }

    @Override
    public Flux<String> streamChat(ChatStreamRequest request) {
        validateConfig();
        List<ChatMessage> messages = buildMessages(request);

        Map<String, Object> body = new HashMap<>();
        body.put("model", properties.getModel());
        body.put("stream", true);
        body.put("messages", messages);

        return webClient.post()
                .uri(properties.getChatPath())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .body(BodyInserters.fromValue(body))
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {})
                .retryWhen(Retry.backoff(RETRY_MAX_ATTEMPTS, Duration.ofSeconds(RETRY_DELAY_SECONDS))
                        .filter(throwable -> isRetryableException(throwable)))
                .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .mapNotNull(ServerSentEvent::data)
                .filter(StringUtils::hasText)
                .filter(data -> !SSE_DONE.equals(data))
                .flatMap(data -> Mono.fromCallable(() -> parseDelta(data)))
                .flatMap(opt -> opt.map(Flux::just).orElseGet(Flux::empty))
                .doOnError(e -> log.error("LLM stream failed, conversationId={}",
                        request.getConversationId(), e))
                .onErrorMap(this::handleWebClientError);
    }

    private void validateConfig() {
        if (!StringUtils.hasText(properties.getApiKey())) {
            throw new IllegalStateException("未配置 ai.api-key，请在 application-dev.yml 中设置");
        }
    }

    /**
     * 合并历史与本次 prompt，构造厂商所需 messages 数组。
     */
    private List<ChatMessage> buildMessages(ChatStreamRequest request) {
        List<ChatMessage> messages = new ArrayList<>();
        if (request.getMessages() != null) {
            messages.addAll(request.getMessages());
        }
        if (StringUtils.hasText(request.getPrompt())) {
            messages.add(ChatMessage.user(request.getPrompt()));
        }
        if (messages.isEmpty()) {
            throw new IllegalArgumentException("prompt 与 messages 不能同时为空");
        }
        return messages;
    }

    /**
     * 判断异常是否可重试
     * 502 Bad Gateway 或 503 Service Unavailable 时进行重试
     */
    private boolean isRetryableException(Throwable throwable) {
        if (throwable instanceof WebClientResponseException) {
            WebClientResponseException ex = (WebClientResponseException) throwable;
            int statusCode = ex.getStatusCode().value();
            return statusCode == HTTP_BAD_GATEWAY || statusCode == HTTP_SERVICE_UNAVAILABLE;
        }
        return false;
    }

    /**
     * 处理 WebClient 异常，提取真实的 HTTP 状态码和响应体
     */
    private Throwable handleWebClientError(Throwable throwable) {
        if (throwable instanceof WebClientResponseException) {
            WebClientResponseException ex = (WebClientResponseException) throwable;
            int statusCode = ex.getStatusCode().value();
            String responseBody = ex.getResponseBodyAsString();
            String errorDetail = StringUtils.hasText(responseBody) ? responseBody : ex.getMessage();
            String errorMsg = String.format("LLM API 调用失败 [HTTP %d]: %s", statusCode, errorDetail);
            return new IllegalStateException(errorMsg, ex);
        }
        // 非 WebClientResponseException 的其他异常
        return new IllegalStateException("大模型流式调用失败: " + throwable.getMessage(), throwable);
    }

    /**
     * 解析 OpenAI 流式 JSON：choices[0].delta.content
     */
    private java.util.Optional<String> parseDelta(String data) throws Exception {
        JsonNode root = objectMapper.readTree(data);
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            return java.util.Optional.empty();
        }
        JsonNode delta = choices.get(0).path("delta");
        JsonNode content = delta.path("content");
        if (content.isMissingNode() || content.isNull()) {
            return java.util.Optional.empty();
        }
        String text = content.asText();
        return StringUtils.hasText(text) ? java.util.Optional.of(text) : java.util.Optional.empty();
    }
}
