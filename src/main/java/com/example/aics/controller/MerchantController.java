package com.example.aics.controller;

import com.example.aics.common.Result;
import com.example.aics.dto.MerchantReplyRequest;
import com.example.aics.dto.OrderGroupResponse;
import com.example.aics.dto.TakeoverRequest;
import com.example.aics.entity.CsOrder;
import com.example.aics.entity.CsSession;
import com.example.aics.service.AiAgentEngine;
import com.example.aics.service.ToolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商家端接口：查看会话列表、接管会话、人工回复。
 */
@Slf4j
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final AiAgentEngine aiAgentEngine;
    private final ToolService toolService;

    /**
     * 获取商家的所有活跃客服会话列表。
     */
    @GetMapping("/session/list")
    public Result<List<CsSession>> getSessionList(@RequestParam Long merchantId) {
        try {
            List<CsSession> sessions = aiAgentEngine.getMerchantSessions(merchantId);
            return Result.ok(sessions);
        } catch (Exception e) {
            log.error("获取会话列表异常: {}", e.getMessage(), e);
            return Result.fail("获取会话列表失败");
        }
    }

    /**
     * 获取商家的所有订单列表。
     */
    @GetMapping("/order/list")
    public Result<List<CsOrder>> getOrderList(@RequestParam Long merchantId) {
        try {
            List<CsOrder> orders = toolService.listMerchantOrders(merchantId);
            return Result.ok(orders);
        } catch (Exception e) {
            log.error("获取订单列表异常: {}", e.getMessage(), e);
            return Result.fail("获取订单列表失败");
        }
    }

    /**
     * 获取商家的所有订单列表（按用户分组）。
     */
    @GetMapping("/order/list/by-user")
    public Result<List<OrderGroupResponse>> getOrderListGroupByUser(@RequestParam Long merchantId) {
        try {
            List<CsOrder> orders = toolService.listMerchantOrders(merchantId);
            Map<Long, List<CsOrder>> grouped = orders.stream()
                    .collect(Collectors.groupingBy(CsOrder::getUserId));

            List<OrderGroupResponse> result = new ArrayList<>();
            for (Map.Entry<Long, List<CsOrder>> entry : grouped.entrySet()) {
                List<CsOrder> userOrders = entry.getValue();
                String userName = userOrders.isEmpty() ? null : userOrders.get(0).getUserName();

                List<OrderGroupResponse.CsOrderDto> orderDtos = userOrders.stream()
                        .map(o -> new OrderGroupResponse.CsOrderDto(
                                o.getId(),
                                o.getOrderNo(),
                                o.getProductId(),
                                o.getProductName(),
                                o.getPrice(),
                                o.getQuantity(),
                                o.getPaid(),
                                o.getPayMethod(),
                                o.getStatus(),
                                o.getCreateTime()
                        ))
                        .collect(Collectors.toList());
                result.add(new OrderGroupResponse(entry.getKey(), userName, orderDtos));
            }
            return Result.ok(result);
        } catch (Exception e) {
            log.error("获取订单列表异常: {}", e.getMessage(), e);
            return Result.fail("获取订单列表失败");
        }
    }

    /**
     * 商家手动接管会话，将状态切换为"人工接管中"。
     * 接管后，该用户的所有消息将不再触发 AI 逻辑。
     */
    @PostMapping("/session/takeover")
    public Result<Void> takeoverSession(@RequestBody @Valid TakeoverRequest request) {
        log.info("商家请求接管会话: sessionId={}", request.getSessionId());
        try {
            aiAgentEngine.takeover(request.getSessionId());
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("接管会话异常: {}", e.getMessage(), e);
            return Result.fail("接管操作失败");
        }
    }

    /**
     * 释放会话，从人工接管切回 AI 自动回复模式。
     */
    @PostMapping("/session/release")
    public Result<Void> releaseSession(@RequestBody @Valid TakeoverRequest request) {
        log.info("商家释放会话: sessionId={}", request.getSessionId());
        try {
            aiAgentEngine.release(request.getSessionId());
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("释放会话异常: {}", e.getMessage(), e);
            return Result.fail("释放操作失败");
        }
    }

    /**
     * 商家发送人工回复。
     * 前提：会话必须处于"人工接管中"状态。
     */
    @PostMapping("/chat/reply")
    public Result<Void> reply(@RequestBody @Valid MerchantReplyRequest request) {
        log.info("商家回复消息: sessionId={}, content={}", request.getSessionId(), request.getContent());
        try {
            aiAgentEngine.merchantReply(request.getSessionId(), request.getContent());
            return Result.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("商家回复异常: {}", e.getMessage(), e);
            return Result.fail("回复操作失败");
        }
    }
}
