package com.example.aidemo.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName chat_session
 */
public class ChatSession implements Serializable {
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
    private String userId;

    /**
     * 
     */
    private Date createTime;

    /**
     * 
     */
    private Date lastActiveTime;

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
    public String getUserId() {
        return userId;
    }

    /**
     * 
     */
    public void setUserId(String userId) {
        this.userId = userId;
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

    /**
     * 
     */
    public Date getLastActiveTime() {
        return lastActiveTime;
    }

    /**
     * 
     */
    public void setLastActiveTime(Date lastActiveTime) {
        this.lastActiveTime = lastActiveTime;
    }
}