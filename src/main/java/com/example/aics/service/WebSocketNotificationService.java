package com.example.aics.service;

import com.example.aics.entity.CsOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void notifyNewOrder(Long merchantId, CsOrder order) {
        String destination = "/topic/merchant/" + merchantId + "/orders";
        messagingTemplate.convertAndSend(destination, order);
        log.info("已向商家 {} 推送新订单通知: {}", merchantId, order.getOrderNo());
    }
}