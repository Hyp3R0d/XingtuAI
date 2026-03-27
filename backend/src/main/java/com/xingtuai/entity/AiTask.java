package com.xingtuai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_ai_task")
public class AiTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String taskId; // 任务ID
    
    private Long userId;
    
    private Integer taskType; // 1:text2img, 2:img2img, 3:pose2img, 4:upscale, 5:text2video, 6:img2video
    
    private Integer status; // 0:PENDING, 1:QUEUED, 2:RUNNING, 3:SUCCESS, 4:FAILED, 5:CANCELED
    
    private Integer priority; // 0:低, 1:中, 2:高
    
    private String params; // JSON格式参数
    
    private String resultUrl; // 结果URL
    
    private String failureReason; // 失败原因
    
    private BigDecimal costPoints; // 扣费积分
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer deleted;
}