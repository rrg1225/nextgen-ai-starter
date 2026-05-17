package com.nextgen.ai.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 大模型接入配置，所有敏感信息从 application.yml / application-dev.yml 读取。
 * <p>
 * 示例配置：
 * <pre>
 * ai:
 *   api-key: ${AI_API_KEY}
 *   base-url: https://api.openai.com
 *   model: gpt-4o-mini
 *   chat-path: /v1/chat/completions
 * </pre>
 */
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /** 厂商 API Key，禁止在代码中硬编码 */
    private String apiKey;

    /** API 根地址，兼容 OpenAI / 国内中转 / Gemini 兼容网关 */
    private String baseUrl = "https://api.openai.com";

    /** 默认模型名称 */
    private String model = "gpt-4o-mini";

    /** 对话补全路径（OpenAI 兼容一般为 /v1/chat/completions） */
    private String chatPath = "/v1/chat/completions";

    /** 单次请求超时（秒） */
    private int timeoutSeconds = 120;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getChatPath() {
        return chatPath;
    }

    public void setChatPath(String chatPath) {
        this.chatPath = chatPath;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }
}
