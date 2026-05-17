package com.nextgen.ai.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 流式对话请求体，由 Web 层组装后传入 Service。
 */
public class ChatStreamRequest {

    /** 可选：用于落库或上下文关联 */
    private String conversationId;

    /** 本次用户输入（快捷字段，会与 history 合并） */
    private String prompt;

    /** 多轮历史（可选） */
    private List<ChatMessage> messages = new ArrayList<>();

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
}
