package com.example.aidemo.configuration;
import com.example.aidemo.dto.ResponseInfo;
import com.example.aidemo.enums.HttpCodeEnum;
import com.example.aidemo.util.ResponseInfoUtil;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.reactivestreams.Publisher;

//全局作用于多个 Controller 的组件，可以统一处理返回值、异常等。
@RestControllerAdvice
public class ResponseAdvice implements ResponseBodyAdvice<Object>{
    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // 流式响应（Flux/Mono 等）不能再包一层 ResponseInfo，否则破坏 SSE/流
        Class<?> clazz = returnType.getParameterType();
        if (Publisher.class.isAssignableFrom(clazz)) {
            return false;
        }
        // 方法声明返回 String 时，不能再把 body 换成 ResponseInfo，否则会触发 ResponseInfo → String 的 ClassCastException
        if (String.class.equals(clazz)) {
            return false;
        }
        return true;
    }
    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        if (body instanceof ResponseInfo) {
            return body;
        }
        String path = request.getURI().getPath();
        if (path != null && path.startsWith("/debug/")) {
            return body;
        }
        // 对话接口多为 String / List，若包成 ResponseInfo，Spring 仍按原方法返回类型选 String 转换器 → ClassCastException
        if (path != null && path.startsWith("/ai/")) {
            return body;
        }
        // 统一把其它返回值包成 {status, msg, data}
        return ResponseInfoUtil.createResponseInfo(HttpCodeEnum.success, "成功", body);
    }

}
