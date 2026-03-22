package com.example.aidemo.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 客服演示-订单
 * @TableName demo_order
 */
public class DemoOrder implements Serializable {
    /**
     * 
     */
    private Long id;

    /**
     * 订单号，业务唯一
     */
    private String orderNo;

    /**
     * 订单状态
     */
    private String status;

    /**
     * 物流公司/方式
     */
    private String logistics;

    /**
     * 预计送达、退款说明等
     */
    private String remark;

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
     * 订单号，业务唯一
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 订单号，业务唯一
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 订单状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 订单状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 物流公司/方式
     */
    public String getLogistics() {
        return logistics;
    }

    /**
     * 物流公司/方式
     */
    public void setLogistics(String logistics) {
        this.logistics = logistics;
    }

    /**
     * 预计送达、退款说明等
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 预计送达、退款说明等
     */
    public void setRemark(String remark) {
        this.remark = remark;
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