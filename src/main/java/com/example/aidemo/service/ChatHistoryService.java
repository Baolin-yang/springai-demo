package com.example.aidemo.service;

import com.example.aidemo.entity.ChatMessage;
import com.example.aidemo.entity.ChatSession;
import com.example.aidemo.mapper.ChatMessageMapper;
import com.example.aidemo.mapper.ChatSessionMapper;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 多会话隔离：以 sessionId 为维度；
 * <ul>
 *   <li><b>MySQL</b>：权威存储（chat_session / chat_message）</li>
 *   <li><b>Redis</b>：同一会话消息列表缓存，命中则少查库；未命中则从 DB 加载并回填</li>
 * </ul>
 * 说明：发给模型的「带 RAG 拼装的用户内容」不落库，仅将用户<b>原始</b>提问与助手完整回复写入 DB/Redis，便于审计与回放。
 */
@Service
public class ChatHistoryService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final SessionService sessionService;

    public ChatHistoryService(ChatSessionMapper chatSessionMapper,
                              ChatMessageMapper chatMessageMapper,
                              SessionService sessionService) {
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.sessionService = sessionService;
    }

    /**
     * 加载「历史轮次」Spring AI Message（不含 system；不含本轮新消息）。
     */
    public List<Message> loadPastMessages(String sessionId) {
        List<ChatMessage> rows = loadRowsWithCache(sessionId);
        return rows.stream().map(this::toAiMessage).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * 供接口 /chat/history 展示：role:content
     */
    public List<String> getHistoryLines(String sessionId) {
        return loadRowsWithCache(sessionId).stream()
                .map(m -> m.getRole() + ":" + m.getContent())
                .toList();
    }

    /**
     * 持久化一轮对话：用户原文 + 助手回复；并同步 Redis。
     */
    @Transactional(rollbackFor = Exception.class)
    public void recordExchange(String sessionId, String rawUserMessage, String assistantReply, String userId) {
        Date now = new Date();
        ensureSessionRow(sessionId, userId, now);

        ChatMessage userRow = new ChatMessage();
        userRow.setSessionId(sessionId);
        userRow.setRole("user");
        userRow.setContent(rawUserMessage);
        chatMessageMapper.insertSelective(userRow);

        ChatMessage assistantRow = new ChatMessage();
        assistantRow.setSessionId(sessionId);
        assistantRow.setRole("assistant");
        assistantRow.setContent(assistantReply);
        chatMessageMapper.insertSelective(assistantRow);

        chatSessionMapper.updateLastActiveBySessionId(sessionId, now);

        sessionService.saveMessage(sessionId, userRow);
        sessionService.saveMessage(sessionId, assistantRow);
    }

    /**
     * 清空会话：删 DB 消息 + 清 Redis；保留 chat_session 一行（可继续复用 sessionId）。
     */
    @Transactional(rollbackFor = Exception.class)
    public void clearConversation(String sessionId) {
        chatMessageMapper.deleteBySessionId(sessionId);
        sessionService.clearSession(sessionId);
        chatSessionMapper.updateLastActiveBySessionId(sessionId, new Date());
    }

    private List<ChatMessage> loadRowsWithCache(String sessionId) {
        if (sessionService.hasCache(sessionId)) {
            return sessionService.getHistory(sessionId);
        }
        List<ChatMessage> fromDb = chatMessageMapper.selectBySessionIdOrderByIdAsc(sessionId);
        if (fromDb == null) {
            fromDb = Collections.emptyList();
        }
        if (!fromDb.isEmpty()) {
            sessionService.replaceHistory(sessionId, fromDb);
        }
        return new ArrayList<>(fromDb);
    }

    private void ensureSessionRow(String sessionId, String userId, Date now) {
        ChatSession existing = chatSessionMapper.selectBySessionId(sessionId);
        if (existing == null) {
            ChatSession s = new ChatSession();
            s.setSessionId(sessionId);
            s.setUserId(userId);
            s.setCreateTime(now);
            s.setLastActiveTime(now);
            chatSessionMapper.insertSelective(s);
        }
        // 已有会话的 last_active 在 recordExchange 末尾统一更新
    }

    private Message toAiMessage(ChatMessage row) {
        String role = row.getRole() == null ? "" : row.getRole().toLowerCase();
        return switch (role) {
            case "assistant" -> new AssistantMessage(row.getContent());
            case "system" -> new SystemMessage(row.getContent());
            default -> new UserMessage(row.getContent());
        };
    }
}
