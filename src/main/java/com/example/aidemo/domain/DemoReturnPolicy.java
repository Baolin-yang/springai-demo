package com.example.aidemo.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 客服演示-退换货政策
 * @TableName demo_return_policy
 */
public class DemoReturnPolicy implements Serializable {
    /**
     * 
     */
    private Long id;

    /**
     * 类目名称
     */
    private String category;

    /**
     * 政策正文
     */
    private String policyText;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;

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
     * 类目名称
     */
    public String getCategory() {
        return category;
    }

    /**
     * 类目名称
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * 政策正文
     */
    public String getPolicyText() {
        return policyText;
    }

    /**
     * 政策正文
     */
    public void setPolicyText(String policyText) {
        this.policyText = policyText;
    }

    /**
     * 
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * 
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * 
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * 
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}