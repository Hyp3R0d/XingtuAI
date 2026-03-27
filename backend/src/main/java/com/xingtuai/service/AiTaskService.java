package com.xingtuai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xingtuai.entity.AiTask;
import com.xingtuai.dto.SubmitTaskDto;
import com.xingtuai.vo.TaskVo;

import java.util.List;

public interface AiTaskService extends IService<AiTask> {
    TaskVo submitTask(Long userId, SubmitTaskDto dto);
    List<TaskVo> getUserTasks(Long userId, Integer status, Integer page, Integer size);
    TaskVo getTaskById(Long taskId);
    boolean cancelTask(Long taskId, Long userId);
    boolean retryTask(Long taskId, Long userId);
    List<TaskVo> getAllTasks(Integer status, Integer page, Integer size);
    boolean updateTaskStatus(Long taskId, Integer status);
    boolean updateTaskResult(Long taskId, String resultUrl, String failureReason);
}