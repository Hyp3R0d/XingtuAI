package com.xingtuai.controller;

import com.xingtuai.common.Result;
import com.xingtuai.dto.SubmitTaskDto;
import com.xingtuai.service.AiTaskService;
import com.xingtuai.vo.TaskVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class AiTaskController {

    @Autowired
    private AiTaskService aiTaskService;
    
    @PostMapping("/submit")
    public Result submitTask(@RequestBody SubmitTaskDto dto, @RequestParam Long userId) {
        TaskVo taskVo = aiTaskService.submitTask(userId, dto);
        if (taskVo == null) {
            return Result.error("提交任务失败，可能是积分不足");
        }
        return Result.success(taskVo);
    }
    
    @GetMapping("/user")
    public Result getUserTasks(
            @RequestParam Long userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<TaskVo> tasks = aiTaskService.getUserTasks(userId, status, page, size);
        return Result.success(tasks);
    }
    
    @GetMapping("/{taskId}")
    public Result getTask(@PathVariable Long taskId) {
        TaskVo taskVo = aiTaskService.getTaskById(taskId);
        if (taskVo == null) {
            return Result.error("任务不存在");
        }
        return Result.success(taskVo);
    }
    
    @PutMapping("/{taskId}/cancel")
    public Result cancelTask(@PathVariable Long taskId, @RequestParam Long userId) {
        boolean success = aiTaskService.cancelTask(taskId, userId);
        if (!success) {
            return Result.error("取消任务失败");
        }
        return Result.success("任务已取消");
    }
    
    @PutMapping("/{taskId}/retry")
    public Result retryTask(@PathVariable Long taskId, @RequestParam Long userId) {
        boolean success = aiTaskService.retryTask(taskId, userId);
        if (!success) {
            return Result.error("重试任务失败");
        }
        return Result.success("任务已重试");
    }
    
    @GetMapping
    public Result getAllTasks(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<TaskVo> tasks = aiTaskService.getAllTasks(status, page, size);
        return Result.success(tasks);
    }
}