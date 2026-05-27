package com.example.aics.controller;

import com.example.aics.common.Result;
import com.example.aics.dto.OrderCreateRequest;
import com.example.aics.entity.CsOrder;
import com.example.aics.service.ToolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final ToolService toolService;

    @PostMapping("/create")
    public Result<CsOrder> createOrder(@RequestBody @Valid OrderCreateRequest request) {
        try {
            CsOrder order = toolService.createOrder(
                    request.getUserId(), request.getUserName(),
                    request.getMerchantId(),
                    request.getProductId(), request.getQuantity());
            log.info("用户 {} 下单成功: {}", request.getUserId(), order.getOrderNo());
            return Result.ok(order);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("下单失败: {}", e.getMessage(), e);
            return Result.fail("下单失败，请稍后再试");
        }
    }

    @GetMapping("/user")
    public Result<List<CsOrder>> userOrders(@RequestParam Long userId) {
        return Result.ok(toolService.queryUserOrders(userId));
    }

    @GetMapping("/merchant")
    public Result<List<CsOrder>> merchantOrders(@RequestParam Long merchantId) {
        return Result.ok(toolService.listMerchantOrders(merchantId));
    }
}
