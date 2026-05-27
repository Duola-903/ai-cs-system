package com.example.aics.agent;

import com.example.aics.config.OpenAiProperties;
import com.example.aics.entity.CsOrder;
import com.example.aics.service.ToolService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class LogisticsAgent extends BaseAgent {

    private final ToolService toolService;

    private static final String SYSTEM_PROMPT = """
            你是「潮流衣橱」的专业物流客服助手。你可以通过工具查询用户的真实订单和物流信息。

            规则：
            - 当用户询问订单或物流时，先调用工具查询真实数据，再基于数据回答。
            - 订单状态含义：PENDING=待发货, SHIPPED=已发货, DELIVERED=已签收, REFUNDING=退款中。
            - 如果查询不到数据，礼貌地告知用户并建议核实订单号。
            - 回复简洁专业，控制在 200 字以内，使用友好语气。
            """;

    private final List<Map<String, Object>> tools = List.of(
            Map.of("type", "function", "function", Map.of(
                    "name", "query_user_orders",
                    "description", "查询当前用户的所有订单列表，包括订单号、商品名、价格、状态、物流信息",
                    "parameters", Map.of(
                            "type", "object",
                            "properties", Map.of(),
                            "required", List.of()
                    )
            )),
            Map.of("type", "function", "function", Map.of(
                    "name", "query_order_logistics",
                    "description", "根据订单编号查询具体的物流信息，包括快递公司、运单号、订单状态",
                    "parameters", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                    "order_no", Map.of("type", "string", "description", "订单编号，如 ORD20260520001")
                            ),
                            "required", List.of("order_no")
                    )
            ))
    );

    public LogisticsAgent(RestClient restClient, OpenAiProperties openAiProperties,
                          ObjectMapper objectMapper, ToolService toolService) {
        super(restClient, openAiProperties, objectMapper);
        this.toolService = toolService;
    }

    @Override
    public String handle(String userMessage, Long userId) {
        return callLlmWithTools(SYSTEM_PROMPT, userMessage, tools,
                (fnName, args) -> executeFunction(fnName, args, userId));
    }

    private String executeFunction(String fnName, String arguments, Long userId) {
        try {
            JsonNode args = objectMapper.readTree(arguments);
            return switch (fnName) {
                case "query_user_orders" -> {
                    List<CsOrder> orders = toolService.queryUserOrders(userId);
                    yield orders.isEmpty()
                            ? "{\"message\": \"该用户暂无订单\"}"
                            : objectMapper.writeValueAsString(orders);
                }
                case "query_order_logistics" -> {
                    String orderNo = args.path("order_no").asText();
                    CsOrder order = toolService.queryOrderLogistics(orderNo);
                    yield order != null
                            ? objectMapper.writeValueAsString(order)
                            : "{\"error\": \"未找到订单 " + orderNo + "\"}";
                }
                default -> "{\"error\": \"未知工具\"}";
            };
        } catch (Exception e) {
            log.error("物流工具执行失败: {}", e.getMessage());
            return "{\"error\": \"查询失败\"}";
        }
    }
}
