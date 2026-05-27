package com.example.aics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cs_order")
public class CsOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userName;
    private Long merchantId;
    private String orderNo;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
    private String status;
    private Integer paid;
    private String payMethod;
    private String trackingNumber;
    private String shippingCompany;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
