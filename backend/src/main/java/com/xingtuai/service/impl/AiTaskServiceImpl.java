package com.xingtuai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingtuai.entity.AiTask;
import com.xingtuai.entity.User;
import com.xingtuai.entity.WorkflowTemplate;
import com.xingtuai.mapper.AiTaskMapper;
import com.xingtuai.mapper.UserMapper;
import com.xingtuai.mapper.WorkflowTemplateMapper;
import com.xingtuai.service.AiTaskService;
import com.xingtuai.dto.SubmitTaskDto;
import com.xingtuai.service.TaskSchedulerService;
import com.xingtuai.vo.TaskVo;
import com.xingtuai.common.enums.TaskStatusEnum;
import com.xingtuai.common.enums.TaskTypeEnum;
import com.xingtuai.utils.IdGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AiTaskServiceImpl extends ServiceImpl<AiTaskMapper, AiTask> implements AiTaskService {

    @Autowired
    private AiTaskMapper aiTaskMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WorkflowTemplateMapper workflowTemplateMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TaskSchedulerService taskSchedulerService;
    
    @Override
    @Transactional
    public TaskVo submitTask(Long userId, SubmitTaskDto dto) {
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        // 获取任务类型对应的积分费用
        BigDecimal costPoints = getTaskCostPoints(dto.getTaskType());
        
        // 验证用户积分是否足够
        if (user.getPoints() < costPoints.intValue()) {
            return null;
        }
        
        // 创建任务
        AiTask task = new AiTask();
        task.setTaskId(IdGenerator.generateTaskId());
        task.setUserId(userId);
        task.setTaskType(dto.getTaskType());
        task.setStatus(TaskStatusEnum.PENDING.getCode());
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 1);
        
        try {
            task.setParams(objectMapper.writeValueAsString(dto));
        } catch (JsonProcessingException e) {
            return null;
        }
        
        task.setCostPoints(costPoints);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        
        aiTaskMapper.insert(task);
        
        // 扣除用户积分
        if (userMapper.deductPoints(userId, costPoints.intValue(), user.getVersion()) == 0) {
            throw new RuntimeException("积分扣除失败，请重试");
        }
        
        // 将任务加入调度队列
        taskSchedulerService.addToQueue(task.getId());
        
        TaskVo vo = new TaskVo();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }
    
    @Override
    public List<TaskVo> getUserTasks(Long userId, Integer status, Integer page, Integer size) {
        Page<AiTask> pager = new Page<>(page, size);
        LambdaQueryWrapper<AiTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiTask::getUserId, userId);
        if (status != null) {
            wrapper.eq(AiTask::getStatus, status);
        }
        wrapper.orderByDesc(AiTask::getCreateTime);
        
        Page<AiTask> resultPage = aiTaskMapper.selectPage(pager, wrapper);
        
        return resultPage.getRecords().stream().map(task -> {
            TaskVo vo = new TaskVo();
            BeanUtils.copyProperties(task, vo);
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public TaskVo getTaskById(Long taskId) {
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            return null;
        }
        
        TaskVo vo = new TaskVo();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }
    
    @Override
    @Transactional
    public boolean cancelTask(Long taskId, Long userId) {
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            return false;
        }
        
        if (task.getStatus() != TaskStatusEnum.PENDING.getCode() && 
            task.getStatus() != TaskStatusEnum.QUEUED.getCode()) {
            return false; // 只能取消待处理或排队中的任务
        }
        
        // 退款积分
        if (task.getCostPoints() != null) {
            User user = userMapper.selectById(userId);
            if (user != null) {
                if (userMapper.refundPoints(userId, task.getCostPoints().intValue(), user.getVersion()) == 0) {
                    throw new RuntimeException("积分退款失败");
                }
            }
        }
        
        task.setStatus(TaskStatusEnum.CANCELED.getCode());
        task.setUpdateTime(LocalDateTime.now());
        return aiTaskMapper.updateById(task) > 0;
    }
    
    @Override
    public boolean retryTask(Long taskId, Long userId) {
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            return false;
        }
        
        if (task.getStatus() != TaskStatusEnum.FAILED.getCode()) {
            return false; // 只能重试失败的任务
        }
        
        task.setStatus(TaskStatusEnum.PENDING.getCode());
        task.setUpdateTime(LocalDateTime.now());
        return aiTaskMapper.updateById(task) > 0;
    }
    
    @Override
    public List<TaskVo> getAllTasks(Integer status, Integer page, Integer size) {
        Page<AiTask> pager = new Page<>(page, size);
        LambdaQueryWrapper<AiTask> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AiTask::getStatus, status);
        }
        wrapper.orderByDesc(AiTask::getCreateTime);
        
        Page<AiTask> resultPage = aiTaskMapper.selectPage(pager, wrapper);
        
        return resultPage.getRecords().stream().map(task -> {
            TaskVo vo = new TaskVo();
            BeanUtils.copyProperties(task, vo);
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public boolean updateTaskStatus(Long taskId, Integer status) {
        AiTask task = new AiTask();
        task.setId(taskId);
        task.setStatus(status);
        task.setUpdateTime(LocalDateTime.now());
        return aiTaskMapper.updateById(task) > 0;
    }
    
    @Override
    public boolean updateTaskResult(Long taskId, String resultUrl, String failureReason) {
        AiTask task = new AiTask();
        task.setId(taskId);
        if (resultUrl != null) {
            task.setResultUrl(resultUrl);
        }
        if (failureReason != null) {
            task.setFailureReason(failureReason);
        }
        task.setUpdateTime(LocalDateTime.now());
        return aiTaskMapper.updateById(task) > 0;
    }
    
    private BigDecimal getTaskCostPoints(Integer taskType) {
        switch (taskType) {
            case 1: // text2img
                return new BigDecimal(10);
            case 2: // img2img
                return new BigDecimal(15);
            case 3: // pose2img
                return new BigDecimal(20);
            case 4: // upscale
                return new BigDecimal(8);
            case 5: // text2video
                return new BigDecimal(50);
            case 6: // img2video
                return new BigDecimal(40);
            default:
                return new BigDecimal(10);
        }
    }
}