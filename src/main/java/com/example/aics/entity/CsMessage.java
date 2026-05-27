package com.example.aics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_message")
public class CsMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private String senderType;

    private String content;

    private String intentTag;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
