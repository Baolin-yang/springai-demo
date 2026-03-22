package com.example.aidemo.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 客服演示-商品
 * @TableName demo_product
 */
public class DemoProduct implements Serializable {
    /**
     * 
     */
    private Long id;

    /**
     * 商品名称，用于精确/主键查询
     */
    private String productName;

    /**
     * 单价（元）
     */
    private BigDecimal priceYuan;

    /**
     * 有货/缺货等
     */
    private String stockStatus;

    /**
     * 活动文案
     */
    private String promotion;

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
     * 商品名称，用于精确/主键查询
     */
    public String getProductName() {
        return productName;
    }

    /**
     * 商品名称，用于精确/主键查询
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * 单价（元）
     */
    public BigDecimal getPriceYuan() {
        return priceYuan;
    }

    /**
     * 单价（元）
     */
    public void setPriceYuan(BigDecimal priceYuan) {
        this.priceYuan = priceYuan;
    }

    /**
     * 有货/缺货等
     */
    public String getStockStatus() {
        return stockStatus;
    }

    /**
     * 有货/缺货等
     */
    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }

    /**
     * 活动文案
     */
    public String getPromotion() {
        return promotion;
    }

    /**
     * 活动文案
     */
    public void setPromotion(String promotion) {
        this.promotion = promotion;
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