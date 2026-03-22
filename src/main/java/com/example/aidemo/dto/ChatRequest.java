package com.example.aidemo.dto;

/**
 * POST /ai/chat 请求体
 */
public class ChatRequest {
    private String message;
    private String sessionId;
    /** 可选：写入 chat_session.user_id */
    private String userId;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
