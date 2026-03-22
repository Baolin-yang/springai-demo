package com.example.aidemo.service;

import com.example.aidemo.tool.CustomerServiceTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 对话业务：RAG、同步/流式调用模型；多会话状态由 {@link ChatHistoryService}（MySQL + Redis）维护。
 */
@Service
public class ChatService {

    public static final String DEFAULT_SESSION_ID = "default";

    private static final String BASE_SYSTEM_PROMPT =
            "你是京东商城的智能客服小京。" +
                    "你只回答和京东购物相关的问题，包括：商品查询、订单状态、退换货、物流、优惠活动。" +
                    "当用户询问具体订单号或具体商品名称时，你必须先调用提供的工具查询真实数据，禁止编造订单与价格。" +
                    "如果用户问和京东无关的问题，礼貌地引导回购物话题。" +
                    "回答要简洁、专业、友好。";

    private static final String RAG_INSTRUCTION_PREFIX =
            "请优先参考以下检索资料回答用户问题；" +
                    "如果资料中没有相关信息，请明确说明并引导人工客服。\n\n参考资料：\n";

    private final ChatClient chatClient;
    private final RagService ragService;
    private final ChatHistoryService chatHistoryService;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       RagService ragService,
                       ChatHistoryService chatHistoryService,
                       CustomerServiceTool customerServiceTool) {
        // 默认注册订单/商品工具，同步与流式对话均可触发（取决于模型是否支持 tool calling）
        this.chatClient = chatClientBuilder
                .defaultTools(customerServiceTool)
                .build();
        this.ragService = ragService;
        this.chatHistoryService = chatHistoryService;
    }

    public String normalizeSessionId(String sessionId) {
        return (sessionId == null || sessionId.isBlank()) ? DEFAULT_SESSION_ID : sessionId;
    }

    /** GET /ai/chat：默认会话，不做 RAG */
    public String chatSimple(String message) {
        return doChat(DEFAULT_SESSION_ID, message, null, null);
    }

    /** POST /ai/chat：指定会话 + RAG */
    public String chatWithRag(String sessionId, String message) {
        String sid = normalizeSessionId(sessionId);
        String ragContext = RAG_INSTRUCTION_PREFIX + buildRetrievedContext(message);
        return doChat(sid, message, ragContext, null);
    }

    /** 若前端传入 userId，可写入 chat_session.user_id */
    public String chatWithRag(String sessionId, String message, String userId) {
        String sid = normalizeSessionId(sessionId);
        String ragContext = RAG_INSTRUCTION_PREFIX + buildRetrievedContext(message);
        return doChat(sid, message, ragContext, userId);
    }

    public List<String> getHistoryLines(String sessionId) {
        String sid = normalizeSessionId(sessionId);
        return chatHistoryService.getHistoryLines(sid);
    }

    public void clearSession(String sessionId) {
        String sid = normalizeSessionId(sessionId);
        chatHistoryService.clearConversation(sid);
    }

    public Flux<String> streamChatWithRag(String sessionId, String message) {
        return streamChatWithRag(sessionId, message, null);
    }

    public Flux<String> streamChatWithRag(String sessionId, String message, String userId) {
        String sid = normalizeSessionId(sessionId);
        List<Message> past = chatHistoryService.loadPastMessages(sid);

        String ragContext = RAG_INSTRUCTION_PREFIX + buildRetrievedContext(message);
        String augmentedUser = ragContext + "\n\n用户问题：" + message;

        List<Message> forPrompt = buildPromptMessages(past, augmentedUser);
        Prompt prompt = new Prompt(forPrompt);

        StringBuilder assistant = new StringBuilder();
        return chatClient.prompt(prompt)
                .stream()
                .content()
                .doOnNext(assistant::append)
                .doOnComplete(() ->
                        chatHistoryService.recordExchange(sid, message, assistant.toString(), userId));
    }

    private String buildRetrievedContext(String message) {
        List<Document> docs = ragService.search(message);
        return docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));
    }

    private String doChat(String sessionId, String rawUserMessage, String ragContext, String userId) {
        List<Message> past = chatHistoryService.loadPastMessages(sessionId);
        String augmentedUser = (ragContext == null || ragContext.isBlank())
                ? rawUserMessage
                : ragContext + "\n\n用户问题：" + rawUserMessage;

        List<Message> forPrompt = buildPromptMessages(past, augmentedUser);
        Prompt prompt = new Prompt(forPrompt);
        String response = chatClient.prompt(prompt).call().content();

        chatHistoryService.recordExchange(sessionId, rawUserMessage, response, userId);
        return response;
    }

    private List<Message> buildPromptMessages(List<Message> past, String augmentedUserContent) {
        List<Message> list = new ArrayList<>();
        list.add(new SystemMessage(BASE_SYSTEM_PROMPT));
        list.addAll(past);
        list.add(new UserMessage(augmentedUserContent));
        return list;
    }
}
