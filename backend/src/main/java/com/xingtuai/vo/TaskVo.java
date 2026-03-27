package com.xingtuai.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TaskVo {
    private Long id;
    private String taskId;
    private Long userId;
    private Integer taskType;
    private Integer status;
    private Integer priority;
    private String params;
    private String resultUrl;
    private String failureReason;
    private BigDecimal costPoints;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}