package com.example.aics.agent;

import com.example.aics.config.OpenAiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.*;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseAgent {

    protected final RestClient restClient;
    protected final OpenAiProperties openAiProperties;
    protected final ObjectMapper objectMapper;

    protected String callLlm(String systemPrompt, String userMessage) {
        Map<String, Object> requestBody = Map.of(
                "model", openAiProperties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)
                ),
                "temperature", 0.7,
                "max_tokens", 1024
        );

        try {
            String url = openAiProperties.getBaseUrl() + "/chat/completions";
            String responseJson = restClient.post()
                    .uri(url)
                    .header("Authorization", "Bearer " + openAiProperties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(responseJson);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            log.error("调用大模型失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务暂时不可用，请稍后再试", e);
        }
    }

    @SuppressWarnings("unchecked")
    protected String callLlmWithTools(String systemPrompt, String userMessage,
                                       List<Map<String, Object>> tools, ToolExecutor toolExecutor) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userMessage));

        try {
            String url = openAiProperties.getBaseUrl() + "/chat/completions";

            for (int i = 0; i < 5; i++) {
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", openAiProperties.getModel());
                requestBody.put("messages", messages);
                requestBody.put("tools", tools);
                requestBody.put("temperature", 0.7);
                requestBody.put("max_tokens", 1024);

                String responseJson = restClient.post()
                        .uri(url)
                        .header("Authorization", "Bearer " + openAiProperties.getApiKey())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(String.class);

                JsonNode root = objectMapper.readTree(responseJson);
                JsonNode messageNode = root.path("choices").get(0).path("message");
                JsonNode toolCalls = messageNode.path("tool_calls");

                if (toolCalls.isMissingNode() || !toolCalls.isArray() || toolCalls.isEmpty()) {
                    return messageNode.path("content").asText("");
                }

                // 把带 tool_calls 的 assistant 消息原样加回对话
                Map<String, Object> assistantMsg = objectMapper.convertValue(messageNode, Map.class);
                messages.add(assistantMsg);

                // 逐个执行工具调用
                for (JsonNode tc : toolCalls) {
                    String callId = tc.path("id").asText();
                    String fnName = tc.path("function").path("name").asText();
                    JsonNode argsNode = tc.path("function").path("arguments");
                    String args = argsNode.isTextual() ? argsNode.asText() : argsNode.toString();

                    log.info("Function Call: {} args={}", fnName, args);
                    String result = toolExecutor.execute(fnName, args);
                    log.info("Function Result: {}", result);

                    Map<String, Object> toolMsg = new HashMap<>();
                    toolMsg.put("role", "tool");
                    toolMsg.put("tool_call_id", callId);
                    toolMsg.put("content", result);
                    messages.add(toolMsg);
                }
            }

            log.warn("工具调用超过最大轮次");
            return "抱歉，处理您的请求时遇到了问题，请稍后再试。";
        } catch (Exception e) {
            log.error("调用大模型(带工具)失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务暂时不可用，请稍后再试", e);
        }
    }

    public abstract String handle(String userMessage, Long userId);
}
