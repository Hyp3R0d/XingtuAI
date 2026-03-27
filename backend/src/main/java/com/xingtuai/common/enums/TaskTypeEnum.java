package com.xingtuai.common.enums;

import lombok.Getter;

@Getter
public enum TaskTypeEnum {
    TEXT_TO_IMAGE(1, "文生图"),
    IMAGE_TO_IMAGE(2, "图生图"),
    POSE_TO_IMAGE(3, "姿势生图"),
    UPSCALE(4, "图片高清修复"),
    TEXT_TO_VIDEO(5, "文生视频"),
    IMAGE_TO_VIDEO(6, "图生视频");

    private final Integer code;
    private final String desc;

    TaskTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TaskTypeEnum fromCode(Integer code) {
        for (TaskTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}