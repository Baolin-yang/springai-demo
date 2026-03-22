package com.example.aidemo.enums;

public enum HttpCodeEnum {
    success("success"),
    failed("failed");

    private final String value;

    HttpCodeEnum(String value){
        this.value = value;
    }

    public String getValue(){
        return value;
    }
}
