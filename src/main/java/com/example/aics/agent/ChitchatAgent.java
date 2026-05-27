package com.example.aics.agent;

import com.example.aics.config.OpenAiProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ChitchatAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT = """
            你是「潮流衣橱」的友好客服助手。当用户进行闲聊或打招呼时，请热情回应。

            规则：
            - 保持友好、轻松的语气。
            - 适当引导用户回到购物或售后话题。
            - 回复简短，控制在 100 字以内。
            - 如果用户有任何购物相关的潜在需求，主动询问是否需要帮助。
            """;

    public ChitchatAgent(RestClient restClient, OpenAiProperties openAiProperties, ObjectMapper objectMapper) {
        super(restClient, openAiProperties, objectMapper);
    }

    @Override
    public String handle(String userMessage, Long userId) {
        return callLlm(SYSTEM_PROMPT, userMessage);
    }
}
