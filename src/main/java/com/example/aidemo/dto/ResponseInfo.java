package com.example.aidemo.dto;

public class ResponseInfo<T> {
    private String status;
    private String msg;
    private T data;

    public ResponseInfo() {
    }

    public ResponseInfo(String status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    public ResponseInfo(String status, String msg, T data) {
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
