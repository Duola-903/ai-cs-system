package com.example.aics.controller;

import com.example.aics.common.Result;
import com.example.aics.dto.ChatSendRequest;
import com.example.aics.dto.OrderCreateRequest;
import com.example.aics.entity.CsMessage;
import com.example.aics.entity.CsOrder;
import com.example.aics.entity.CsSession;
import com.example.aics.service.AiAgentEngine;
import com.example.aics.service.ToolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user/chat")
@RequiredArgsConstructor
public class UserController {

    private final AiAgentEngine aiAgentEngine;
    private final ToolService toolService;

    /**
     * 创建新会话。
     */
    @PostMapping("/session/create")
    public Result<CsSession> createSession(@RequestParam Long userId,
                                           @RequestParam(required = false) String userName,
                                           @RequestParam Long merchantId) {
        try {
            CsSession session = aiAgentEngine.createSession(userId, userName, merchantId);
            return Result.ok(session);
        } catch (Exception e) {
            log.error("创建会话异常: {}", e.getMessage(), e);
            return Result.fail("创建会话失败");
        }
    }

    @PostMapping("/session/get-or-create")
    public Result<CsSession> getOrCreateSession(@RequestParam Long userId,
                                                @RequestParam(required = false) String userName,
                                                @RequestParam Long merchantId) {
        try {
            CsSession session = aiAgentEngine.getOrCreateSession(userId, userName, merchantId);
            return Result.ok(session);
        } catch (Exception e) {
            log.error("获取会话异常: {}", e.getMessage(), e);
            return Result.fail("获取会话失败");
        }
    }

    /**
     * 用户发送消息。
     */
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody @Valid ChatSendRequest request) {
        log.info("用户发送消息: sessionId={}, content={}", request.getSessionId(), request.getContent());
        try {
            String reply = aiAgentEngine.processUserMessage(request.getSessionId(), request.getContent());
            return Result.ok(reply);
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("处理用户消息异常: {}", e.getMessage(), e);
            return Result.fail("系统繁忙，请稍后再试");
        }
    }

    /**
     * 获取当前会话的历史聊天记录。
     */
    @GetMapping("/history")
    public Result<List<CsMessage>> getChatHistory(@RequestParam Long sessionId) {
        try {
            List<CsMessage> history = aiAgentEngine.getChatHistory(sessionId);
            return Result.ok(history);
        } catch (Exception e) {
            log.error("获取聊天历史异常: {}", e.getMessage(), e);
            return Result.fail("获取历史记录失败");
        }
    }

    /**
     * 用户创建订单。
     */
    @PostMapping("/order/create")
    public Result<CsOrder> createOrder(@RequestBody @Valid OrderCreateRequest request) {
        try {
            CsOrder order = toolService.createOrder(
                    request.getUserId(),
                    request.getUserName(),
                    request.getMerchantId(),
                    request.getProductId(),
                    request.getQuantity()
            );
            return Result.ok(order);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("创建订单异常: {}", e.getMessage(), e);
            return Result.fail("创建订单失败");
        }
    }

    /**
     * 用户选择支付方式。
     * payMethod: WECHAT / ALIPAY / NONE（暂不支付）
     */
    @PostMapping("/order/select-pay")
    public Result<Void> selectPayMethod(@RequestParam Long orderId, @RequestParam String payMethod) {
        try {
            toolService.selectPayMethod(orderId, payMethod);
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("选择支付方式异常: {}", e.getMessage(), e);
            return Result.fail("操作失败");
        }
    }

    /**
     * 用户确认支付（模拟支付成功）。
     */
    @PostMapping("/order/confirm-pay")
    public Result<Void> confirmPay(@RequestParam Long orderId) {
        try {
            toolService.confirmPay(orderId);
            return Result.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("支付异常: {}", e.getMessage(), e);
            return Result.fail("支付失败");
        }
    }

    /**
     * 获取用户自己的订单列表。
     */
    @GetMapping("/order/list")
    public Result<List<CsOrder>> getUserOrders(@RequestParam Long userId) {
        try {
            List<CsOrder> orders = toolService.queryUserOrders(userId);
            return Result.ok(orders);
        } catch (Exception e) {
            log.error("获取订单列表异常: {}", e.getMessage(), e);
            return Result.fail("获取订单列表失败");
        }
    }
}
