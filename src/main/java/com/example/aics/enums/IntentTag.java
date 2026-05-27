package com.example.aics.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum IntentTag {

    LOGISTICS("LOGISTICS", "物流查询"),
    GUIDE("GUIDE", "商品导购"),
    CHITCHAT("CHITCHAT", "闲聊寒暄");

    private final String code;
    private final String desc;

    public static IntentTag of(String code) {
        if (code == null) return CHITCHAT;
        for (IntentTag tag : values()) {
            if (tag.code.equalsIgnoreCase(code.trim())) return tag;
        }
        return CHITCHAT;
    }
}
