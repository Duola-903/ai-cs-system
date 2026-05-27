package com.example.aics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TakeoverRequest {

    @NotNull(message = "会话 ID 不能为空")
    private Long sessionId;
}
