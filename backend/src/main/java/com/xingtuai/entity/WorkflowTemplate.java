package com.xingtuai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_workflow_template")
public class WorkflowTemplate {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Integer taskType; // 1:text2img, 2:img2img, 3:pose2img, 4:upscale, 5:text2video, 6:img2video
    
    private String templateJson; // 工作流JSON模板
    
    private Integer status; // 0:禁用, 1:启用
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Integer deleted;
}