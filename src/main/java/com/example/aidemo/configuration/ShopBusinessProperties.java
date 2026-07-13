package com.example.aidemo.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 「金谷园式」官方说明层：固定边界、数据范围等，配置在 yml，随 System Prompt 下发，也可通过 MCP 工具单独读取。
 */
@ConfigurationProperties(prefix = "app.shop")
public class ShopBusinessProperties {

    /** 展示名称，如京东客服演示 */
    private String brand = "京东智能客服（演示）";

    /** 多行说明，会追加到 System Prompt；也可被 MCP get_shop_official_brief 返回 */
    private String officialNotice = "";

    /** 要点列表，会拼进 MCP 返回与可选 System 增强 */
    private List<String> highlights = new ArrayList<>();

    public boolean hasPromptAugmentation() {
        return (officialNotice != null && !officialNotice.isBlank()) || !highlights.isEmpty();
    }

    public String toBriefMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("## ").append(brand).append("\n\n");
        if (officialNotice != null && !officialNotice.isBlank()) {
            sb.append(officialNotice.strip()).append("\n\n");
        }
        if (!highlights.isEmpty()) {
            for (String h : highlights) {
                if (h != null && !h.isBlank()) {
                    sb.append("- ").append(h.strip()).append("\n");
                }
            }
        }
        return sb.toString().strip();
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getOfficialNotice() {
        return officialNotice;
    }

    public void setOfficialNotice(String officialNotice) {
        this.officialNotice = officialNotice;
    }

    public List<String> getHighlights() {
        return highlights;
    }

    public void setHighlights(List<String> highlights) {
        this.highlights = highlights != null ? highlights : new ArrayList<>();
    }
}
