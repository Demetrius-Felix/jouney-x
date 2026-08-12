package com.jx.order.domain.enums;

import com.jx.common.exception.BadRequestException;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum OrderType {
    ATTRACTION(1, "门票"),
    HOTEL(2, "酒店"),
    TRANSPORT(3, "交通");

    private final int code;
    private final String desc;

    OrderType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderType fromCode(Integer code) {
        return Arrays.stream(values())
                .filter(t -> t.code == code)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("非法的订单类型"));
    }
}
