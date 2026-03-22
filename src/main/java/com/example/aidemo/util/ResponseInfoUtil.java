package com.example.aidemo.util;

import com.example.aidemo.dto.ResponseInfo;
import com.example.aidemo.enums.HttpCodeEnum;

public class ResponseInfoUtil {
    public static <T> ResponseInfo<T> createResponseInfo(HttpCodeEnum code, String msg, T data) {
        return new ResponseInfo<>(code.getValue(), msg, data);
    }
    public static ResponseInfo<Object> createResponseInfo(HttpCodeEnum code, String msg) {
        return new ResponseInfo<>(code.getValue(), msg);
    }
    public static <T> ResponseInfo<T> success(String msg, T data) {
        return createResponseInfo(HttpCodeEnum.success, msg, data);
    }
    public static ResponseInfo<Object> failed(String msg) {
        return createResponseInfo(HttpCodeEnum.failed, msg);
    }
}
