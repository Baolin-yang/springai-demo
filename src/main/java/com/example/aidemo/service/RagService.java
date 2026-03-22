package com.example.aidemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    @Autowired
    private VectorStore vectorStore;

    @Value("${app.rag.debug-vector-log:false}")
    private boolean debugVectorLog;

    /**
     * 根据用户问题做相似度检索（默认 topK=3）
     */
    public List<Document> search(String query) {
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );
        if (debugVectorLog) {
            log.info("[RAG] query=\"{}\" -> hit {} chunk(s)", query, docs.size());
            for (int i = 0; i < docs.size(); i++) {
                Document d = docs.get(i);
                String text = d.getText();
                String preview = text == null ? "" : (text.length() > 200 ? text.substring(0, 200) + "..." : text);
                log.info("[RAG]   #{} id={} metadata={} preview={}", i + 1, d.getId(), d.getMetadata(), preview);
            }
        }
        return docs;
    }

    /**
     * 调试用：用较大 topK + 任意 probe 查询，观察内存向量库里「可能被检索到」的片段（非全量枚举 API，仅采样）。
     */
    public List<Document> searchProbe(String query, int topK) {
        int k = Math.min(Math.max(topK, 1), 200);
        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query == null || query.isBlank() ? "文档 知识 政策" : query)
                        .topK(k)
                        .build()
        );
        if (debugVectorLog) {
            log.info("[RAG-PROBE] query=\"{}\" topK={} -> {} chunk(s)", query, k, docs.size());
        }
        return docs;
    }
}
