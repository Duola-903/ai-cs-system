package com.example.aics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SessionStatus {

    AI_AUTO(0, "AI自动回复"),
    HUMAN_TAKEOVER(1, "人工接管中");

    @EnumValue
    private final int code;
    private final String desc;

    public static SessionStatus of(int code) {
        for (SessionStatus s : values()) {
            if (s.code == code) return s;
        }
        throw new IllegalArgumentException("未知的会话状态: " + code);
    }
}
