package com.example.aidemo.dto;

import java.util.ArrayList;
import java.util.List;

/** POST /ai/chat/detail 响应：模型回答 + RAG 命中片段溯源 */
public class ChatRagAnswer {

    private String reply;
    private List<RagSourceItem> ragSources = new ArrayList<>();

    public ChatRagAnswer() {
    }

    public ChatRagAnswer(String reply, List<RagSourceItem> ragSources) {
        this.reply = reply;
        this.ragSources = ragSources != null ? ragSources : new ArrayList<>();
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public List<RagSourceItem> getRagSources() {
        return ragSources;
    }

    public void setRagSources(List<RagSourceItem> ragSources) {
        this.ragSources = ragSources;
    }
}
