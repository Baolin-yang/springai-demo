package com.example.aidemo.service;

import org.springframework.stereotype.Service;

//不要加上注解了@Service，Spring会把它当成要创建并注入的Bean
// Spring 在创建 Bean 时要么用 无参构造，要么用 所有参数都能从容器里注入的构造方法。
// 这里 没有无参构造，String / Throwable 也不是 Spring 能自动注入的 Bean，所以会出现类似：
public class BusinessException extends RuntimeException{
    public BusinessException(String message) {
        super(message);
    }
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

}
