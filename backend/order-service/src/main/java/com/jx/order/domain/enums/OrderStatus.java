package com.jx.order.domain.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum OrderStatus {
    UNPAID(1, "待支付"),
    PAID(2, "已支付"),
    FINISHED(3, "已完成"),
    CANCELLED(4, "已取消"),
    REFUNDED(5, "已退款");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus fromCode(Integer code) {
        return Arrays.stream(values())
                .filter(s -> s.code == code)
                .findFirst()
                .orElse(UNPAID);
    }
}
