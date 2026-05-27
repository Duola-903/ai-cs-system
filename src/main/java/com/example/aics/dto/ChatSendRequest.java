package com.example.aics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatSendRequest {

    @NotNull(message = "会话 ID 不能为空")
    private Long sessionId;

    @NotBlank(message = "消息内容不能为空")
    private String content;
}
