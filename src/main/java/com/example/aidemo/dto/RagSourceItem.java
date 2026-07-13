package com.example.aidemo.dto;

import org.springframework.ai.document.Document;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * RAG 引用溯源：前端或日志可展示「回答依据了哪些片段」。
 */
public class RagSourceItem {

    private String id;
    private String textPreview;
    private Map<String, Object> metadata = new LinkedHashMap<>();

    public static RagSourceItem fromDocument(Document d, int previewMaxChars) {
        RagSourceItem item = new RagSourceItem();
        item.setId(d.getId());
        String text = d.getText();
        if (text != null && text.length() > previewMaxChars) {
            item.setTextPreview(text.substring(0, previewMaxChars) + "...");
        } else {
            item.setTextPreview(text);
        }
        if (d.getMetadata() != null) {
            item.setMetadata(new LinkedHashMap<>(d.getMetadata()));
        }
        return item;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTextPreview() {
        return textPreview;
    }

    public void setTextPreview(String textPreview) {
        this.textPreview = textPreview;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
