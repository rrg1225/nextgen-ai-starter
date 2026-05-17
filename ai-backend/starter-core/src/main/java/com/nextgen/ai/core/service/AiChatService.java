package com.nextgen.ai.core.service;

import com.nextgen.ai.core.model.ChatStreamRequest;
import reactor.core.publisher.Flux;

/**
 * 通用大模型对话服务接口。
 * <p>
 * 实现类负责对接具体厂商（OpenAI 兼容、Gemini 代理等），
 * 对外统一暴露 {@link Flux} 文本增量，供 Web 层通过 SSE 推送给前端。
 */
public interface AiChatService {

    /**
     * 流式对话：每个元素为模型返回的一段文本增量（delta content）。
     *
     * @param request 对话请求（含 prompt 与可选历史）
     * @return 文本增量流；完成或出错时流结束
     */
    Flux<String> streamChat(ChatStreamRequest request);
}
