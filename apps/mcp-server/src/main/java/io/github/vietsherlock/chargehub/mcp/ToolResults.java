package io.github.vietsherlock.chargehub.mcp;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.util.LinkedHashMap;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

public final class ToolResults {

    public static final String VALIDATION = "validation";

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private ToolResults() {}

    public static CallToolResult success(Object body) {
        return CallToolResult.builder()
                .addTextContent(JSON_MAPPER.writeValueAsString(body))
                .isError(false)
                .build();
    }

    /**
     * @param category error category
     * @param retryable indicate AI should recall the tool
     * @param message message returned to LLM AI
     * @param customerMessage message returned to driver
     * @return CallToolResult
     */
    public static CallToolResult error(String category, boolean retryable, String message, String customerMessage) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("errorCategory", category);
        body.put("isRetryable", retryable);
        body.put("message", message);
        body.put("customerMessage", customerMessage);

        return CallToolResult.builder()
                .addTextContent(JSON_MAPPER.writeValueAsString(body))
                .isError(true)
                .build();
    }
}
