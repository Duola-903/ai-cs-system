package com.example.aics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MerchantReplyRequest {

    @NotNull(message = "会话 ID 不能为空")
    private Long sessionId;

    @NotBlank(message = "回复内容不能为空")
    private String content;
}
