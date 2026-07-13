package com.example.aidemo.controller;

import com.example.aidemo.dto.ChatRagAnswer;
import com.example.aidemo.dto.ChatRequest;
import com.example.aidemo.service.ChatService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * GET 请求：浏览器直接访问就能测
     * 示例：http://localhost:8080/ai/chat?msg=你好
     */
    @GetMapping("/chat")
    public String chat(@RequestParam("msg") String message) {
        return chatService.chatSimple(message);
    }

    /**
     * POST 请求：给前端或 Postman 调用（带 sessionId + RAG）
     */
    @PostMapping("/chat")
    public String chatPost(@RequestBody ChatRequest request) {
        return chatService.chatWithRag(request.getSessionId(), request.getMessage(), request.getUserId());
    }

    /**
     * 带 RAG 的对话，响应中包含 {@code ragSources}（命中片段 id、metadata、预览），便于溯源与展示。
     */
    @PostMapping("/chat/detail")
    public ChatRagAnswer chatPostWithSources(@RequestBody ChatRequest request) {
        return chatService.chatWithRagDetail(request.getSessionId(), request.getMessage(), request.getUserId());
    }

    @GetMapping("/chat/history")
    public List<String> getHistory(@RequestParam(value = "sessionId", required = false) String sessionId) {
        return chatService.getHistoryLines(sessionId);
    }

    @DeleteMapping("/chat/delete")
    public String clearHistory(@RequestParam(value = "sessionId", required = false) String sessionId) {
        chatService.clearSession(sessionId);
        return "对话历史已清空";
    }

    /**
     * 流式输出（SSE）。浏览器地址栏打开会看到每行以 data: 开头，这是协议格式，不是乱码前缀。
     * 示例：GET /ai/chat/stream?msg=你好 或 ?message=你好（二者任一即可）&sessionId=u001
     */
    @GetMapping(value = "/chat/stream", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> chatStream(
            @RequestParam(value = "msg", required = false) String msg,
            @RequestParam(value = "message", required = false) String message,
            @RequestParam(value = "sessionId", required = false) String sessionId,
            @RequestParam(value = "userId", required = false) String userId) {
        String text = StringUtils.hasText(msg) ? msg : (message != null ? message : "");
        if (!StringUtils.hasText(text)) {
            // 由框架按 SSE 格式写出，不要自带 "data:" 前缀
            return Flux.just("请使用查询参数 msg 或 message 传入内容");
        }
        return chatService.streamChatWithRag(sessionId, text, userId);
    }
}
