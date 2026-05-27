package com.example.aics.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateRequest {

    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    private String userName;

    @NotNull(message = "商家 ID 不能为空")
    private Long merchantId;

    @NotNull(message = "商品 ID 不能为空")
    private Long productId;

    @Min(value = 1, message = "数量至少为 1")
    private int quantity = 1;
}
