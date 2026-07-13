package com.example.aidemo.tool;

import com.example.aidemo.configuration.ShopBusinessProperties;
import com.example.aidemo.service.RagService;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 供 MCP 与（可选）工具链路复用：知识库检索、官方说明。
 * 订单/商品见 {@link CustomerServiceTool}。
 */
@Component
public class AiDemoExtensionTools {

    private static final int SNIPPET_CHARS = 800;

    private final RagService ragService;
    private final ShopBusinessProperties shopBusinessProperties;

    public AiDemoExtensionTools(RagService ragService, ShopBusinessProperties shopBusinessProperties) {
        this.ragService = ragService;
        this.shopBusinessProperties = shopBusinessProperties;
    }

    @Tool(description = "从向量知识库检索与问题相关的文档片段，用于回答政策、说明类问题。返回带 id 与 metadata 的摘要文本。")
    public String searchKnowledgeBase(@ToolParam(description = "用户问题或检索关键词") String query) {
        List<Document> docs = ragService.search(query);
        if (docs.isEmpty()) {
            return "（知识库未命中相关片段：可能尚未上传文档，或问题与库中内容无关。）";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < docs.size(); i++) {
            Document d = docs.get(i);
            sb.append("## 片段 ").append(i + 1).append("\n");
            sb.append("id=").append(d.getId()).append(", metadata=").append(d.getMetadata()).append("\n");
            String t = d.getText();
            if (t != null) {
                sb.append(t.length() > SNIPPET_CHARS ? t.substring(0, SNIPPET_CHARS) + "..." : t).append("\n\n");
            }
        }
        return sb.toString().strip();
    }

    @Tool(description = "获取本演示店铺的官方说明：数据范围、服务边界、订单商品以工具查询为准等固定信息。")
    public String getShopOfficialBrief() {
        return shopBusinessProperties.toBriefMarkdown();
    }
}
