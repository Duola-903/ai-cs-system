package com.example.aics.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.aics.enums.SessionStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cs_session")
public class CsSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String userName;

    private Long merchantId;

    private SessionStatus status;

    private LocalDateTime lastQuestionTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
