package com.nextgen.ai.core.config;

import com.nextgen.ai.core.service.AiChatService;
import com.nextgen.ai.core.service.impl.OpenAiCompatibleChatService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * starter-core 自动装配：注册 WebClient 与默认的流式对话实现。
 */
@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiCoreAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WebClient aiWebClient(AiProperties properties) {
        return WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    @Bean
    @ConditionalOnMissingBean(AiChatService.class)
    public AiChatService aiChatService(WebClient aiWebClient, AiProperties properties) {
        return new OpenAiCompatibleChatService(aiWebClient, properties);
    }
}
