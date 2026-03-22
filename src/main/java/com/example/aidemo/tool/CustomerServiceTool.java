package com.example.aidemo.tool;

import com.example.aidemo.domain.DemoOrder;
import com.example.aidemo.domain.DemoProduct;
import com.example.aidemo.mapper.DemoOrderMapper;
import com.example.aidemo.mapper.DemoProductMapper;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 京东客服演示：订单 / 商品查询工具，供大模型 Function Calling 调用。
 * 需在 {@link org.springframework.ai.chat.client.ChatClient.Builder#defaultTools(Object...)} 中注册。
 */
@Component
public class CustomerServiceTool {

    private final DemoOrderMapper demoOrderMapper;
    private final DemoProductMapper demoProductMapper;

    public CustomerServiceTool(DemoOrderMapper demoOrderMapper, DemoProductMapper demoProductMapper) {
        this.demoOrderMapper = demoOrderMapper;
        this.demoProductMapper = demoProductMapper;
    }

    @Tool(description = "根据订单号查询订单状态，包括物流信息和备注（如预计送达时间）")
    public String queryOrder(@ToolParam(description = "订单号，例如 JD001") String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return "订单号不能为空";
        }
        String id = orderId.trim();
        DemoOrder row = demoOrderMapper.selectByOrderNo(id);
        if (row == null) {
            return "未找到订单号为 " + id + " 的订单，请核实后重试";
        }
        String logistics = Objects.toString(row.getLogistics(), "—");
        String remark = Objects.toString(row.getRemark(), "—");
        return String.format("订单%s：状态[%s]，物流[%s]，说明[%s]",
                id, row.getStatus(), logistics, remark);
    }

    @Tool(description = "根据商品名称精确查询商品价格、库存与活动信息")
    public String queryProduct(@ToolParam(description = "商品名称，需与库中一致，例如 iPhone16") String productName) {
        if (productName == null || productName.isBlank()) {
            return "商品名称不能为空";
        }
        String name = productName.trim();
        DemoProduct row = demoProductMapper.selectByProductName(name);
        if (row == null) {
            return "未找到商品「" + name + "」，请核对名称或联系人工客服";
        }
        return String.format("商品「%s」：价格%s元，库存[%s]，活动：%s",
                name,
                row.getPriceYuan() != null ? row.getPriceYuan().toPlainString() : "—",
                row.getStockStatus(),
                Objects.toString(row.getPromotion(), "无"));
    }
}
