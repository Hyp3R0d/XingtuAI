package com.xingtuai.dto;

import lombok.Data;

@Data
public class SubmitTaskDto {
    private Integer taskType;
    private String prompt;
    private String negativePrompt;
    private String imageUrl; // 用于img2img, pose2img, img2video
    private String poseUrl;  // 用于pose2img
    private Integer width;
    private Integer height;
    private Integer steps;
    private Double cfgScale;
    private Integer seed;
    private Integer priority; // 0:低, 1:中, 2:高
}