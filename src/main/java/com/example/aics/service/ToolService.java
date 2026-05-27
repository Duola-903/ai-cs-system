package com.example.aics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aics.entity.CsOrder;
import com.example.aics.entity.CsProduct;
import com.example.aics.mapper.CsOrderMapper;
import com.example.aics.mapper.CsProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ToolService {

    private final CsOrderMapper orderMapper;
    private final CsProductMapper productMapper;
    private final WebSocketNotificationService notificationService;

    public List<CsOrder> queryUserOrders(Long userId) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<CsOrder>()
                        .eq(CsOrder::getUserId, userId)
                        .orderByDesc(CsOrder::getCreateTime)
        );
    }

    public CsOrder queryOrderLogistics(String orderNo) {
        return orderMapper.selectOne(
                new LambdaQueryWrapper<CsOrder>()
                        .eq(CsOrder::getOrderNo, orderNo)
        );
    }

    public List<CsProduct> searchProducts(String keyword, BigDecimal minPrice, BigDecimal maxPrice) {
        LambdaQueryWrapper<CsProduct> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(CsProduct::getName, keyword)
                    .or().like(CsProduct::getCategory, keyword)
                    .or().like(CsProduct::getDescription, keyword));
        }
        if (minPrice != null) qw.ge(CsProduct::getPrice, minPrice);
        if (maxPrice != null) qw.le(CsProduct::getPrice, maxPrice);
        return productMapper.selectList(qw);
    }

    public CsProduct getProductDetail(Long productId) {
        return productMapper.selectById(productId);
    }

    public List<CsProduct> listAllProducts() {
        return productMapper.selectList(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public CsOrder createOrder(Long userId, String userName, Long merchantId, Long productId, int quantity) {
        CsProduct product = productMapper.selectById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        if (product.getStock() < quantity) {
            throw new IllegalStateException("库存不足");
        }

        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));

        CsOrder order = new CsOrder();
        order.setUserId(userId);
        order.setUserName(userName);
        order.setMerchantId(merchantId);
        order.setOrderNo(orderNo);
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setPrice(product.getPrice());
        order.setQuantity(quantity);
        order.setStatus("PENDING");
        order.setPaid(0);
        orderMapper.insert(order);

        product.setStock(product.getStock() - quantity);
        productMapper.updateById(product);

        notificationService.notifyNewOrder(merchantId, order);

        return order;
    }

    public List<CsOrder> listMerchantOrders(Long merchantId) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<CsOrder>()
                        .eq(CsOrder::getMerchantId, merchantId)
                        .orderByDesc(CsOrder::getCreateTime)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOrderPaid(Long orderId, Integer paid) {
        CsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        order.setPaid(paid);
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(Long orderId, String status) {
        CsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        order.setStatus(status);
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void selectPayMethod(Long orderId, String payMethod) {
        CsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        order.setPayMethod(payMethod);
        orderMapper.updateById(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmPay(Long orderId) {
        CsOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getPayMethod() == null || order.getPayMethod().equals("NONE")) {
            throw new IllegalStateException("请选择支付方式");
        }
        order.setPaid(1);
        orderMapper.updateById(order);
    }

    public List<CsOrder> listMerchantOrdersGroupByUser(Long merchantId) {
        List<CsOrder> orders = orderMapper.selectList(
                new LambdaQueryWrapper<CsOrder>()
                        .eq(CsOrder::getMerchantId, merchantId)
                        .orderByDesc(CsOrder::getCreateTime)
        );
        return orders;
    }
}
