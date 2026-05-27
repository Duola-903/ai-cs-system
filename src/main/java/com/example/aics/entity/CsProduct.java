package com.example.aics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cs_product")
public class CsProduct {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String category;
    private BigDecimal price;
    private String description;
    private Integer stock;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
