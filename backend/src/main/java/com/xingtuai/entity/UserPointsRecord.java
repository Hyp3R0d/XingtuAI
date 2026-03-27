package com.xingtuai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_user_points_record")
public class UserPointsRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private BigDecimal pointsChange;
    
    private Integer type; // 1:充值, 2:消费, 3:退回
    
    private String reason;
    
    private LocalDateTime createTime;
    
    private Integer deleted;
}