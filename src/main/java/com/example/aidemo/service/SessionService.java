package com.example.aidemo.service;

import com.alibaba.fastjson.JSON;
import com.example.aidemo.entity.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Redis：会话内消息列表缓存（与 DB 对齐），并设置空闲过期时间。
 */
@Service
public class SessionService {

    private static final String KEY_PREFIX = "chat:session:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${chat.history.redis-ttl-minutes:30}")
    private long redisTtlMinutes;

    //封装成方法是因为怕到处乱写，硬写，这是得到key的
    private String key(String sessionId) {
        return KEY_PREFIX + sessionId;
    }

    public void touchExpire(String sessionId) {
        redisTemplate.expire(key(sessionId), redisTtlMinutes, TimeUnit.MINUTES);
    }

    /** 追加一条消息（JSON）到 List 尾部 */
    public void saveMessage(String sessionId, ChatMessage message) {
        redisTemplate.opsForList().rightPush(key(sessionId), JSON.toJSONString(message));
        touchExpire(sessionId);
    }

    /** 用 DB 全量结果覆盖 Redis 列表（缓存预热） */
    public void replaceHistory(String sessionId, List<ChatMessage> messages) {
        String k = key(sessionId);
        redisTemplate.delete(k);
        if (messages == null || messages.isEmpty()) {
            return;
        }
        for (ChatMessage m : messages) {
            redisTemplate.opsForList().rightPush(k, JSON.toJSONString(m));
        }
        touchExpire(sessionId);
    }

    public List<ChatMessage> getHistory(String sessionId) {
        List<String> raw = redisTemplate.opsForList().range(key(sessionId), 0, -1);
        if (raw == null || raw.isEmpty()) {
            return new ArrayList<>();
        }
        return raw.stream()
                .map(s -> JSON.parseObject(s, ChatMessage.class))
                .collect(Collectors.toList());
    }

    public void clearSession(String sessionId) {
        redisTemplate.delete(key(sessionId));
    }

    /** Redis 中是否已有缓存 */
    public boolean hasCache(String sessionId) {
        Long size = redisTemplate.opsForList().size(key(sessionId));
        return size != null && size > 0;
    }
}
