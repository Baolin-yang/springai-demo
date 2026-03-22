package com.example.aidemo.configuration;
import com.example.aidemo.dto.ResponseInfo;
import com.example.aidemo.service.BusinessException;
import com.example.aidemo.util.ResponseInfoUtil;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Iterator;
import java.util.Set;

@RestControllerAdvice
public class ExceptionHandlerAdvice {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseInfo<Object> handleMethodArgNotValid(MethodArgumentNotValidException ex) {
        StringBuilder sb = new StringBuilder();
        for (Iterator<FieldError> it = ex.getBindingResult().getFieldErrors().iterator(); it.hasNext(); ) {
            FieldError err = it.next();
            sb.append("参数").append(err.getField()).append(err.getDefaultMessage()).append(";");
        }
        return ResponseInfoUtil.failed(sb.toString());
    }

    @ExceptionHandler(BindException.class)
    public ResponseInfo<Object> handleBind(BindException ex) {
        StringBuilder sb = new StringBuilder();
        for (Iterator<FieldError> it = ex.getBindingResult().getFieldErrors().iterator(); it.hasNext(); ) {
            FieldError err = it.next();
            sb.append("参数").append(err.getField()).append(err.getDefaultMessage()).append(";");
        }
        return ResponseInfoUtil.failed(sb.toString());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseInfo<Object> handleConstraint(ConstraintViolationException ex) {
        StringBuilder sb = new StringBuilder();
        Set<ConstraintViolation<?>> fieldErrors = ex.getConstraintViolations();
        for (Iterator<ConstraintViolation<?>> it = fieldErrors.iterator(); it.hasNext(); ) {
            ConstraintViolation<?> err = it.next();
            sb.append("参数").append(err.getPropertyPath()).append(err.getMessage()).append(";");
        }
        return ResponseInfoUtil.failed(sb.toString());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseInfo<Object> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseInfoUtil.failed("参数" + ex.getParameterName() + "不能为空;");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseInfo<Object> handleBadJson(HttpMessageNotReadableException ex) {
        return ResponseInfoUtil.failed(ex.getMessage());
    }
    @ExceptionHandler(BusinessException.class)
    public ResponseInfo<Object> handleBusiness(BusinessException ex) {
        return ResponseInfoUtil.failed(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseInfo<Object> handleOther(Exception ex) {
        return ResponseInfoUtil.failed(ex.getMessage());
    }

}
