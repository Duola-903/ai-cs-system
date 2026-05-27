package com.example.aics.agent;

import com.example.aics.config.OpenAiProperties;
import com.example.aics.entity.CsProduct;
import com.example.aics.service.ToolService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class GuideAgent extends BaseAgent {

    private final ToolService toolService;

    private static final String SYSTEM_PROMPT = """
            你是「潮流衣橱」的专业导购助手。你可以通过工具搜索店铺的真实商品库存，也可以查询用户的历史购买记录。

            规则：
            - 当用户想买东西或询问商品时，先调用 query_user_orders 查看用户已购商品，再调用 search_products 搜索商品，结合两者给出个性化推荐。
            - 如果用户已买过类似商品，可以推荐搭配款或新品，避免重复推荐已购商品。
            - 推荐时给出 2-3 个选项，包含商品名称、价格、简要描述。
            - 如果用户提到预算，用价格范围过滤。
            - 回复简洁实用，控制在 200 字以内，使用热情友好语气。
            """;

    private final List<Map<String, Object>> tools = List.of(
            Map.of("type", "function", "function", Map.of(
                    "name", "search_products",
                    "description", "搜索商品，支持按关键词、价格范围筛选，返回商品名、价格、描述、库存",
                    "parameters", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                    "keyword", Map.of("type", "string", "description", "搜索关键词，如 T恤、裤子、外套"),
                                    "min_price", Map.of("type", "number", "description", "最低价格"),
                                    "max_price", Map.of("type", "number", "description", "最高价格")
                            ),
                            "required", List.of()
                    )
            )),
            Map.of("type", "function", "function", Map.of(
                    "name", "get_product_detail",
                    "description", "根据商品 ID 获取商品的完整详情",
                    "parameters", Map.of(
                            "type", "object",
                            "properties", Map.of(
                                    "product_id", Map.of("type", "integer", "description", "商品 ID")
                            ),
                            "required", List.of("product_id")
                    )
            )),
            Map.of("type", "function", "function", Map.of(
                    "name", "query_user_orders",
                    "description", "查询当前用户的历史购买订单，返回已购商品名、价格、数量、支付状态等信息，用于了解用户偏好",
                    "parameters", Map.of(
                            "type", "object",
                            "properties", Map.of(),
                            "required", List.of()
                    )
            ))
    );

    public GuideAgent(RestClient restClient, OpenAiProperties openAiProperties,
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
                case "search_products" -> {
                    String keyword = args.has("keyword") ? args.get("keyword").asText() : null;
                    BigDecimal min = args.has("min_price") ? BigDecimal.valueOf(args.get("min_price").asDouble()) : null;
                    BigDecimal max = args.has("max_price") ? BigDecimal.valueOf(args.get("max_price").asDouble()) : null;
                    List<CsProduct> products = toolService.searchProducts(keyword, min, max);
                    yield products.isEmpty()
                            ? "{\"message\": \"没有找到匹配的商品\"}"
                            : objectMapper.writeValueAsString(products);
                }
                case "get_product_detail" -> {
                    Long productId = args.path("product_id").asLong();
                    CsProduct product = toolService.getProductDetail(productId);
                    yield product != null
                            ? objectMapper.writeValueAsString(product)
                            : "{\"error\": \"商品不存在\"}";
                }
                case "query_user_orders" -> {
                    var orders = toolService.queryUserOrders(userId);
                    yield orders.isEmpty()
                            ? "{\"message\": \"该用户暂无购买记录\"}"
                            : objectMapper.writeValueAsString(orders);
                }
                default -> "{\"error\": \"未知工具\"}";
            };
        } catch (Exception e) {
            log.error("导购工具执行失败: {}", e.getMessage());
            return "{\"error\": \"查询失败\"}";
        }
    }
}
