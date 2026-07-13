package com.example.aidemo.configuration;

import com.example.aidemo.tool.AiDemoExtensionTools;
import com.example.aidemo.tool.CustomerServiceTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 将 {@link org.springframework.ai.tool.annotation.Tool} 方法注册为 MCP 可调用工具（与 ChatClient 并行暴露能力）。
 */
@Configuration
public class McpToolsConfiguration {

    @Bean
    public ToolCallbackProvider aiDemoMcpToolCallbacks(CustomerServiceTool customerServiceTool,
                                                       AiDemoExtensionTools extensionTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(customerServiceTool, extensionTools)
                .build();
    }
}
