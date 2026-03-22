package com.example.aidemo.controller;

import com.example.aidemo.service.RagService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 开发辅助：观察内存 SimpleVectorStore 里「与某查询最相似」的片段（采样，非官方全量列表 API）。
 */
@RestController
@RequestMapping("/debug/vector")
public class VectorDebugController {

    private final RagService ragService;

    public VectorDebugController(RagService ragService) {
        this.ragService = ragService;
    }

    /**
     * 示例：GET /debug/vector/probe?query=退货&topK=20
     */
    @GetMapping("/probe")
    public List<Map<String, Object>> probe(
            @RequestParam(value = "query", defaultValue = "知识 文档 政策 商品 订单") String query,
            @RequestParam(value = "topK", defaultValue = "30") int topK) {
        return ragService.searchProbe(query, topK).stream()
                .map(this::toBriefMap)
                .collect(Collectors.toList());
    }

    private Map<String, Object> toBriefMap(Document d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", d.getId());
        m.put("metadata", d.getMetadata());
        String text = d.getText();
        if (text != null && text.length() > 500) {
            m.put("text", text.substring(0, 500) + "...(truncated)");
        } else {
            m.put("text", text);
        }
        return m;
    }
}
