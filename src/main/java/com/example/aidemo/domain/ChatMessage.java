package com.example.aidemo.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName chat_message
 */
public class ChatMessage implements Serializable {
    /**
     * 
     */
    private Long id;

    /**
     * 
     */
    private String sessionId;

    /**
     * 
     */
    private String role;

    /**
     * 
     */
    private String content;

    /**
     * 
     */
    private String intent;

    /**
     * 
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    public Long getId() {
        return id;
    }

    /**
     * 
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * 
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * 
     */
    public String getRole() {
        return role;
    }

    /**
     * 
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * 
     */
    public String getContent() {
        return content;
    }

    /**
     * 
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 
     */
    public String getIntent() {
        return intent;
    }

    /**
     * 
     */
    public void setIntent(String intent) {
        this.intent = intent;
    }

    /**
     * 
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}