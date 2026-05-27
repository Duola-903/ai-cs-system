package com.example.aics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderGroupResponse {

    private Long userId;
    private String userName;
    private List<CsOrderDto> orders;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CsOrderDto {
        private Long orderId;
        private String orderNo;
        private Long productId;
        private String productName;
        private java.math.BigDecimal price;
        private Integer quantity;
        private Integer paid;
        private String payMethod;
        private String status;
        private java.time.LocalDateTime createTime;
    }
}
