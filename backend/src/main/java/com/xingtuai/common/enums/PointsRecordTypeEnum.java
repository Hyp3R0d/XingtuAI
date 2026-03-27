package com.xingtuai.common.enums;

import lombok.Getter;

@Getter
public enum PointsRecordTypeEnum {
    RECHARGE(1, "充值"),
    CONSUME(2, "消费"),
    REFUND(3, "退回");

    private final Integer code;
    private final String desc;

    PointsRecordTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PointsRecordTypeEnum fromCode(Integer code) {
        for (PointsRecordTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}