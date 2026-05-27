package com.example.aics.agent;

import com.example.aics.config.OpenAiProperties;
import com.example.aics.enums.IntentTag;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class RouterAgent extends BaseAgent {

    private static final String SYSTEM_PROMPT = """
            你是一个电商客服意图识别引擎。你的唯一任务是判断用户消息的意图类别。

            规则：
            1. 如果用户询问物流、快递、发货、配送、运单号、订单状态等相关问题，返回: [LOGISTICS]
            2. 如果用户询问商品推荐、商品对比、尺码选择、功能咨询等购物相关问题，返回: [GUIDE]
            3. 其他所有情况（打招呼、闲聊、无关话题等），返回: [CHITCHAT]

            你只需要返回方括号中的标签，不要返回任何其他内容。
            """;

    public RouterAgent(RestClient restClient, OpenAiProperties openAiProperties, ObjectMapper objectMapper) {
        super(restClient, openAiProperties, objectMapper);
    }

    @Override
    public String handle(String userMessage, Long userId) {
        return callLlm(SYSTEM_PROMPT, userMessage);
    }

    public IntentTag resolveIntent(String userMessage) {
        String raw = handle(userMessage, null).trim().toUpperCase();
        log.info("RouterAgent 原始输出: {}", raw);
        if (raw.contains("LOGISTICS")) return IntentTag.LOGISTICS;
        if (raw.contains("GUIDE")) return IntentTag.GUIDE;
        return IntentTag.CHITCHAT;
    }
}
